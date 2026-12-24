package com.shixian.mapper;

import com.shixian.entity.FridgeItem;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

import java.util.List;

public interface FridgeMapper {

    @Select("SELECT * FROM fridge_item WHERE user_id = #{userId} ORDER BY expire_date ASC, id ASC")
    List<FridgeItem> findByUser(@Param("userId") Long userId);

    @Select("SELECT * FROM fridge_item WHERE id = #{id}")
    FridgeItem findById(@Param("id") Long id);

    @Insert("""
            INSERT INTO fridge_item (user_id, ingredient_id, quantity, purchase_date, expire_date)
            VALUES (#{userId}, #{ingredientId}, #{quantity}, #{purchaseDate}, #{expireDate})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(FridgeItem item);

    @Update("""
            UPDATE fridge_item
            SET quantity = #{quantity}, purchase_date = #{purchaseDate}, expire_date = #{expireDate}
            WHERE id = #{id}
            """)
    int update(FridgeItem item);

    @Delete("DELETE FROM fridge_item WHERE id = #{id}")
    int deleteById(@Param("id") Long id);
}
