package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.SysUser;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserMapper extends BaseMapper<SysUser> {

    @Select("SELECT r.role_key FROM sys_role r " +
            "INNER JOIN sys_user_role ur ON r.id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND r.status = 1")
    List<String> selectRoleKeysByUserId(@Param("userId") Long userId);

    @Select("SELECT DISTINCT m.permission FROM sys_menu m " +
            "INNER JOIN sys_role_menu rm ON m.id = rm.menu_id " +
            "INNER JOIN sys_user_role ur ON rm.role_id = ur.role_id " +
            "WHERE ur.user_id = #{userId} AND m.status = 1 AND m.permission IS NOT NULL " +
            "UNION " +
            "SELECT DISTINCT m.permission FROM sys_menu m " +
            "INNER JOIN sys_user_permission up ON m.id = up.menu_id " +
            "WHERE up.user_id = #{userId} AND m.status = 1 AND m.permission IS NOT NULL")
    List<String> selectPermissionsByUserId(@Param("userId") Long userId);

    @Select("SELECT id,username,password,real_name,email,phone,avatar,gender,status," +
            "max_borrow_count,borrow_day_limit,last_login_time,last_login_ip," +
            "create_time,update_time,deleted FROM sys_user WHERE username=#{username} AND deleted=1 LIMIT 1")
    SysUser selectDeletedByUsername(@Param("username") String username);
}
