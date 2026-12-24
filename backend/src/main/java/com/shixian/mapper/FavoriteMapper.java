package com.shixian.mapper;

import com.shixian.entity.Recipe;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface FavoriteMapper {

    @Select("SELECT COUNT(*) FROM favorite WHERE user_id = #{userId} AND recipe_id = #{recipeId}")
    int count(@Param("userId") Long userId, @Param("recipeId") Long recipeId);

    @Select("""
            SELECT r.* FROM favorite f
            JOIN recipe r ON r.id = f.recipe_id
            WHERE f.user_id = #{userId}
            ORDER BY f.created_at DESC, f.id DESC
            """)
    List<Recipe> findRecipesByUser(@Param("userId") Long userId);

    @Insert("INSERT INTO favorite (user_id, recipe_id) VALUES (#{userId}, #{recipeId})")
    int insert(@Param("userId") Long userId, @Param("recipeId") Long recipeId);

    @Delete("DELETE FROM favorite WHERE user_id = #{userId} AND recipe_id = #{recipeId}")
    int delete(@Param("userId") Long userId, @Param("recipeId") Long recipeId);

    @Select("SELECT COUNT(*) FROM favorite WHERE user_id = #{userId}")
    int countByUser(@Param("userId") Long userId);
}
