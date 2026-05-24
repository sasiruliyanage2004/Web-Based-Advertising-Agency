package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.service.NotificationService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = Controller.class)
public class GlobalAttributesAdvice {

    private final NotificationService notificationService;
    private final UserService userService;

    public GlobalAttributesAdvice(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute("globalUnreadCount")
    public long globalUnreadCount() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !auth.isAuthenticated() || auth.getName() == null) return 0;
        return userService.findByUsername(auth.getName())
                .map(u -> notificationService.getUnreadCountByUser(u))
                .orElse(0L);
    }

    @ModelAttribute("globalUsername")
    public String globalUsername() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        return auth != null ? auth.getName() : "";
    }
}


