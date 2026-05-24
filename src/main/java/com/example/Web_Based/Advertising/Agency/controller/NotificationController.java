package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.NotificationService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String list(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.findByUsername(principal.getUsername()).orElseThrow();
        model.addAttribute("notifications", notificationService.getNotificationsByUser(user));
        model.addAttribute("unreadCount", notificationService.getUnreadCountByUser(user));
        return "notification/list";
    }

    @PostMapping("/{id}/read")
    public String markRead(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        userService.findByUsername(principal.getUsername()).orElseThrow();
        notificationService.markAsRead(id);
        return "redirect:/notifications";
    }
}


