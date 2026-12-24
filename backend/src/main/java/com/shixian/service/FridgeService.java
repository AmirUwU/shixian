package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.dto.FridgeDtos.CreateRequest;
import com.shixian.dto.FridgeDtos.FridgeItemVO;
import com.shixian.dto.FridgeDtos.UpdateRequest;
import com.shixian.entity.FridgeItem;
import com.shixian.entity.Ingredient;
import com.shixian.mapper.FridgeMapper;
import com.shixian.mapper.IngredientMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class FridgeService {

    public static final String STATUS_NORMAL = "normal";
    public static final String STATUS_EXPIRING = "expiring";
    public static final String STATUS_EXPIRED = "expired";
    public static final int EXPIRING_DAYS = 3;

    private final FridgeMapper fridgeMapper;
    private final IngredientMapper ingredientMapper;

    public FridgeService(FridgeMapper fridgeMapper, IngredientMapper ingredientMapper) {
        this.fridgeMapper = fridgeMapper;
        this.ingredientMapper = ingredientMapper;
    }

    public List<FridgeItemVO> list(Long userId, String keyword, String category, String status) {
        String kw = keyword == null ? "" : keyword.trim().toLowerCase();
        String cat = category == null ? "" : category.trim();
        String st = status == null ? "" : status.trim();
        if (!st.isEmpty() && !st.equals(STATUS_NORMAL) && !st.equals(STATUS_EXPIRING) && !st.equals(STATUS_EXPIRED)) {
            throw BizException.badRequest("不支持的库存状态筛选");
        }
        LocalDate today = LocalDate.now();
        Map<Long, Ingredient> ingredients = new HashMap<>();
        for (Ingredient ingredient : ingredientMapper.findAll(null, null)) {
            ingredients.put(ingredient.getId(), ingredient);
        }
        return fridgeMapper.findByUser(userId).stream()
                .map(item -> {
                    Ingredient ingredient = ingredients.get(item.getIngredientId());
                    if (ingredient == null) {
                        throw BizException.notFound("库存关联的食材不存在");
                    }
                    return toVO(item, ingredient, today);
                })
                .filter(vo -> kw.isEmpty() || vo.ingredientName().toLowerCase().contains(kw))
                .filter(vo -> cat.isEmpty() || vo.category().equals(cat))
                .filter(vo -> st.isEmpty() || vo.status().equals(st))
                .toList();
    }

    @Transactional
    public FridgeItemVO create(Long userId, CreateRequest request) {
        Ingredient ingredient = requireIngredient(request.ingredientId());
        checkDates(request.purchaseDate(), request.expireDate());
        FridgeItem item = new FridgeItem();
        item.setUserId(userId);
        item.setIngredientId(request.ingredientId());
        item.setQuantity(request.quantity());
        item.setPurchaseDate(request.purchaseDate());
        item.setExpireDate(request.expireDate());
        fridgeMapper.insert(item);
        return toVO(fridgeMapper.findById(item.getId()), ingredient, LocalDate.now());
    }

    @Transactional
    public FridgeItemVO update(Long userId, Long id, UpdateRequest request) {
        FridgeItem item = requireOwned(id, userId);
        checkDates(request.purchaseDate(), request.expireDate());
        item.setQuantity(request.quantity());
        item.setPurchaseDate(request.purchaseDate());
        item.setExpireDate(request.expireDate());
        fridgeMapper.update(item);
        return toVO(fridgeMapper.findById(id), requireIngredient(item.getIngredientId()), LocalDate.now());
    }

    @Transactional
    public void delete(Long userId, Long id) {
        requireOwned(id, userId);
        fridgeMapper.deleteById(id);
    }

    public FridgeItemVO toVO(FridgeItem item, Ingredient ingredient, LocalDate today) {
        long daysLeft = ChronoUnit.DAYS.between(today, item.getExpireDate());
        String status;
        if (daysLeft < 0) {
            status = STATUS_EXPIRED;
        } else if (daysLeft <= EXPIRING_DAYS) {
            status = STATUS_EXPIRING;
        } else {
            status = STATUS_NORMAL;
        }
        return new FridgeItemVO(
                item.getId(), item.getIngredientId(), ingredient.getName(), ingredient.getCategory(),
                item.getQuantity(), ingredient.getDefaultUnit(), item.getPurchaseDate(), item.getExpireDate(),
                daysLeft, status);
    }

    private Ingredient requireIngredient(Long id) {
        Ingredient ingredient = ingredientMapper.findById(id);
        if (ingredient == null) {
            throw BizException.notFound("食材不存在");
        }
        return ingredient;
    }

    private FridgeItem requireOwned(Long id, Long userId) {
        FridgeItem item = fridgeMapper.findById(id);
        if (item == null) {
            throw BizException.notFound("这条库存不存在");
        }
        if (!item.getUserId().equals(userId)) {
            throw BizException.forbidden("无权操作这条库存");
        }
        return item;
    }

    private void checkDates(LocalDate purchaseDate, LocalDate expireDate) {
        if (expireDate.isBefore(purchaseDate)) {
            throw BizException.badRequest("到期日不能早于购买日期");
        }
    }
}
