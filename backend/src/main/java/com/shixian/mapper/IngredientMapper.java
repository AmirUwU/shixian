package com.shixian.mapper;

import com.shixian.entity.Ingredient;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.Collection;
import java.util.List;

public interface IngredientMapper {

    @Select("""
            <script>
            SELECT * FROM ingredient
            <where>
              <if test="keyword != null and keyword != ''">
                AND name LIKE CONCAT('%', #{keyword}, '%')
              </if>
              <if test="category != null and category != ''">
                AND category = #{category}
              </if>
            </where>
            ORDER BY is_system DESC, category ASC, id ASC
            </script>
            """)
    List<Ingredient> findAll(@Param("keyword") String keyword, @Param("category") String category);

    @Select("SELECT * FROM ingredient WHERE id = #{id}")
    Ingredient findById(@Param("id") Long id);

    @Select("SELECT * FROM ingredient WHERE name = #{name} LIMIT 1")
    Ingredient findByName(@Param("name") String name);

    @Insert("""
            INSERT INTO ingredient (name, category, default_unit, default_shelf_life_days, is_system, created_by)
            VALUES (#{name}, #{category}, #{defaultUnit}, #{defaultShelfLifeDays}, #{isSystem}, #{createdBy})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Ingredient ingredient);

    @Update("""
            UPDATE ingredient
            SET name = #{name}, category = #{category}, default_unit = #{defaultUnit},
                default_shelf_life_days = #{defaultShelfLifeDays}
            WHERE id = #{id}
            """)
    int update(Ingredient ingredient);

    @Delete("DELETE FROM ingredient WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("""
            SELECT
              (SELECT COUNT(*) FROM fridge_item WHERE ingredient_id = #{id})
              + (SELECT COUNT(*) FROM recipe_ingredient WHERE ingredient_id = #{id})
              + (SELECT COUNT(*) FROM shopping_item WHERE ingredient_id = #{id})
              + (SELECT COUNT(*) FROM user_avoid_ingredient WHERE ingredient_id = #{id})
            """)
    int countReferences(@Param("id") Long id);

    @Select("""
            <script>
            SELECT COUNT(*) FROM ingredient WHERE id IN
            <foreach collection="ids" item="id" open="(" separator="," close=")">#{id}</foreach>
            </script>
            """)
    int countByIds(@Param("ids") Collection<Long> ids);
}
