package com.shixian.service;

import com.shixian.dto.RecommendationDtos.IngredientState;
import com.shixian.dto.RecommendationDtos.RecommendationItem;
import com.shixian.dto.RecommendationDtos.ScoreDetail;
import com.shixian.entity.FridgeItem;
import com.shixian.entity.Ingredient;
import com.shixian.entity.Recipe;
import com.shixian.entity.RecipeIngredient;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * 本地可解释推荐引擎：只做计算，不访问数据库，方便单元测试。
 * 满分 100 = 食材匹配 60 + 临期消耗 20 + 口味契合 20。
 */
@Component
public class RecommendationEngine {

    private static final BigDecimal MAX_INGREDIENT_SCORE = BigDecimal.valueOf(60);
    private static final BigDecimal MAX_TASTE_SCORE = BigDecimal.valueOf(20);
    private static final BigDecimal MAIN_WEIGHT = BigDecimal.valueOf(3);
    private static final BigDecimal NORMAL_WEIGHT = BigDecimal.ONE;
    private static final int EXPIRING_DAYS = 3;

    public List<RecommendationItem> recommend(List<Recipe> recipes,
                                              Map<Long, List<RecipeIngredient>> recipeIngredients,
                                              Map<Long, Ingredient> ingredientById,
                                              Map<Long, List<String>> recipeTasteTags,
                                              List<FridgeItem> fridgeItems,
                                              List<String> preferredTastes,
                                              Set<Long> avoidIngredientIds,
                                              LocalDate today,
                                              int limit) {
        Map<Long, BigDecimal> usableQty = new HashMap<>();
        Map<Long, Long> soonestDaysLeft = new HashMap<>();
        for (FridgeItem item : fridgeItems) {
            if (item.getQuantity() == null || item.getQuantity().signum() <= 0 || item.getExpireDate() == null) {
                continue;
            }
            long daysLeft = ChronoUnit.DAYS.between(today, item.getExpireDate());
            if (daysLeft < 0) {
                continue;
            }
            usableQty.merge(item.getIngredientId(), item.getQuantity(), BigDecimal::add);
            if (daysLeft <= EXPIRING_DAYS) {
                soonestDaysLeft.merge(item.getIngredientId(), daysLeft, Math::min);
            }
        }

        List<String> prefs = preferredTastes == null ? List.of()
                : new ArrayList<>(new LinkedHashSet<>(preferredTastes));
        Set<Long> avoid = avoidIngredientIds == null ? Set.of() : avoidIngredientIds;
        List<RecommendationItem> scored = new ArrayList<>();

        for (Recipe recipe : recipes) {
            List<RecipeIngredient> uses = recipeIngredients.getOrDefault(recipe.getId(), List.of());
            if (uses.isEmpty()) {
                continue;
            }
            boolean forbidden = uses.stream().anyMatch(ri -> avoid.contains(ri.getIngredientId()));
            if (forbidden) {
                continue;
            }

            List<String> recipeTags = recipeTasteTags.getOrDefault(recipe.getId(), List.of());
            BigDecimal totalWeight = BigDecimal.ZERO;
            BigDecimal coveredWeight = BigDecimal.ZERO;
            int expiringHits = 0;
            List<IngredientState> states = new ArrayList<>();
            List<String> expiringNotes = new ArrayList<>();

            for (RecipeIngredient use : uses) {
                Ingredient ingredient = ingredientById.get(use.getIngredientId());
                if (ingredient == null || use.getAmount() == null || use.getAmount().signum() <= 0) {
                    continue;
                }
                boolean main = use.getIsMain() != null && use.getIsMain() == 1;
                BigDecimal required = use.getAmount();
                BigDecimal available = usableQty.getOrDefault(ingredient.getId(), BigDecimal.ZERO);
                BigDecimal ratio = available.min(required).divide(required, 8, RoundingMode.HALF_UP);
                BigDecimal weight = main ? MAIN_WEIGHT : NORMAL_WEIGHT;
                totalWeight = totalWeight.add(weight);
                coveredWeight = coveredWeight.add(weight.multiply(ratio));
                BigDecimal shortage = required.subtract(available).max(BigDecimal.ZERO);
                states.add(new IngredientState(ingredient.getId(), ingredient.getName(), ingredient.getDefaultUnit(),
                        required, available, shortage, main));

                Long days = soonestDaysLeft.get(ingredient.getId());
                if (days != null && available.signum() > 0) {
                    expiringHits++;
                    expiringNotes.add(days == 0
                            ? ingredient.getName() + "（今天到期）"
                            : ingredient.getName() + "（还剩 " + days + " 天）");
                }
            }
            if (totalWeight.signum() == 0) {
                continue;
            }

            BigDecimal ingredientScore = coveredWeight.multiply(MAX_INGREDIENT_SCORE)
                    .divide(totalWeight, 1, RoundingMode.HALF_UP);
            BigDecimal expiringScore = BigDecimal.valueOf(Math.min(20L, expiringHits * 10L))
                    .setScale(1, RoundingMode.HALF_UP);

            BigDecimal tasteScore;
            String tasteReason;
            List<String> matchedTastes = new ArrayList<>();
            for (String tag : recipeTags) {
                if (prefs.contains(tag) && !matchedTastes.contains(tag)) {
                    matchedTastes.add(tag);
                }
            }
            if (prefs.isEmpty()) {
                tasteScore = MAX_TASTE_SCORE.setScale(1, RoundingMode.HALF_UP);
                tasteReason = "尚未设置口味偏好，口味项按满分计。";
            } else if (matchedTastes.isEmpty()) {
                tasteScore = BigDecimal.ZERO.setScale(1, RoundingMode.HALF_UP);
                tasteReason = "未命中你设置的" + String.join("、", prefs) + "口味偏好，本项不得分。";
            } else {
                tasteScore = MAX_TASTE_SCORE.multiply(BigDecimal.valueOf(matchedTastes.size()))
                        .divide(BigDecimal.valueOf(prefs.size()), 1, RoundingMode.HALF_UP);
                tasteReason = "合你偏好的" + String.join("、", matchedTastes) + "口味。";
            }
            BigDecimal totalScore = ingredientScore.add(expiringScore).add(tasteScore)
                    .setScale(1, RoundingMode.HALF_UP);

            List<String> reasons = new ArrayList<>();
            reasons.addAll(ingredientReasons(states));
            if (!expiringNotes.isEmpty()) {
                reasons.add("可优先消耗临期食材：" + String.join("、", expiringNotes) + "，临期项得 "
                        + plain(expiringScore) + " 分。");
            }
            reasons.add(tasteReason);

            scored.add(new RecommendationItem(recipe.getId(), recipe.getName(), recipe.getCategory(), recipeTags,
                    recipe.getDifficulty(), recipe.getCookTimeMinutes(), recipe.getServings(), recipe.getDescription(),
                    totalScore, new ScoreDetail(ingredientScore, expiringScore, tasteScore), states, List.copyOf(reasons)));
        }

        scored.sort(Comparator
                .comparing(RecommendationItem::totalScore).reversed()
                .thenComparing(item -> item.scoreDetail().ingredient(), Comparator.reverseOrder())
                .thenComparing(item -> item.scoreDetail().expiring(), Comparator.reverseOrder())
                .thenComparingLong(RecommendationItem::recipeId));
        int safeLimit = Math.max(0, Math.min(limit, scored.size()));
        return List.copyOf(scored.subList(0, safeLimit));
    }

    private List<String> ingredientReasons(List<IngredientState> states) {
        List<String> reasons = new ArrayList<>();
        boolean allEnough = states.stream().allMatch(s -> s.shortageAmount().signum() == 0);
        if (allEnough) {
            reasons.add("所需食材都已备齐，可以直接开做。");
            return reasons;
        }

        List<String> otherMissing = new ArrayList<>();
        for (IngredientState state : states) {
            if (state.main()) {
                if (state.shortageAmount().signum() == 0) {
                    reasons.add("主料" + state.name() + "已备齐。");
                } else if (state.availableAmount().signum() > 0) {
                    reasons.add("主料" + state.name() + "已有 " + plain(state.availableAmount()) + " "
                            + state.unit() + "，还差 " + plain(state.shortageAmount()) + " " + state.unit() + "。");
                } else {
                    reasons.add("主料" + state.name() + "暂无库存，需要准备 " + plain(state.requiredAmount()) + " "
                            + state.unit() + "。");
                }
            } else if (state.shortageAmount().signum() > 0) {
                otherMissing.add(state.name() + "（还差 " + plain(state.shortageAmount()) + " " + state.unit() + "）");
            }
        }
        if (!otherMissing.isEmpty()) {
            reasons.add("辅料还缺：" + String.join("、", otherMissing) + "。");
        }
        return reasons;
    }

    public static String plain(BigDecimal value) {
        if (value == null) {
            return "0";
        }
        return value.stripTrailingZeros().toPlainString();
    }
}
