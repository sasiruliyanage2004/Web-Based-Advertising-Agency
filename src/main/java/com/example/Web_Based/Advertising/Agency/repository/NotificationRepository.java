package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Notification;
import com.example.Web_Based.Advertising.Agency.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface NotificationRepository extends JpaRepository<Notification, Long> {
    List<Notification> findTop20ByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserOrderByCreatedAtDesc(User user);
    List<Notification> findByUserAndReadFlagFalseOrderByCreatedAtDesc(User user);
    long countByUserAndReadFlagFalse(User user);
    void deleteByUser(User user);
}


