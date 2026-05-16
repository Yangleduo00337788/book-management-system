package com.book.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.book.entity.SysUserPermission;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SysUserPermissionMapper extends BaseMapper<SysUserPermission> {

    @Select("SELECT menu_id FROM sys_user_permission WHERE user_id = #{userId}")
    List<Long> selectMenuIdsByUserId(@Param("userId") Long userId);

    @Delete("DELETE FROM sys_user_permission WHERE user_id = #{userId}")
    int deleteByUserId(@Param("userId") Long userId);
}
