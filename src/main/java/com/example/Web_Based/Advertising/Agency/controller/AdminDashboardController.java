package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Announcement;
import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.model.DraftPaymentStatus;
import com.example.Web_Based.Advertising.Agency.model.Role;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.AnnouncementService;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.CampaignService;
import com.example.Web_Based.Advertising.Agency.service.DraftPaymentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/admin")
public class AdminDashboardController {

    private final UserService userService;
    private final CampaignService campaignService;
    private final DraftPaymentService draftPaymentService;
    private final AdvertisementService advertisementService;

    @Autowired
    private AnnouncementService announcementService;

    public AdminDashboardController(UserService userService, CampaignService campaignService, DraftPaymentService draftPaymentService, AdvertisementService advertisementService) {
        this.userService = userService;
        this.campaignService = campaignService;
        this.draftPaymentService = draftPaymentService;
        this.advertisementService = advertisementService;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(value = "role", required = false) Role role,
                            @RequestParam(value = "status", required = false) CampaignStatus status,
                            @RequestParam(value = "paymentStatus", required = false) DraftPaymentStatus paymentStatus,
                            @RequestParam(value = "advertisementStatus", required = false) AdvertisementStatus advertisementStatus,
                            Model model) {
        List<User> users = userService.listUsers(role);
        List<Campaign> campaigns = campaignService.listAll(status);
        List<DraftPayment> draftPayments = draftPaymentService.getDraftPaymentsByStatus(paymentStatus);
        List<Advertisement> advertisements;
        if (advertisementStatus != null) {
            advertisements = advertisementService.getAdvertisementsByStatus(advertisementStatus);
        } else {
            advertisements = advertisementService.getAdvertisementsByStatus(null);
        }
        List<Announcement> announcements = announcementService.getAllAnnouncements();

        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", role);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("statuses", CampaignStatus.values());
        model.addAttribute("selectedStatus", status);
        model.addAttribute("draftPayments", draftPayments);
        model.addAttribute("paymentStatuses", DraftPaymentStatus.values());
        model.addAttribute("selectedPaymentStatus", paymentStatus);
        model.addAttribute("advertisements", advertisements);
        model.addAttribute("advertisementStatuses", AdvertisementStatus.values());
        model.addAttribute("selectedAdvertisementStatus", advertisementStatus);
        model.addAttribute("announcements", announcements);
        return "admin/dashboard";
    }

    @PostMapping("/users/role")
    public String changeRole(@RequestParam Long id, @RequestParam Role role) {
        userService.updateRole(id, role);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/users/enabled")
    public String toggleEnabled(@RequestParam Long id, @RequestParam boolean enabled) {
        userService.toggleEnabled(id, enabled);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/campaigns/status")
    public String setStatus(@RequestParam Long id, @RequestParam CampaignStatus status) {
        campaignService.adminSetStatus(id, status);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/draft-payments/approve")
    public String approveDraftPayment(@RequestParam Long id) {
        draftPaymentService.approveDraftPayment(id);
        return "redirect:/admin/dashboard";
    }

    @PostMapping("/draft-payments/reject")
    public String rejectDraftPayment(@RequestParam Long id) {
        draftPaymentService.rejectDraftPayment(id);
        return "redirect:/admin/dashboard";
    }
}
