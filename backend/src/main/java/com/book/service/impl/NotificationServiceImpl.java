package com.book.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.book.common.PageResult;
import com.book.entity.SysNotification;
import com.book.entity.SysUser;
import com.book.mapper.SysNotificationMapper;
import com.book.mapper.SysUserMapper;
import com.book.service.NotificationService;
import com.book.websocket.NotificationWebSocketHandler;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final SysNotificationMapper notificationMapper;
    private final SysUserMapper userMapper;
    private final NotificationWebSocketHandler webSocketHandler;

    @Override
    public PageResult<SysNotification> getNotificationPage(Integer page, Integer size, Long userId, Integer type) {
        LambdaQueryWrapper<SysNotification> wrapper = new LambdaQueryWrapper<>();
        if (userId != null) {
            wrapper.eq(SysNotification::getUserId, userId);
        }
        if (type != null) {
            wrapper.eq(SysNotification::getType, type);
        }
        wrapper.orderByDesc(SysNotification::getCreateTime);

        Page<SysNotification> pageResult = notificationMapper.selectPage(new Page<>(page, size), wrapper);
        return PageResult.of(pageResult.getRecords(), pageResult.getTotal(), pageResult.getSize(), pageResult.getCurrent());
    }

    @Override
    public List<SysNotification> getAllByUserId(Long userId) {
        return notificationMapper.selectList(
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, userId)
                        .orderByDesc(SysNotification::getCreateTime)
                        .last("LIMIT 50"));
    }

    @Override
    public List<SysNotification> getUnreadByUserId(Long userId) {
        return notificationMapper.selectList(
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, userId)
                        .eq(SysNotification::getIsRead, 0)
                        .orderByDesc(SysNotification::getCreateTime));
    }

    @Override
    public int getUnreadCount(Long userId) {
        return Math.toIntExact(notificationMapper.selectCount(
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, userId)
                        .eq(SysNotification::getIsRead, 0)));
    }

    @Override
    public void publish(SysNotification notification) {
        if (notification.getUserId() == null || notification.getUserId() == 0) {
            List<SysUser> users = userMapper.selectList(
                    new LambdaQueryWrapper<SysUser>().eq(SysUser::getDeleted, 0));
            for (SysUser user : users) {
                SysNotification n = new SysNotification();
                n.setUserId(user.getId());
                n.setTitle(notification.getTitle());
                n.setContent(notification.getContent());
                n.setType(notification.getType());
                n.setIsRead(0);
                notificationMapper.insert(n);
                webSocketHandler.sendToUser(user.getId(), n);
            }
        } else {
            notification.setIsRead(0);
            notificationMapper.insert(notification);
            webSocketHandler.sendToUser(notification.getUserId(), notification);
        }
    }

    @Override
    public void replyFromUser(Long userId, String title, String content) {
        // Get user info for the reply title
        SysUser user = userMapper.selectById(userId);
        String userName = user != null ? (user.getRealName() != null ? user.getRealName() : user.getUsername()) : "用户" + userId;

        // Send reply to admin users
        List<SysUser> admins = userMapper.selectList(
                new LambdaQueryWrapper<SysUser>()
                        .eq(SysUser::getDeleted, 0));

        // Find admin users via role
        List<String> adminRoles = userMapper.selectRoleKeysByUserId(userId);
        boolean isAdmin = adminRoles.contains("admin");

        for (SysUser admin : admins) {
            List<String> roles = userMapper.selectRoleKeysByUserId(admin.getId());
            if (roles.contains("admin") || roles.contains("librarian")) {
                SysNotification n = new SysNotification();
                n.setUserId(admin.getId());
                n.setTitle(title != null ? title : "用户回复");
                n.setContent("来自 [" + userName + "] 的回复:\n" + content);
                n.setType(1);
                n.setIsRead(0);
                notificationMapper.insert(n);
                webSocketHandler.sendToUser(admin.getId(), n);
            }
        }
    }

    @Override
    public void markAsRead(Long id, Long userId) {
        SysNotification notification = notificationMapper.selectById(id);
        if (notification != null && notification.getUserId().equals(userId)) {
            notification.setIsRead(1);
            notificationMapper.updateById(notification);
        }
    }

    @Override
    public void markAllAsRead(Long userId) {
        SysNotification update = new SysNotification();
        update.setIsRead(1);
        notificationMapper.update(update,
                new LambdaQueryWrapper<SysNotification>()
                        .eq(SysNotification::getUserId, userId)
                        .eq(SysNotification::getIsRead, 0));
    }

    @Override
    public void deleteNotification(Long id) {
        notificationMapper.deleteById(id);
    }
}
