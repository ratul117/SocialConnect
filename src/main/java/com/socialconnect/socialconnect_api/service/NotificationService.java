
package com.socialconnect.socialconnect_api.service;

import com.socialconnect.socialconnect_api.entity.Notification;
import com.socialconnect.socialconnect_api.repository.NotificationRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;

    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }

    // Create notification
    public Notification createNotification(
            String recipientEmail,
            String senderEmail,
            String message,
            Long postId) {

        if (recipientEmail.equals(senderEmail)) {
            return null;
        }

        Notification notification = new Notification();

        notification.setRecipientEmail(recipientEmail);
        notification.setSenderEmail(senderEmail);
        notification.setMessage(message);
        notification.setPostId(postId);
        notification.setRead(false);

        return notificationRepository.save(notification);
    }

    // Get all notifications
    public List<Notification> getMyNotifications(String email) {
        return notificationRepository
                .findByRecipientEmailOrderByCreatedAtDesc(email);
    }

    // Get unread notifications
    public List<Notification> getUnreadNotifications(String email) {
        return notificationRepository
                .findByRecipientEmailAndIsReadFalseOrderByCreatedAtDesc(email);
    }

    // Count unread notifications
    public long getUnreadCount(String email) {
        return notificationRepository
                .countByRecipientEmailAndIsReadFalse(email);
    }

    // Mark notification as read
    public Notification markAsRead(Long notificationId, String email) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getRecipientEmail().equals(email)) {
            throw new RuntimeException("Access denied");
        }

        notification.setRead(true);

        return notificationRepository.save(notification);
    }

    // Delete notification
    public void deleteNotification(Long notificationId, String email) {

        Notification notification = notificationRepository
                .findById(notificationId)
                .orElseThrow(() ->
                        new RuntimeException("Notification not found"));

        if (!notification.getRecipientEmail().equals(email)) {
            throw new RuntimeException("Access denied");
        }

        notificationRepository.delete(notification);
    }
}
