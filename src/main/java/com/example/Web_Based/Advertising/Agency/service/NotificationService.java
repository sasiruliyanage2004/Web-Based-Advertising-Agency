package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Notification;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.NotificationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class NotificationService {
    
    private final NotificationRepository notificationRepository;
    
    public NotificationService(NotificationRepository notificationRepository) {
        this.notificationRepository = notificationRepository;
    }
    
    public Notification createNotification(User user, String title, String message) {
        Notification notification = new Notification();
        notification.setUser(user);
        notification.setTitle(title);
        notification.setMessage(message);
        notification.setReadFlag(false);
        notification.setCreatedAt(LocalDateTime.now());
        
        return notificationRepository.save(notification);
    }
    
    public List<Notification> getNotificationsByUser(User user) {
        return notificationRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public List<Notification> getUnreadNotificationsByUser(User user) {
        return notificationRepository.findByUserAndReadFlagFalseOrderByCreatedAtDesc(user);
    }
    
    public long getUnreadCountByUser(User user) {
        return notificationRepository.countByUserAndReadFlagFalse(user);
    }
    
    public Notification markAsRead(Long notificationId) {
        Notification notification = notificationRepository.findById(notificationId)
            .orElseThrow(() -> new RuntimeException("Notification not found"));
        notification.setReadFlag(true);
        return notificationRepository.save(notification);
    }
    
    public Optional<Notification> getNotificationById(Long id) {
        return notificationRepository.findById(id);
    }
    
    public void deleteNotification(Long notificationId) {
        notificationRepository.deleteById(notificationId);
    }
    
    public void deleteAllNotificationsByUser(User user) {
        notificationRepository.deleteByUser(user);
    }
    
    // Specific notification types
    public Notification createWaitingForApprovalNotification(User user, String campaignName) {
        return createNotification(user, "Campaign Submitted", 
            "Your campaign '" + campaignName + "' has been submitted and is waiting for approval.");
    }
    
    public Notification createApprovalReceivedNotification(User user, String campaignName) {
        return createNotification(user, "Campaign Approved", 
            "Your campaign '" + campaignName + "' has been approved and is now live!");
    }
    
    public Notification createCampaignRejectedNotification(User user, String campaignName, String reason) {
        return createNotification(user, "Campaign Rejected", 
            "Your campaign '" + campaignName + "' was rejected. Reason: " + reason);
    }
}