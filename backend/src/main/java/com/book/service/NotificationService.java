package com.book.service;

import com.book.common.PageResult;
import com.book.entity.SysNotification;

import java.util.List;

public interface NotificationService {

    PageResult<SysNotification> getNotificationPage(Integer page, Integer size, Long userId, Integer type);

    List<SysNotification> getAllByUserId(Long userId);

    List<SysNotification> getUnreadByUserId(Long userId);

    int getUnreadCount(Long userId);

    void publish(SysNotification notification);

    void replyFromUser(Long userId, String title, String content);

    void markAsRead(Long id, Long userId);

    void markAllAsRead(Long userId);

    void deleteNotification(Long id);
}
