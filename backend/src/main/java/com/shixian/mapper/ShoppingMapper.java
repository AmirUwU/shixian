package com.shixian.mapper;

import com.shixian.entity.ShoppingItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface ShoppingMapper {

    @Select("""
            SELECT * FROM shopping_item
            WHERE user_id = #{userId}
            ORDER BY `checked` ASC, updated_at DESC, id DESC
            """)
    List<ShoppingItem> findByUser(@Param("userId") Long userId);

    @Select("SELECT * FROM shopping_item WHERE id = #{id}")
    ShoppingItem findById(@Param("id") Long id);

    @Select("SELECT * FROM shopping_item WHERE user_id = #{userId} AND ingredient_id = #{ingredientId}")
    ShoppingItem findByUserAndIngredient(@Param("userId") Long userId, @Param("ingredientId") Long ingredientId);

    @Insert("""
            INSERT INTO shopping_item (user_id, ingredient_id, quantity, `checked`)
            VALUES (#{userId}, #{ingredientId}, #{quantity}, #{checked})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(ShoppingItem item);

    @Update("""
            UPDATE shopping_item
            SET quantity = #{quantity}, `checked` = #{checked}
            WHERE id = #{id}
            """)
    int update(ShoppingItem item);

    @Delete("DELETE FROM shopping_item WHERE id = #{id}")
    int deleteById(@Param("id") Long id);

    @Select("SELECT COUNT(*) FROM shopping_item WHERE user_id = #{userId} AND `checked` = 0")
    int countPending(@Param("userId") Long userId);
}
