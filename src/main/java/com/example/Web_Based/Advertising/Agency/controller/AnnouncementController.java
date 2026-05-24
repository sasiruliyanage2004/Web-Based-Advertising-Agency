package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Announcement;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.AnnouncementService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/announcements")
public class AnnouncementController {
    
    @Autowired
    private AnnouncementService announcementService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/")
    public String getAllAnnouncements(Model model) {
        List<Announcement> announcements = announcementService.getAllAnnouncements();
        model.addAttribute("announcements", announcements);
        
        return "announcement/list";
    }
    
    @GetMapping("/active")
    public String getActiveAnnouncements(Model model) {
        List<Announcement> announcements = announcementService.getActiveAnnouncements();
        model.addAttribute("announcements", announcements);
        
        return "announcement/active";
    }
    
    @GetMapping("/create")
    public String showCreateAnnouncementForm(Model model) {
        model.addAttribute("announcement", new Announcement());
        return "announcement/form";
    }
    
    @PostMapping("/create")
    public String createAnnouncement(@RequestParam String title,
                                   @RequestParam String description,
                                   Authentication authentication) {
        User admin = userService.getCurrentUser(authentication);
        announcementService.createAnnouncement(title, description, admin);
        
        return "redirect:/announcements/";
    }
    
    @GetMapping("/edit/{id}")
    public String showEditAnnouncementForm(@PathVariable Long id, Model model, Authentication authentication) {
        Announcement announcement = announcementService.getAnnouncementById(id);
        if (announcement == null) {
            return "error/404";
        }
        
        User currentUser = userService.getCurrentUser(authentication);
        if (!currentUser.getRole().toString().equals("ADMIN")) {
            return "error/403";
        }
        
        model.addAttribute("announcement", announcement);
        return "announcement/edit";
    }
    
    @PostMapping("/edit/{id}")
    public String updateAnnouncement(@PathVariable Long id,
                                   @RequestParam String title,
                                   @RequestParam String description,
                                   Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            announcementService.updateAnnouncement(id, title, description, currentUser);
            
            return "redirect:/announcements/";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @PostMapping("/delete/{id}")
    public String deleteAnnouncement(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            announcementService.deleteAnnouncement(id, currentUser);
            
            return "redirect:/announcements/";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @PostMapping("/toggle/{id}")
    public String toggleAnnouncementStatus(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            announcementService.toggleAnnouncementStatus(id, currentUser);
            
            return "redirect:/announcements/";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @GetMapping("/my-announcements")
    public String getMyAnnouncements(Model model, Authentication authentication) {
        User admin = userService.getCurrentUser(authentication);
        List<Announcement> announcements = announcementService.getAnnouncementsByAdmin(admin);
        model.addAttribute("announcements", announcements);
        
        return "announcement/my-announcements";
    }
}
