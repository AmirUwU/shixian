package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.dto.ShoppingDtos.AddRequest;
import com.shixian.dto.ShoppingDtos.FromRecipeResult;
import com.shixian.dto.ShoppingDtos.RestockResult;
import com.shixian.dto.ShoppingDtos.ShoppingItemVO;
import com.shixian.entity.FridgeItem;
import com.shixian.entity.Ingredient;
import com.shixian.entity.RecipeIngredient;
import com.shixian.entity.ShoppingItem;
import com.shixian.mapper.FridgeMapper;
import com.shixian.mapper.IngredientMapper;
import com.shixian.mapper.RecipeMapper;
import com.shixian.mapper.ShoppingMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class ShoppingService {

    private final ShoppingMapper shoppingMapper;
    private final IngredientMapper ingredientMapper;
    private final FridgeMapper fridgeMapper;
    private final RecipeMapper recipeMapper;
    private final RecipeService recipeService;

    public ShoppingService(ShoppingMapper shoppingMapper, IngredientMapper ingredientMapper,
                           FridgeMapper fridgeMapper, RecipeMapper recipeMapper, RecipeService recipeService) {
        this.shoppingMapper = shoppingMapper;
        this.ingredientMapper = ingredientMapper;
        this.fridgeMapper = fridgeMapper;
        this.recipeMapper = recipeMapper;
        this.recipeService = recipeService;
    }

    public List<ShoppingItemVO> list(Long userId) {
        Map<Long, Ingredient> ingredients = ingredientMap();
        return shoppingMapper.findByUser(userId).stream().map(item -> toVO(item, ingredients)).toList();
    }

    @Transactional
    public ShoppingItemVO addManual(Long userId, AddRequest request) {
        checkQuantity(request.quantity());
        Ingredient ingredient = requireIngredient(request.ingredientId());
        ShoppingItem existing = shoppingMapper.findByUserAndIngredient(userId, request.ingredientId());
        if (existing != null) {
            existing.setQuantity(existing.getQuantity().add(request.quantity()));
            existing.setChecked(0);
            shoppingMapper.update(existing);
            return toVO(shoppingMapper.findById(existing.getId()), ingredient);
        }
        ShoppingItem item = new ShoppingItem();
        item.setUserId(userId);
        item.setIngredientId(request.ingredientId());
        item.setQuantity(request.quantity());
        item.setChecked(0);
        shoppingMapper.insert(item);
        return toVO(shoppingMapper.findById(item.getId()), ingredient);
    }

    @Transactional
    public ShoppingItemVO updateQuantity(Long userId, Long id, BigDecimal quantity) {
        checkQuantity(quantity);
        ShoppingItem item = requireOwned(id, userId);
        item.setQuantity(quantity);
        shoppingMapper.update(item);
        return toVO(shoppingMapper.findById(id), requireIngredient(item.getIngredientId()));
    }

    @Transactional
    public ShoppingItemVO setChecked(Long userId, Long id, boolean checked) {
        ShoppingItem item = requireOwned(id, userId);
        item.setChecked(checked ? 1 : 0);
        shoppingMapper.update(item);
        return toVO(shoppingMapper.findById(id), requireIngredient(item.getIngredientId()));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        requireOwned(id, userId);
        shoppingMapper.deleteById(id);
    }

    @Transactional
    public FromRecipeResult addFromRecipe(Long userId, Long recipeId) {
        recipeService.requireRecipe(recipeId);
        List<RecipeIngredient> uses = recipeMapper.findIngredientsByRecipeId(recipeId);
        LocalDate today = LocalDate.now();
        Map<Long, BigDecimal> usableQty = new HashMap<>();
        for (FridgeItem item : fridgeMapper.findByUser(userId)) {
            if (!item.getExpireDate().isBefore(today)) {
                usableQty.merge(item.getIngredientId(), item.getQuantity(), BigDecimal::add);
            }
        }
        Map<Long, Ingredient> ingredients = ingredientMap();
        List<ShoppingItemVO> changed = new ArrayList<>();
        for (RecipeIngredient use : uses) {
            BigDecimal available = usableQty.getOrDefault(use.getIngredientId(), BigDecimal.ZERO);
            BigDecimal shortage = use.getAmount().subtract(available);
            if (shortage.signum() <= 0) {
                continue;
            }
            Ingredient ingredient = ingredients.get(use.getIngredientId());
            if (ingredient == null) {
                throw BizException.notFound("菜谱关联的食材不存在");
            }
            ShoppingItem existing = shoppingMapper.findByUserAndIngredient(userId, use.getIngredientId());
            if (existing != null) {
                existing.setQuantity(existing.getQuantity().add(shortage));
                existing.setChecked(0);
                shoppingMapper.update(existing);
                changed.add(toVO(shoppingMapper.findById(existing.getId()), ingredient));
            } else {
                ShoppingItem item = new ShoppingItem();
                item.setUserId(userId);
                item.setIngredientId(use.getIngredientId());
                item.setQuantity(shortage);
                item.setChecked(0);
                shoppingMapper.insert(item);
                changed.add(toVO(shoppingMapper.findById(item.getId()), ingredient));
            }
        }
        if (changed.isEmpty()) {
            return new FromRecipeResult(0, List.of(), "所需食材已经备齐，不用加购。");
        }
        return new FromRecipeResult(changed.size(), List.copyOf(changed),
                "已把 " + changed.size() + " 样缺少的食材加入购物清单。");
    }

    @Transactional
    public RestockResult restock(Long userId) {
        List<ShoppingItem> checkedItems = shoppingMapper.findByUser(userId).stream()
                .filter(item -> item.getChecked() != null && item.getChecked() == 1)
                .toList();
        if (checkedItems.isEmpty()) {
            throw BizException.badRequest("请先勾选已经买到的食材");
        }
        LocalDate today = LocalDate.now();
        for (ShoppingItem item : checkedItems) {
            Ingredient ingredient = requireIngredient(item.getIngredientId());
            FridgeItem batch = new FridgeItem();
            batch.setUserId(userId);
            batch.setIngredientId(item.getIngredientId());
            batch.setQuantity(item.getQuantity());
            batch.setPurchaseDate(today);
            batch.setExpireDate(today.plusDays(ingredient.getDefaultShelfLifeDays()));
            fridgeMapper.insert(batch);
            shoppingMapper.deleteById(item.getId());
        }
        return new RestockResult(checkedItems.size(),
                "已将 " + checkedItems.size() + " 项已购食材入库，新增对应库存批次。");
    }

    private Map<Long, Ingredient> ingredientMap() {
        Map<Long, Ingredient> map = new HashMap<>();
        for (Ingredient ingredient : ingredientMapper.findAll(null, null)) {
            map.put(ingredient.getId(), ingredient);
        }
        return map;
    }

    private Ingredient requireIngredient(Long id) {
        Ingredient ingredient = ingredientMapper.findById(id);
        if (ingredient == null) {
            throw BizException.notFound("食材不存在");
        }
        return ingredient;
    }

    private ShoppingItem requireOwned(Long id, Long userId) {
        ShoppingItem item = shoppingMapper.findById(id);
        if (item == null) {
            throw BizException.notFound("这条购物项不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作这条购物项");
        }
        return item;
    }

    private void checkQuantity(BigDecimal quantity) {
        if (quantity == null || quantity.signum() <= 0) {
            throw BizException.badRequest("数量必须大于 0");
        }
        if (quantity.stripTrailingZeros().scale() > 2) {
            throw BizException.badRequest("数量最多保留两位小数");
        }
    }

    private ShoppingItemVO toVO(ShoppingItem item, Map<Long, Ingredient> ingredients) {
        Ingredient ingredient = ingredients.get(item.getIngredientId());
        if (ingredient == null) {
            throw BizException.notFound("购物项关联的食材不存在");
        }
        return toVO(item, ingredient);
    }

    private ShoppingItemVO toVO(ShoppingItem item, Ingredient ingredient) {
        return new ShoppingItemVO(item.getId(), item.getIngredientId(), ingredient.getName(), item.getQuantity(),
                ingredient.getDefaultUnit(), item.getChecked() != null && item.getChecked() == 1);
    }
}
