package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Notification;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.NotificationService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/my-notifications")
public class NotificationManagementController {
    
    private final NotificationService notificationService;
    private final UserService userService;
    
    public NotificationManagementController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }
    
    @GetMapping
    public String listNotifications(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Notification> notifications = notificationService.getNotificationsByUser(user);
        long unreadCount = notificationService.getUnreadCountByUser(user);
        
        model.addAttribute("notifications", notifications);
        model.addAttribute("unreadCount", unreadCount);
        
        return "notification/list";
    }
    
    @PostMapping("/{id}/mark-read")
    public String markAsRead(@PathVariable Long id,
                           Authentication authentication,
                           RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            Notification notification = notificationService.markAsRead(id);
            
            // Verify ownership
            if (!notification.getUser().getId().equals(user.getId())) {
                return "redirect:/my-notifications";
            }
            
            redirectAttributes.addFlashAttribute("successMessage", "Notification marked as read!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error marking notification as read: " + e.getMessage());
        }
        
        return "redirect:/my-notifications";
    }
    
    @PostMapping("/{id}/delete")
    public String deleteNotification(@PathVariable Long id,
                                   Authentication authentication,
                                   RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Verify ownership before deletion
            Notification notification = notificationService.getNotificationsByUser(user).stream()
                .filter(n -> n.getId().equals(id))
                .findFirst()
                .orElse(null);
            
            if (notification == null) {
                redirectAttributes.addFlashAttribute("errorMessage", "Notification not found or access denied!");
                return "redirect:/my-notifications";
            }
            
            notificationService.deleteNotification(id);
            redirectAttributes.addFlashAttribute("successMessage", "Notification deleted successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting notification: " + e.getMessage());
        }
        
        return "redirect:/my-notifications";
    }
    
    @PostMapping("/mark-all-read")
    public String markAllAsRead(Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            List<Notification> unreadNotifications = notificationService.getUnreadNotificationsByUser(user);
            for (Notification notification : unreadNotifications) {
                notificationService.markAsRead(notification.getId());
            }
            
            redirectAttributes.addFlashAttribute("successMessage", "All notifications marked as read!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error marking notifications as read: " + e.getMessage());
        }
        
        return "redirect:/my-notifications";
    }
    
    @PostMapping("/delete-all")
    public String deleteAllNotifications(Authentication authentication,
                                       RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            notificationService.deleteAllNotificationsByUser(user);
            redirectAttributes.addFlashAttribute("successMessage", "All notifications deleted successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting notifications: " + e.getMessage());
        }
        
        return "redirect:/my-notifications";
    }
}
