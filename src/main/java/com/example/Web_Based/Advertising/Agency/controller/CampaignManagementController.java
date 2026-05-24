package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.*;
import com.example.Web_Based.Advertising.Agency.service.*;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;

@Controller
@RequestMapping("/my-campaigns")
public class CampaignManagementController {

    private final CampaignService campaignService;
    private final UserService userService;
    private final PaymentService paymentService;
    private final NotificationService notificationService;
    private final StarService starService;
    private final ClickService clickService;

    public CampaignManagementController(CampaignService campaignService,
                                        UserService userService,
                                        PaymentService paymentService,
                                        NotificationService notificationService,
                                        StarService starService,
                                        ClickService clickService) {
        this.campaignService = campaignService;
        this.userService = userService;
        this.paymentService = paymentService;
        this.notificationService = notificationService;
        this.starService = starService;
        this.clickService = clickService;
    }

    @GetMapping
    public String listCampaigns(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        List<Campaign> campaigns = campaignService.findByOwner(user);
        model.addAttribute("campaigns", campaigns);
        return "campaign/list";
    }

    @GetMapping("/create")
    public String createCampaignForm(Model model) {
        model.addAttribute("campaign", new Campaign());
        model.addAttribute("categories", CampaignCategory.values());
        return "campaign/form";
    }

    @PostMapping("/create")
    public String createCampaign(@ModelAttribute("campaign") Campaign campaign,
                                 @RequestParam("image") MultipartFile image,
                                 @RequestParam("durationWeeks") int durationWeeks,
                                 @RequestParam("cardNumber") String cardNumber,
                                 @RequestParam("cvv") String cvv,
                                 @RequestParam("expirationDate") String expirationDate,
                                 @RequestParam("cardholderName") String cardholderName,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            // Brand is now a text field, no calculation needed

            // Handle image upload
            if (!image.isEmpty()) {
                String imagePath = saveImage(image);
                campaign.setImagePath(imagePath);
            }

            campaign.setOwner(user);
            campaign.setStatus(CampaignStatus.DRAFT);

            // Manual validation for required fields
            if (campaign.getCampaignName() == null || campaign.getCampaignName().trim().isEmpty()) {
                bindingResult.rejectValue("campaignName", "NotBlank", "Campaign name is required");
            }
            if (campaign.getDescription() == null || campaign.getDescription().trim().isEmpty()) {
                bindingResult.rejectValue("description", "NotBlank", "Description is required");
            }
            if (campaign.getTargetAudience() == null || campaign.getTargetAudience().trim().isEmpty()) {
                bindingResult.rejectValue("targetAudience", "NotBlank", "Target audience is required");
            }
            if (campaign.getStartDate() == null) {
                bindingResult.rejectValue("startDate", "NotNull", "Start date is required");
            }
            if (campaign.getEndDate() == null) {
                bindingResult.rejectValue("endDate", "NotNull", "End date is required");
            }
            if (campaign.getCategory() == null) {
                bindingResult.rejectValue("category", "NotNull", "Category is required");
            }

            if (bindingResult.hasErrors()) {
                model.addAttribute("categories", CampaignCategory.values());
                return "campaign/form";
            }

            Campaign savedCampaign = campaignService.save(campaign);

            // Create payment
            paymentService.createPayment(savedCampaign, durationWeeks,
                    cardNumber, cvv, expirationDate, cardholderName);

            // Create notification
            notificationService.createWaitingForApprovalNotification(user, campaign.getCampaignName());

            redirectAttributes.addFlashAttribute("successMessage", "Campaign created successfully! Payment processed.");
            return "redirect:/campaigns";

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error creating campaign: " + e.getMessage());
            return "redirect:/campaigns/create";
        }
    }

    @GetMapping("/{id}/edit")
    public String editCampaignForm(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Campaign campaign = campaignService.findById(id)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        // Check if user owns the campaign
        if (!campaign.getOwner().getId().equals(user.getId())) {
            return "redirect:/campaigns";
        }

        model.addAttribute("campaign", campaign);
        model.addAttribute("categories", CampaignCategory.values());
        return "campaign/form";
    }

    @PostMapping("/{id}/update")
    public String updateCampaign(@PathVariable Long id,
                                 @ModelAttribute("campaign") Campaign campaign,
                                 @RequestParam(value = "image", required = false) MultipartFile image,
                                 BindingResult bindingResult,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        // Manual validation for required fields
        if (campaign.getCampaignName() == null || campaign.getCampaignName().trim().isEmpty()) {
            bindingResult.rejectValue("campaignName", "NotBlank", "Campaign name is required");
        }
        if (campaign.getDescription() == null || campaign.getDescription().trim().isEmpty()) {
            bindingResult.rejectValue("description", "NotBlank", "Description is required");
        }
        if (campaign.getTargetAudience() == null || campaign.getTargetAudience().trim().isEmpty()) {
            bindingResult.rejectValue("targetAudience", "NotBlank", "Target audience is required");
        }
        if (campaign.getStartDate() == null) {
            bindingResult.rejectValue("startDate", "NotNull", "Start date is required");
        }
        if (campaign.getEndDate() == null) {
            bindingResult.rejectValue("endDate", "NotNull", "End date is required");
        }
        if (campaign.getCategory() == null) {
            bindingResult.rejectValue("category", "NotNull", "Category is required");
        }

        if (bindingResult.hasErrors()) {
            model.addAttribute("categories", CampaignCategory.values());
            return "campaign/form";
        }

        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Campaign existingCampaign = campaignService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Campaign not found"));

            // Check ownership
            if (!existingCampaign.getOwner().getId().equals(user.getId())) {
                return "redirect:/campaigns";
            }

            // Update fields
            existingCampaign.setCampaignName(campaign.getCampaignName());
            existingCampaign.setCategory(campaign.getCategory());
            existingCampaign.setDescription(campaign.getDescription());
            existingCampaign.setStartDate(campaign.getStartDate());
            existingCampaign.setEndDate(campaign.getEndDate());
            existingCampaign.setBrand(campaign.getBrand());
            existingCampaign.setTargetAudience(campaign.getTargetAudience());

            // Handle image upload
            if (image != null && !image.isEmpty()) {
                String imagePath = saveImage(image);
                existingCampaign.setImagePath(imagePath);
            }

            campaignService.save(existingCampaign);
            redirectAttributes.addFlashAttribute("successMessage", "Campaign updated successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error updating campaign: " + e.getMessage());
        }

        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/delete")
    public String deleteCampaign(@PathVariable Long id,
                                 Authentication authentication,
                                 RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Campaign campaign = campaignService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Campaign not found"));

            // Check ownership
            if (!campaign.getOwner().getId().equals(user.getId())) {
                return "redirect:/campaigns";
            }

            campaignService.deleteById(id);
            redirectAttributes.addFlashAttribute("successMessage", "Campaign deleted successfully!");

        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error deleting campaign: " + e.getMessage());
        }

        return "redirect:/campaigns";
    }

    @PostMapping("/{id}/star")
    @ResponseBody
    public String toggleStar(@PathVariable Long id, Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Campaign campaign = campaignService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Campaign not found"));

            boolean isStarred = starService.toggleStar(campaign, user);
            long starCount = starService.getStarCount(campaign);

            return "{\"starred\":" + isStarred + ",\"count\":" + starCount + "}";

        } catch (Exception e) {
            return "{\"error\":\"" + e.getMessage() + "\"}";
        }
    }

    @GetMapping("/{id}/click")
    public String recordClick(@PathVariable Long id, Authentication authentication) {
        try {
            Campaign campaign = campaignService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Campaign not found"));

            Click click = new Click();
            click.setCampaign(campaign);

            if (authentication != null && authentication.isAuthenticated()) {
                String username = authentication.getName();
                User user = userService.findByUsername(username).orElse(null);
                if (user != null) {
                    click.setUser(user);
                    click.setRegisteredUser(true);
                }
            } else {
                click.setRegisteredUser(false);
            }

            clickService.save(click);

        } catch (Exception e) {
            // Log error but don't break the user experience
        }

        return "redirect:/campaigns/" + id;
    }

    private String saveImage(MultipartFile image) throws IOException {
        String uploadDir = "uploads/campaign-images/";
        Path uploadPath = Paths.get(uploadDir);

        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        String originalFilename = image.getOriginalFilename();
        if (originalFilename == null) {
            throw new IOException("Original filename is null");
        }
        String fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        String filename = "campaign-" + UUID.randomUUID() + fileExtension;

        Path filePath = uploadPath.resolve(filename);
        Files.copy(image.getInputStream(), filePath);

        return uploadDir + filename;
    }
}
