package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.model.Comment;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.CampaignService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import com.example.Web_Based.Advertising.Agency.service.CommentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Controller
@RequestMapping("/advertisements")
public class AdvertisementController {

    @Autowired
    private AdvertisementService advertisementService;

    @Autowired
    private CampaignService campaignService;

    @Autowired
    private UserService userService;

    @Autowired
    private CommentService commentService;

    @GetMapping("/campaign/{campaignId}")
    public String getAdvertisementsByCampaign(@PathVariable Long campaignId, Model model) {
        Campaign campaign = campaignService.getById(campaignId);
        if (campaign == null) return "error/404";

        List<Advertisement> advertisements = advertisementService.getAdvertisementsByCampaign(campaign);

        for (Advertisement advertisement : advertisements) {
            List<Comment> comments = commentService.getCommentsByAdvertisement(advertisement);
            advertisement.setComments(comments);
        }

        model.addAttribute("campaign", campaign);
        model.addAttribute("advertisements", advertisements);

        return "advertisement/list";
    }

    @GetMapping("/create/{campaignId}")
    public String showCreateAdvertisementForm(@PathVariable Long campaignId, Model model) {
        Campaign campaign = campaignService.getById(campaignId);
        if (campaign == null) return "error/404";

        model.addAttribute("campaign", campaign);
        model.addAttribute("advertisement", new Advertisement());

        return "advertisement/form";
    }

    @PostMapping("/create/{campaignId}")
    public String createAdvertisement(@PathVariable Long campaignId,
                                      @RequestParam String title,
                                      @RequestParam String content,
                                      @RequestParam(required = false) MultipartFile imageFile,
                                      Authentication authentication) throws IOException {
        Campaign campaign = campaignService.getById(campaignId);
        if (campaign == null) return "error/404";

        User user = userService.getCurrentUser(authentication);
        advertisementService.createAdvertisement(title, content, campaign, user, imageFile);

        return "redirect:/campaigns/" + campaignId + "/advertisements";
    }

    @GetMapping("/edit/{id}")
    public String showEditAdvertisementForm(@PathVariable Long id, Model model, Authentication authentication) {
        Advertisement advertisement = advertisementService.getAdvertisementById(id);
        if (advertisement == null) return "error/404";

        User currentUser = userService.getCurrentUser(authentication);
        if (!advertisement.getUser().getId().equals(currentUser.getId())) return "error/403";

        model.addAttribute("advertisement", advertisement);
        return "advertisement/edit";
    }

    @PostMapping("/edit/{id}")
    public String updateAdvertisement(@PathVariable Long id,
                                      @RequestParam String title,
                                      @RequestParam String content,
                                      @RequestParam(required = false) MultipartFile imageFile) throws IOException {
        advertisementService.updateAdvertisement(id, title, content, imageFile);
        Long campaignId = advertisementService.getAdvertisementById(id).getCampaign().getId();
        return "redirect:/campaigns/" + campaignId + "/advertisements";
    }

    @PostMapping("/delete/{id}")
    public String deleteAdvertisement(@PathVariable Long id) {
        Advertisement advertisement = advertisementService.getAdvertisementById(id);
        if (advertisement != null) {
            Long campaignId = advertisement.getCampaign().getId();
            advertisementService.deleteAdvertisement(id);
            return "redirect:/campaigns/" + campaignId + "/advertisements";
        }
        return "error/404";
    }

    @GetMapping("/my-ads")
    @Transactional(readOnly = true)
    public String getMyAdvertisements(Model model, Authentication authentication) {
        User user = userService.getCurrentUser(authentication);
        List<Advertisement> advertisements = advertisementService.getAdvertisementsByUser(user);
        model.addAttribute("advertisements", advertisements);
        return "advertisement/my-ads";
    }

    @GetMapping("/pending")
    public String getPendingAdvertisements(Model model) {
        List<Advertisement> advertisements = advertisementService.getPendingAdvertisements();
        model.addAttribute("advertisements", advertisements);
        return "advertisement/pending";
    }

    @PostMapping("/approve/{id}")
    public String approveAdvertisement(@PathVariable Long id) {
        advertisementService.approveAdvertisement(id);
        return "redirect:/advertisements/pending";
    }

    @PostMapping("/reject/{id}")
    public String rejectAdvertisement(@PathVariable Long id) {
        advertisementService.rejectAdvertisement(id);
        return "redirect:/advertisements/pending";
    }
}
