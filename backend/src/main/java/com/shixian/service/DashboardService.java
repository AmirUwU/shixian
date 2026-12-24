package com.shixian.service;

import com.shixian.dto.CommonDtos.DashboardVO;
import com.shixian.dto.FridgeDtos.FridgeItemVO;
import com.shixian.dto.RecommendationDtos.RecommendationResponse;
import com.shixian.mapper.FavoriteMapper;
import com.shixian.mapper.ShoppingMapper;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

@Service
public class DashboardService {

    private final FridgeService fridgeService;
    private final FavoriteMapper favoriteMapper;
    private final ShoppingMapper shoppingMapper;
    private final RecommendationService recommendationService;

    public DashboardService(FridgeService fridgeService, FavoriteMapper favoriteMapper,
                            ShoppingMapper shoppingMapper, RecommendationService recommendationService) {
        this.fridgeService = fridgeService;
        this.favoriteMapper = favoriteMapper;
        this.shoppingMapper = shoppingMapper;
        this.recommendationService = recommendationService;
    }

    public DashboardVO get(Long userId) {
        List<FridgeItemVO> items = fridgeService.list(userId, null, null, null);
        Set<Long> usableKinds = items.stream()
                .filter(item -> !FridgeService.STATUS_EXPIRED.equals(item.status()))
                .map(FridgeItemVO::ingredientId)
                .collect(Collectors.toSet());
        long expiring = items.stream().filter(item -> FridgeService.STATUS_EXPIRING.equals(item.status())).count();
        long expired = items.stream().filter(item -> FridgeService.STATUS_EXPIRED.equals(item.status())).count();
        List<FridgeItemVO> expiringItems = items.stream()
                .filter(item -> FridgeService.STATUS_EXPIRING.equals(item.status()))
                .toList();
        RecommendationResponse recommendation = recommendationService.recommend(userId, 3);
        return new DashboardVO(usableKinds.size(), (int) expiring, (int) expired,
                favoriteMapper.countByUser(userId), shoppingMapper.countPending(userId),
                expiringItems, recommendation.items(), recommendation.message());
    }
}
