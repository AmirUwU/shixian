package com.shixian.service;

import com.shixian.common.BizException;
import com.shixian.common.JsonUtil;
import com.shixian.common.MetaConstants;
import com.shixian.dto.PreferenceDtos.PreferenceRequest;
import com.shixian.dto.PreferenceDtos.PreferenceVO;
import com.shixian.mapper.IngredientMapper;
import com.shixian.mapper.PreferenceMapper;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class PreferenceService {

    private final PreferenceMapper preferenceMapper;
    private final IngredientMapper ingredientMapper;
    private final JsonUtil jsonUtil;

    public PreferenceService(PreferenceMapper preferenceMapper, IngredientMapper ingredientMapper, JsonUtil jsonUtil) {
        this.preferenceMapper = preferenceMapper;
        this.ingredientMapper = ingredientMapper;
        this.jsonUtil = jsonUtil;
    }

    public PreferenceVO get(Long userId) {
        List<String> tastes = jsonUtil.readStringList(preferenceMapper.findTasteTags(userId));
        List<Long> avoidIds = preferenceMapper.findAvoidIngredientIds(userId);
        return new PreferenceVO(tastes, avoidIds, MetaConstants.TASTE_TAGS);
    }

    @Transactional
    public PreferenceVO save(Long userId, PreferenceRequest request) {
        Set<String> tastes = new LinkedHashSet<>();
        for (String taste : request.tasteTags()) {
            if (taste == null || !MetaConstants.TASTE_TAGS.contains(taste)) {
                throw BizException.badRequest("包含不支持的口味标签");
            }
            tastes.add(taste);
        }
        Set<Long> avoidIds = new LinkedHashSet<>();
        for (Long id : request.avoidIngredientIds()) {
            if (id == null) {
                throw BizException.badRequest("忌口食材不能为空");
            }
            avoidIds.add(id);
        }
        if (!avoidIds.isEmpty() && ingredientMapper.countByIds(avoidIds) != avoidIds.size()) {
            throw BizException.badRequest("忌口食材中存在无效的食材");
        }

        preferenceMapper.upsertTaste(userId, jsonUtil.writeStringList(new ArrayList<>(tastes)));
        preferenceMapper.deleteAvoid(userId);
        for (Long id : avoidIds) {
            preferenceMapper.insertAvoid(userId, id);
        }
        return get(userId);
    }
}
