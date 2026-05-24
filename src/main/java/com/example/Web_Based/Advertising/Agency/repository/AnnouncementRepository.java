package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Announcement;
import com.example.Web_Based.Advertising.Agency.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AnnouncementRepository extends JpaRepository<Announcement, Long> {
    
    List<Announcement> findByAdmin(User admin);
    
    List<Announcement> findByIsActiveTrue();
    
    @Query("SELECT a FROM Announcement a WHERE a.isActive = true ORDER BY a.createdAt DESC")
    List<Announcement> findActiveAnnouncementsOrderByCreatedAtDesc();
    
    @Query("SELECT a FROM Announcement a WHERE a.admin = :admin ORDER BY a.createdAt DESC")
    List<Announcement> findByAdminOrderByCreatedAtDesc(@Param("admin") User admin);
}
