package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.common.MetaConstants;
import com.shixian.dto.IngredientDtos.IngredientRequest;
import com.shixian.dto.IngredientDtos.IngredientVO;
import com.shixian.entity.Ingredient;
import com.shixian.mapper.IngredientMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class IngredientService {

    private final IngredientMapper ingredientMapper;

    public IngredientService(IngredientMapper ingredientMapper) {
        this.ingredientMapper = ingredientMapper;
    }

    public List<IngredientVO> list(Long userId, String keyword, String category) {
        String kw = normalize(keyword);
        String cat = normalize(category);
        return ingredientMapper.findAll(kw, cat).stream().map(i -> toVO(i, userId)).toList();
    }

    @Transactional
    public IngredientVO create(Long userId, IngredientRequest request) {
        String name = validateName(request.name());
        validateCategoryAndUnit(request);
        if (ingredientMapper.findByName(name) != null) {
            throw BizException.conflict("已有同名食材，请直接选择它");
        }
        Ingredient ingredient = new Ingredient();
        ingredient.setName(name);
        ingredient.setCategory(request.category());
        ingredient.setDefaultUnit(request.defaultUnit());
        ingredient.setDefaultShelfLifeDays(request.defaultShelfLifeDays());
        ingredient.setIsSystem(0);
        ingredient.setCreatedBy(userId);
        ingredientMapper.insert(ingredient);
        return toVO(ingredientMapper.findById(ingredient.getId()), userId);
    }

    @Transactional
    public IngredientVO update(Long userId, Long id, IngredientRequest request) {
        Ingredient existing = require(id);
        checkEditable(existing, userId);
        String name = validateName(request.name());
        validateCategoryAndUnit(request);
        Ingredient sameName = ingredientMapper.findByName(name);
        if (sameName != null && !sameName.getId().equals(id)) {
            throw BizException.conflict("已有同名食材，请换一个名称");
        }
        existing.setName(name);
        existing.setCategory(request.category());
        existing.setDefaultUnit(request.defaultUnit());
        existing.setDefaultShelfLifeDays(request.defaultShelfLifeDays());
        ingredientMapper.update(existing);
        return toVO(ingredientMapper.findById(id), userId);
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Ingredient existing = require(id);
        checkEditable(existing, userId);
        if (ingredientMapper.countReferences(id) > 0) {
            throw BizException.conflict("该食材正在被库存、菜谱、购物清单或忌口设置使用，不能删除");
        }
        ingredientMapper.deleteById(id);
    }

    public Ingredient require(Long id) {
        Ingredient ingredient = ingredientMapper.findById(id);
        if (ingredient == null) {
            throw BizException.notFound("食材不存在");
        }
        return ingredient;
    }

    private void checkEditable(Ingredient ingredient, Long userId) {
        if (ingredient.getIsSystem() != null && ingredient.getIsSystem() == 1) {
            throw BizException.forbidden("系统预置食材不能修改或删除");
        }
        if (ingredient.getCreatedBy() == null || !ingredient.getCreatedBy().equals(userId)) {
            throw BizException.forbidden("只能修改或删除自己添加的食材");
        }
    }

    private String validateName(String rawName) {
        String name = rawName == null ? "" : rawName.trim();
        if (name.isEmpty()) {
            throw BizException.badRequest("请输入食材名称");
        }
        if (name.length() > 50) {
            throw BizException.badRequest("食材名称最多 50 个字");
        }
        return name;
    }

    private void validateCategoryAndUnit(IngredientRequest request) {
        if (!MetaConstants.INGREDIENT_CATEGORIES.contains(request.category())) {
            throw BizException.badRequest("不支持该食材分类");
        }
        if (!MetaConstants.UNITS.contains(request.defaultUnit())) {
            throw BizException.badRequest("不支持该计量单位");
        }
    }

    private String normalize(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private IngredientVO toVO(Ingredient i, Long userId) {
        boolean mine = i.getCreatedBy() != null && i.getCreatedBy().equals(userId);
        return new IngredientVO(i.getId(), i.getName(), i.getCategory(), i.getDefaultUnit(),
                i.getDefaultShelfLifeDays(), i.getIsSystem() != null && i.getIsSystem() == 1, mine);
    }
}
