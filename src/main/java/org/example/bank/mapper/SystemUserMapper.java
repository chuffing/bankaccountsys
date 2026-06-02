package org.example.bank.mapper;

import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;
import org.example.bank.entity.SystemUser;

@Mapper
public interface SystemUserMapper {

    @Select("SELECT " +
            "id, " +
            "username, " +
            "password, " +
            "real_name AS realName, " +
            "role, " +
            "status, " +
            "created_time AS createdTime, " +
            "updated_time AS updatedTime " +
            "FROM system_user " +
            "WHERE username = #{username}")
    SystemUser findByUsername(String username);
}
