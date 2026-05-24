package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.Comment;
import com.example.Web_Based.Advertising.Agency.service.CampaignService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import com.example.Web_Based.Advertising.Agency.service.ClickService;
import com.example.Web_Based.Advertising.Agency.service.StarService;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.CommentService;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/campaigns")
public class CampaignController {

    private final CampaignService campaignService;
    private final UserService userService;
    private final ClickService clickService;
    private final StarService starService;
    private final AdvertisementService advertisementService;
    private final CommentService commentService;

    public CampaignController(CampaignService campaignService, UserService userService,
                              ClickService clickService, StarService starService,
                              AdvertisementService advertisementService, CommentService commentService) {
        this.campaignService = campaignService;
        this.userService = userService;
        this.clickService = clickService;
        this.starService = starService;
        this.advertisementService = advertisementService;
        this.commentService = commentService;
    }

    @GetMapping
    public String list(@RequestParam(value = "status", required = false) CampaignStatus status,
                       @AuthenticationPrincipal UserDetails principal,
                       Model model) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        List<Campaign> campaigns = campaignService.list(owner, status);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("selectedStatus", status);
        model.addAttribute("statuses", CampaignStatus.values());
        return "campaign/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("campaignRequest", new CampaignCreationRequest());
        model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
        return "campaign/form";
    }

    @GetMapping("/create")
    public String createFormAlt(Model model) {
        model.addAttribute("campaignRequest", new CampaignCreationRequest());
        model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
        return "campaign/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("campaignRequest") CampaignCreationRequest request,
                         BindingResult bindingResult,
                         @RequestParam(value = "image", required = false) org.springframework.web.multipart.MultipartFile image,
                         @AuthenticationPrincipal UserDetails principal,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            return "campaign/form";
        }

        try {
            User owner = userService.findByUsername(principal.getUsername()).orElseThrow();

            // Set the image file in the request
            request.setImageFile(image);

            campaignService.createCampaign(request, owner);

            return "redirect:/campaigns";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create campaign: " + e.getMessage());
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            return "campaign/form";
        }
    }

    @PostMapping("/create")
    public String createAlt(@Valid @ModelAttribute("campaignRequest") CampaignCreationRequest request,
                            BindingResult bindingResult,
                            @RequestParam(value = "image", required = false) org.springframework.web.multipart.MultipartFile image,
                            @AuthenticationPrincipal UserDetails principal,
                            Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            return "campaign/form";
        }

        try {
            User owner = userService.findByUsername(principal.getUsername()).orElseThrow();

            // Set the image file in the request
            request.setImageFile(image);

            campaignService.createCampaign(request, owner);

            return "redirect:/campaigns";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to create campaign: " + e.getMessage());
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            return "campaign/form";
        }
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id,
                           @AuthenticationPrincipal UserDetails principal,
                           Model model) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        Campaign existing = campaignService.getOwned(id, owner);

        // Convert Campaign to CampaignCreationRequest for editing
        CampaignCreationRequest request = new CampaignCreationRequest();
        request.setCampaignName(existing.getCampaignName());
        request.setCategory(existing.getCategory());
        request.setDescription(existing.getDescription());
        request.setStartDate(existing.getStartDate());
        request.setEndDate(existing.getEndDate());
        request.setBrand(existing.getBrand());
        request.setTargetAudience(existing.getTargetAudience());

        model.addAttribute("campaignRequest", request);
        model.addAttribute("campaignId", id); // Pass the ID for update
        model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
        return "campaign/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("campaignRequest") CampaignCreationRequest request,
                         BindingResult bindingResult,
                         @RequestParam(value = "image", required = false) org.springframework.web.multipart.MultipartFile image,
                         @AuthenticationPrincipal UserDetails principal,
                         Model model) {
        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            model.addAttribute("campaignId", id);
            return "campaign/form";
        }

        try {
            User owner = userService.findByUsername(principal.getUsername()).orElseThrow();

            // Get existing campaign and update it
            Campaign existing = campaignService.getOwned(id, owner);
            existing.setCampaignName(request.getCampaignName());
            existing.setCategory(request.getCategory());
            existing.setDescription(request.getDescription());
            existing.setStartDate(request.getStartDate());
            existing.setEndDate(request.getEndDate());
            existing.setBrand(request.getBrand());
            existing.setTargetAudience(request.getTargetAudience());

            Campaign savedCampaign = campaignService.save(existing);

            // Handle image upload if provided
            if (image != null && !image.isEmpty()) {
                campaignService.handleImageUpload(savedCampaign, image);
            }

            return "redirect:/campaigns";
        } catch (Exception e) {
            model.addAttribute("error", "Failed to update campaign: " + e.getMessage());
            model.addAttribute("categories", com.example.Web_Based.Advertising.Agency.model.CampaignCategory.values());
            model.addAttribute("campaignId", id);
            return "campaign/form";
        }
    }

    @PostMapping("/{id}/schedule")
    public String schedule(@PathVariable Long id,
                           @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                           @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end,
                           @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        campaignService.schedule(id, start, end, owner);
        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/pause")
    public String pause(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        campaignService.pause(id, owner);
        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/resume")
    public String resume(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        campaignService.resume(id, owner);
        return "redirect:/campaigns";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id,
                          @AuthenticationPrincipal UserDetails principal,
                          Model model) {
        User current = userService.findByUsername(principal.getUsername()).orElseThrow();
        Campaign existing = campaignService.getById(id);
        model.addAttribute("campaign", existing);
        model.addAttribute("isOwner", existing.getOwner().getId().equals(current.getId()));
        return "campaign/details";
    }

    @GetMapping("/{id}/advertisements")
    @Transactional(readOnly = true)
    public String showAdvertisements(@PathVariable Long id,
                                     @AuthenticationPrincipal UserDetails principal,
                                     Model model) {
        Campaign campaign = campaignService.getById(id);
        if (campaign == null) {
            return "error/404";
        }

        User currentUser = userService.findByUsername(principal.getUsername()).orElseThrow();

        // Get advertisements for this campaign
        List<Advertisement> advertisements = advertisementService.getAdvertisementsByCampaign(campaign);

        // Load comments for each advertisement
        for (Advertisement advertisement : advertisements) {
            List<Comment> comments = commentService.getCommentsByAdvertisement(advertisement);
            advertisement.setComments(comments);
        }


        model.addAttribute("campaign", campaign);
        model.addAttribute("advertisements", advertisements);
        model.addAttribute("currentUser", currentUser);
        return "campaign/advertisements";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id, @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        campaignService.deleteOwned(id, owner);
        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/click")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> trackClick(@PathVariable Long id,
                                                          @AuthenticationPrincipal UserDetails principal) {
        Map<String, Object> response = new HashMap<>();
        try {
            Campaign campaign = campaignService.getById(id);
            User user = null;
            boolean isRegisteredUser = false;

            if (principal != null) {
                user = userService.findByUsername(principal.getUsername()).orElse(null);
                isRegisteredUser = user != null;
            }

            clickService.trackClick(campaign, user, isRegisteredUser);
            response.put("success", true);
            response.put("message", "Click tracked successfully");
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Failed to track click");
        }
        return ResponseEntity.ok(response);
    }

    @PostMapping("/{id}/star")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> toggleStar(@PathVariable Long id,
                                                          @AuthenticationPrincipal UserDetails principal) {
        Map<String, Object> response = new HashMap<>();
        try {
            if (principal == null) {
                response.put("error", "Please login to star campaigns");
                return ResponseEntity.badRequest().body(response);
            }

            Campaign campaign = campaignService.getById(id);
            User user = userService.findByUsername(principal.getUsername()).orElseThrow();

            boolean starred = starService.toggleStar(campaign, user);
            long starCount = starService.getStarCount(campaign);

            response.put("success", true);
            response.put("starred", starred);
            response.put("count", starCount);
        } catch (Exception e) {
            response.put("success", false);
            response.put("error", "Failed to toggle star");
        }
        return ResponseEntity.ok(response);
    }
}


