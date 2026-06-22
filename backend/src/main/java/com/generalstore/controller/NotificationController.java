package com.generalstore.controller;

import com.generalstore.dto.MessageResponse;
import com.generalstore.dto.NotificationDTO;
import com.generalstore.security.UserDetailsImpl;
import com.generalstore.service.NotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@CrossOrigin(origins = "*", maxAge = 3600)
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("hasAnyRole('CUSTOMER', 'ADMIN')")
public class NotificationController {

    @Autowired
    private NotificationService notificationService;

    private Long getCurrentUserId() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        UserDetailsImpl userDetails = (UserDetailsImpl) authentication.getPrincipal();
        return userDetails.getId();
    }

    @GetMapping
    public ResponseEntity<List<NotificationDTO>> getMyNotifications() {
        return ResponseEntity.ok(notificationService.getNotificationsByUserId(getCurrentUserId()));
    }

    @GetMapping("/unread")
    public ResponseEntity<List<NotificationDTO>> getMyUnreadNotifications() {
        return ResponseEntity.ok(notificationService.getUnreadNotificationsByUserId(getCurrentUserId()));
    }

    @GetMapping("/unread-count")
    public ResponseEntity<Long> getMyUnreadCount() {
        return ResponseEntity.ok(notificationService.getUnreadCount(getCurrentUserId()));
    }

    @PutMapping("/{id}/read")
    public ResponseEntity<MessageResponse> markRead(@PathVariable Long id) {
        notificationService.markAsRead(getCurrentUserId(), id);
        return ResponseEntity.ok(new MessageResponse("Notification marked as read"));
    }

    @PutMapping("/read-all")
    public ResponseEntity<MessageResponse> markAllRead() {
        notificationService.markAllAsRead(getCurrentUserId());
        return ResponseEntity.ok(new MessageResponse("All notifications marked as read"));
    }
}
