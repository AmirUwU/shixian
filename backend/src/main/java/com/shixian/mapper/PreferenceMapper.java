package com.shixian.mapper;

import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface PreferenceMapper {

    @Select("SELECT taste_tags FROM user_preference WHERE user_id = #{userId}")
    String findTasteTags(@Param("userId") Long userId);

    @Select("SELECT ingredient_id FROM user_avoid_ingredient WHERE user_id = #{userId} ORDER BY ingredient_id")
    List<Long> findAvoidIngredientIds(@Param("userId") Long userId);

    @Insert("""
            INSERT INTO user_preference (user_id, taste_tags)
            VALUES (#{userId}, CAST(#{tasteTags} AS JSON))
            ON DUPLICATE KEY UPDATE taste_tags = CAST(#{tasteTags} AS JSON), updated_at = CURRENT_TIMESTAMP
            """)
    int upsertTaste(@Param("userId") Long userId, @Param("tasteTags") String tasteTags);

    @Delete("DELETE FROM user_avoid_ingredient WHERE user_id = #{userId}")
    int deleteAvoid(@Param("userId") Long userId);

    @Insert("INSERT INTO user_avoid_ingredient (user_id, ingredient_id) VALUES (#{userId}, #{ingredientId})")
    int insertAvoid(@Param("userId") Long userId, @Param("ingredientId") Long ingredientId);
}
