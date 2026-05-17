package com.book.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.book.common.PageResult;
import com.book.dto.UserDTO;
import com.book.entity.SysUser;
import com.book.vo.UserVO;

import java.util.List;

public interface UserService extends IService<SysUser> {

    PageResult<UserVO> getUserPage(Integer page, Integer size, String keyword, Integer status);

    UserVO getUserById(Long id);

    void createUser(UserDTO dto);

    void updateUser(UserDTO dto);

    void deleteUser(Long id);

    void updateStatus(Long id, Integer status);

    void resetPassword(Long id, String newPassword);

    List<Long> getUserPermissionMenuIds(Long userId);

    List<Long> getUserRoleMenuIds(Long userId);

    void updateUserPermissions(Long userId, List<Long> menuIds);
}
