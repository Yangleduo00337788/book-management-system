package com.book.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.book.common.BusinessException;
import com.book.dto.LoginDTO;
import com.book.dto.RegisterDTO;
import com.book.entity.SysUser;
import com.book.entity.SysUserRole;
import com.book.mapper.SysUserMapper;
import com.book.mapper.SysUserRoleMapper;
import com.book.service.AuthService;
import com.book.vo.UserVO;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper userMapper;
    private final SysUserRoleMapper userRoleMapper;
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public UserVO login(LoginDTO dto, String ip) {
        SysUser user = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, dto.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );

        if (user == null) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        if (user.getStatus() == 0) {
            throw BusinessException.badRequest("账号已被禁用");
        }

        if (!passwordEncoder.matches(dto.getPassword(), user.getPassword())) {
            throw BusinessException.badRequest("用户名或密码错误");
        }

        StpUtil.login(user.getId());

        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(ip);
        userMapper.updateById(user);

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setRoles(userMapper.selectRoleKeysByUserId(user.getId()));
        vo.setPermissions(userMapper.selectPermissionsByUserId(user.getId()));

        return vo;
    }

    @Override
    public UserVO register(RegisterDTO dto) {
        // 检查用户名是否已被活跃用户使用
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, dto.getUsername())
                        .eq(SysUser::getDeleted, 0)
        );
        if (count > 0) {
            throw BusinessException.badRequest("用户名已存在");
        }

        // 检查是否有软删除的同名用户，有则复用该记录
        SysUser deletedUser = userMapper.selectDeletedByUsername(dto.getUsername());

        SysUser user;
        if (deletedUser != null) {
            // 复用软删除的账号
            user = deletedUser;
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setRealName(dto.getRealName() != null ? dto.getRealName() : dto.getUsername());
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            user.setStatus(1);
            user.setDeleted(0);
            userMapper.updateById(user);
            // 清理旧的角色关联
            userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>()
                    .eq(SysUserRole::getUserId, user.getId()));
        } else {
            // 创建新用户
            user = new SysUser();
            user.setUsername(dto.getUsername());
            user.setPassword(passwordEncoder.encode(dto.getPassword()));
            user.setRealName(dto.getRealName() != null ? dto.getRealName() : dto.getUsername());
            user.setEmail(dto.getEmail());
            user.setPhone(dto.getPhone());
            user.setStatus(1);
            user.setMaxBorrowCount(5);
            user.setBorrowDayLimit(30);
            user.setDeleted(0);
            userMapper.insert(user);
        }

        // 分配读者角色(role_id=3)
        SysUserRole userRole = new SysUserRole();
        userRole.setUserId(user.getId());
        userRole.setRoleId(3L);
        userRoleMapper.insert(userRole);

        // 自动登录
        StpUtil.login(user.getId());

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setRoles(userMapper.selectRoleKeysByUserId(user.getId()));
        vo.setPermissions(userMapper.selectPermissionsByUserId(user.getId()));

        return vo;
    }

    @Override
    public void logout() {
        StpUtil.logout();
    }

    @Override
    public UserVO getCurrentUser() {
        Long userId = StpUtil.getLoginIdAsLong();
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw BusinessException.notFound("用户不存在");
        }

        UserVO vo = BeanUtil.copyProperties(user, UserVO.class);
        vo.setRoles(userMapper.selectRoleKeysByUserId(userId));
        vo.setPermissions(userMapper.selectPermissionsByUserId(userId));

        return vo;
    }

    @Override
    public void initAdminPassword() {
        SysUser admin = userMapper.selectOne(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getUsername, "admin")
        );

        if (admin == null) {
            throw BusinessException.notFound("管理员账号不存在");
        }

        String encodedPassword = passwordEncoder.encode("admin123");
        admin.setPassword(encodedPassword);
        userMapper.updateById(admin);
    }
}
