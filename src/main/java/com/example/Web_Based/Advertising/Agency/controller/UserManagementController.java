package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import com.example.Web_Based.Advertising.Agency.service.NotificationService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/user")
public class UserManagementController {
    
    private final UserService userService;
    private final NotificationService notificationService;
    private final PasswordEncoder passwordEncoder;
    
    public UserManagementController(UserService userService, 
                                  NotificationService notificationService,
                                  PasswordEncoder passwordEncoder) {
        this.userService = userService;
        this.notificationService = notificationService;
        this.passwordEncoder = passwordEncoder;
    }
    
    @GetMapping("/profile")
    public String viewProfile(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        model.addAttribute("unreadCount", notificationService.getUnreadCountByUser(user));
        return "profile/view";
    }
    
    @GetMapping("/profile/edit")
    public String editProfileForm(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        model.addAttribute("user", user);
        return "profile/edit";
    }
    
    @PostMapping("/profile/update")
    public String updateProfile(@Valid @ModelAttribute("user") User user,
                              BindingResult bindingResult,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "profile/edit";
        }
        
        try {
            String currentUsername = authentication.getName();
            User existingUser = userService.findByUsername(currentUsername)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Update only allowed fields
            existingUser.setEmail(user.getEmail());
            existingUser.setUsername(user.getUsername());
            
            userService.save(existingUser);
            redirectAttributes.addFlashAttribute("successMessage", "Profile updated successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating profile: " + e.getMessage());
        }
        
        return "redirect:/user/profile";
    }
    
    @GetMapping("/change-password")
    public String changePasswordForm(Model model) {
        model.addAttribute("changePasswordRequest", new com.example.Web_Based.Advertising.Agency.dto.ChangePasswordRequest());
        return "auth/change-password";
    }
    
    @PostMapping("/change-password")
    public String changePassword(@Valid @ModelAttribute("changePasswordRequest") 
                               com.example.Web_Based.Advertising.Agency.dto.ChangePasswordRequest request,
                               BindingResult bindingResult,
                               Authentication authentication,
                               RedirectAttributes redirectAttributes) {
        if (bindingResult.hasErrors()) {
            return "auth/change-password";
        }
        
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Verify current password
            if (!passwordEncoder.matches(request.getCurrentPassword(), user.getPassword())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Current password is incorrect");
                return "redirect:/user/change-password";
            }
            
            // Update password
            user.setPassword(passwordEncoder.encode(request.getNewPassword()));
            userService.save(user);
            
            redirectAttributes.addFlashAttribute("successMessage", "Password changed successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error changing password: " + e.getMessage());
        }
        
        return "redirect:/user/profile";
    }
    
    @PostMapping("/delete-account")
    public String deleteAccount(Authentication authentication,
                              @RequestParam("confirmPassword") String confirmPassword,
                              RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            // Verify password before deletion
            if (!passwordEncoder.matches(confirmPassword, user.getPassword())) {
                redirectAttributes.addFlashAttribute("errorMessage", "Password confirmation failed");
                return "redirect:/user/profile";
            }
            
            // Delete user account
            userService.deleteById(user.getId());
            
            redirectAttributes.addFlashAttribute("successMessage", "Account deleted successfully");
            return "redirect:/login?accountDeleted";
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting account: " + e.getMessage());
            return "redirect:/user/profile";
        }
    }
}
