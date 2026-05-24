package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Announcement;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.AnnouncementRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AnnouncementService {
    
    @Autowired
    private AnnouncementRepository announcementRepository;
    
    public Announcement createAnnouncement(String title, String description, User admin) {
        Announcement announcement = new Announcement();
        announcement.setTitle(title);
        announcement.setDescription(description);
        announcement.setAdmin(admin);
        announcement.setCreatedAt(LocalDateTime.now());
        announcement.setUpdatedAt(LocalDateTime.now());
        announcement.setActive(true);
        
        return announcementRepository.save(announcement);
    }
    
    public Announcement updateAnnouncement(Long id, String title, String description, User admin) {
        Optional<Announcement> optionalAnnouncement = announcementRepository.findById(id);
        if (optionalAnnouncement.isPresent()) {
            Announcement announcement = optionalAnnouncement.get();
            
            // Check if user is admin
            if (!admin.getRole().toString().equals("ADMIN")) {
                throw new RuntimeException("Only admins can update announcements");
            }
            
            announcement.setTitle(title);
            announcement.setDescription(description);
            announcement.setUpdatedAt(LocalDateTime.now());
            
            return announcementRepository.save(announcement);
        }
        throw new RuntimeException("Announcement not found");
    }
    
    public void deleteAnnouncement(Long id, User admin) {
        Optional<Announcement> optionalAnnouncement = announcementRepository.findById(id);
        if (optionalAnnouncement.isPresent()) {
            Announcement announcement = optionalAnnouncement.get();
            
            // Check if user is admin
            if (!admin.getRole().toString().equals("ADMIN")) {
                throw new RuntimeException("Only admins can delete announcements");
            }
            
            announcementRepository.delete(announcement);
        } else {
            throw new RuntimeException("Announcement not found");
        }
    }
    
    public List<Announcement> getActiveAnnouncements() {
        return announcementRepository.findActiveAnnouncementsOrderByCreatedAtDesc();
    }
    
    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAll();
    }
    
    public List<Announcement> getAnnouncementsByAdmin(User admin) {
        return announcementRepository.findByAdminOrderByCreatedAtDesc(admin);
    }
    
    public Announcement getAnnouncementById(Long id) {
        return announcementRepository.findById(id).orElse(null);
    }
    
    public Announcement toggleAnnouncementStatus(Long id, User admin) {
        Optional<Announcement> optionalAnnouncement = announcementRepository.findById(id);
        if (optionalAnnouncement.isPresent()) {
            Announcement announcement = optionalAnnouncement.get();
            
            // Check if user is admin
            if (!admin.getRole().toString().equals("ADMIN")) {
                throw new RuntimeException("Only admins can toggle announcement status");
            }
            
            announcement.setActive(!announcement.isActive());
            announcement.setUpdatedAt(LocalDateTime.now());
            
            return announcementRepository.save(announcement);
        }
        throw new RuntimeException("Announcement not found");
    }
}
