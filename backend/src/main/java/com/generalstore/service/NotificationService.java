package com.generalstore.service;

import com.generalstore.dto.NotificationDTO;
import java.util.List;

public interface NotificationService {
    List<NotificationDTO> getNotificationsByUserId(Long userId);
    List<NotificationDTO> getUnreadNotificationsByUserId(Long userId);
    long getUnreadCount(Long userId);
    void markAsRead(Long userId, Long notificationId);
    void markAllAsRead(Long userId);
}
