package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.Comment;
import com.example.Web_Based.Advertising.Agency.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CommentRepository extends JpaRepository<Comment, Long> {
    
    List<Comment> findByAdvertisement(Advertisement advertisement);
    
    List<Comment> findByUser(User user);
    
    @Query("SELECT c FROM Comment c WHERE c.advertisement = :advertisement ORDER BY c.createdAt DESC")
    List<Comment> findByAdvertisementOrderByCreatedAtDesc(@Param("advertisement") Advertisement advertisement);
    
    @Query("SELECT c FROM Comment c WHERE c.user = :user ORDER BY c.createdAt DESC")
    List<Comment> findByUserOrderByCreatedAtDesc(@Param("user") User user);
}
