package com.shixian.mapper;

import com.shixian.entity.Recipe;
import com.shixian.entity.RecipeIngredient;
import com.shixian.entity.RecipeStep;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

public interface RecipeMapper {

    @Select("SELECT * FROM recipe ORDER BY id ASC")
    List<Recipe> findAll();

    @Select("SELECT * FROM recipe WHERE id = #{id}")
    Recipe findById(@Param("id") Long id);

    @Select("SELECT * FROM recipe_ingredient ORDER BY recipe_id ASC, sort_order ASC, id ASC")
    List<RecipeIngredient> findAllIngredients();

    @Select("SELECT * FROM recipe_ingredient WHERE recipe_id = #{recipeId} ORDER BY sort_order ASC, id ASC")
    List<RecipeIngredient> findIngredientsByRecipeId(@Param("recipeId") Long recipeId);

    @Select("SELECT * FROM recipe_step WHERE recipe_id = #{recipeId} ORDER BY step_no ASC")
    List<RecipeStep> findStepsByRecipeId(@Param("recipeId") Long recipeId);
}
