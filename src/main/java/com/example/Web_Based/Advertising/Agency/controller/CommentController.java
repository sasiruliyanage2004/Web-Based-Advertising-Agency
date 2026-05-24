package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.Comment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.CommentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
@RequestMapping("/comments")
public class CommentController {

    @Autowired
    private CommentService commentService;

    @Autowired
    private AdvertisementService advertisementService;

    @Autowired
    private UserService userService;

    @PostMapping("/create/{advertisementId}")
    public String createComment(@PathVariable Long advertisementId,
                              @RequestParam String content,
                              Authentication authentication) {
        Advertisement advertisement = advertisementService.getAdvertisementById(advertisementId);
        if (advertisement == null) {
            return "error/404";
        }

        User user = userService.getCurrentUser(authentication);
        commentService.createComment(content, advertisement, user);

        return "redirect:/campaigns/" + advertisement.getCampaign().getId() + "/advertisements";
    }

    @GetMapping("/edit/{id}")
    public String showEditCommentForm(@PathVariable Long id, Model model, Authentication authentication) {
        Comment comment = commentService.getCommentById(id);
        if (comment == null) {
            return "error/404";
        }

        User currentUser = userService.getCurrentUser(authentication);
        if (!comment.getUser().getId().equals(currentUser.getId())) {
            return "error/403";
        }

        model.addAttribute("comment", comment);
        return "comment/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateComment(@PathVariable Long id,
                              @RequestParam String content,
                              Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            Comment comment = commentService.updateComment(id, content, currentUser);

            return "redirect:/campaigns/" + comment.getAdvertisement().getCampaign().getId() + "/advertisements";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }

    @PostMapping("/delete/{id}")
    public String deleteComment(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            Comment comment = commentService.getCommentById(id);

            if (comment != null) {
                Long campaignId = comment.getAdvertisement().getCampaign().getId();
                commentService.deleteComment(id, currentUser);
                return "redirect:/campaigns/" + campaignId + "/advertisements";
            }

            return "error/404";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }

    @GetMapping("/my-comments")
    public String getMyComments(Model model, Authentication authentication) {
        User user = userService.getCurrentUser(authentication);
        List<Comment> comments = commentService.getCommentsByUser(user);
        model.addAttribute("comments", comments);

        return "comment/my-comments";
    }
}
