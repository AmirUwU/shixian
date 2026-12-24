package com.shixian.mapper;

import com.shixian.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

public interface UserMapper {

    @Select("SELECT * FROM app_user WHERE username = #{username} LIMIT 1")
    User findByUsername(@Param("username") String username);

    @Select("SELECT * FROM app_user WHERE id = #{id}")
    User findById(@Param("id") Long id);

    @Insert("INSERT INTO app_user (username, password_hash, nickname) VALUES (#{username}, #{passwordHash}, #{nickname})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(User user);
}
