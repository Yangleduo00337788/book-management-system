package com.book.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.book.common.BusinessException;
import com.book.common.PageResult;
import com.book.dto.UserDTO;
import com.book.entity.SysUser;
import com.book.entity.SysUserPermission;
import com.book.entity.SysUserRole;
import com.book.mapper.SysMenuMapper;
import com.book.mapper.SysUserMapper;
import com.book.mapper.SysUserPermissionMapper;
import com.book.mapper.SysUserRoleMapper;
import com.book.service.UserService;
import com.book.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    private final SysUserRoleMapper userRoleMapper;
    private final SysUserPermissionMapper userPermissionMapper;
    private final SysMenuMapper menuMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public PageResult<UserVO> getUserPage(Integer page, Integer size, String keyword, Integer status) {
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getDeleted, 0);

        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        if (status != null) {
            wrapper.eq(SysUser::getStatus, status);
        }
        wrapper.orderByDesc(SysUser::getCreateTime);

        Page<SysUser> pageResult = page(new Page<>(page, size), wrapper);
        List<UserVO> records = BeanUtil.copyToList(pageResult.getRecords(), UserVO.class);

        return PageResult.of(records, pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public UserVO getUserById(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setRoles(baseMapper.selectRoleKeysByUserId(id));
        return vo;
    }

    @Override
    @Transactional
    public void createUser(UserDTO dto) {
        long count = count(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, dto.getUsername())
                .eq(SysUser::getDeleted, 0));
        if (count > 0) {
            throw BusinessException.badRequest("用户名已存在");
        }

        SysUser user = BeanUtil.copyProperties(dto, SysUser.class);
        user.setPassword(passwordEncoder.encode(dto.getPassword() != null ? dto.getPassword() : "123456"));
        user.setDeleted(0);
        user.setStatus(1);
        save(user);

        if (dto.getRoleId() != null) {
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(user.getId());
            userRole.setRoleId(dto.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    @Transactional
    public void updateUser(UserDTO dto) {
        SysUser user = getById(dto.getId());
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        SysUser update = BeanUtil.copyProperties(dto, SysUser.class);
        update.setPassword(null);
        updateById(update);

        if (dto.getRoleId() != null) {
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, dto.getId()));
            SysUserRole userRole = new SysUserRole();
            userRole.setUserId(dto.getId());
            userRole.setRoleId(dto.getRoleId());
            userRoleMapper.insert(userRole);
        }
    }

    @Override
    public void deleteUser(Long id) {
        SysUser user = getById(id);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }
        removeById(id);
    }

    @Override
    public void updateStatus(Long id, Integer status) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setStatus(status);
        updateById(user);
    }

    @Override
    public void resetPassword(Long id, String newPassword) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setPassword(passwordEncoder.encode(newPassword));
        updateById(user);
    }

    @Override
    public List<Long> getUserPermissionMenuIds(Long userId) {
        return userPermissionMapper.selectMenuIdsByUserId(userId);
    }

    @Override
    public List<Long> getUserRoleMenuIds(Long userId) {
        return menuMapper.selectRoleMenuIdsByUserId(userId);
    }

    @Override
    @Transactional
    public void updateUserPermissions(Long userId, List<Long> menuIds) {
        // 删除旧的个人权限
        userPermissionMapper.deleteByUserId(userId);

        // 插入新的个人权限
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysUserPermission permission = new SysUserPermission();
                permission.setUserId(userId);
                permission.setMenuId(menuId);
                userPermissionMapper.insert(permission);
            }
        }
    }
}
