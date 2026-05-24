package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.Comment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.CommentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class CommentService {
    
    @Autowired
    private CommentRepository commentRepository;
    
    public Comment createComment(String content, Advertisement advertisement, User user) {
        Comment comment = new Comment();
        comment.setContent(content);
        comment.setAdvertisement(advertisement);
        comment.setUser(user);
        comment.setCreatedAt(LocalDateTime.now());
        comment.setUpdatedAt(LocalDateTime.now());
        
        return commentRepository.save(comment);
    }
    
    public Comment updateComment(Long id, String content, User user) {
        Optional<Comment> optionalComment = commentRepository.findById(id);
        if (optionalComment.isPresent()) {
            Comment comment = optionalComment.get();
            
            // Check if user owns the comment
            if (!comment.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You can only edit your own comments");
            }
            
            comment.setContent(content);
            comment.setUpdatedAt(LocalDateTime.now());
            
            return commentRepository.save(comment);
        }
        throw new RuntimeException("Comment not found");
    }
    
    public void deleteComment(Long id, User user) {
        Optional<Comment> optionalComment = commentRepository.findById(id);
        if (optionalComment.isPresent()) {
            Comment comment = optionalComment.get();
            
            // Check if user owns the comment
            if (!comment.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You can only delete your own comments");
            }
            
            commentRepository.delete(comment);
        } else {
            throw new RuntimeException("Comment not found");
        }
    }
    
    public List<Comment> getCommentsByAdvertisement(Advertisement advertisement) {
        return commentRepository.findByAdvertisementOrderByCreatedAtDesc(advertisement);
    }
    
    public List<Comment> getCommentsByUser(User user) {
        return commentRepository.findByUserOrderByCreatedAtDesc(user);
    }
    
    public Comment getCommentById(Long id) {
        return commentRepository.findById(id).orElse(null);
    }
}
