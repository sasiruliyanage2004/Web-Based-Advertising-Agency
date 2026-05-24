package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus;
import com.example.Web_Based.Advertising.Agency.model.Announcement;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.repository.CampaignRepository;
import com.example.Web_Based.Advertising.Agency.service.AnnouncementService;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.StarService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Controller
public class HomeController {

    private final CampaignRepository campaignRepository;
    private final AdvertisementService advertisementService;
    private final StarService starService;

    @Autowired
    private AnnouncementService announcementService;

    public HomeController(CampaignRepository campaignRepository, AdvertisementService advertisementService, StarService starService) {
        this.campaignRepository = campaignRepository;
        this.advertisementService = advertisementService;
        this.starService = starService;
    }

    @GetMapping("/")
    public String home(Model model, @AuthenticationPrincipal UserDetails principal) {
        // Show active campaigns for browsing
        List<Campaign> campaigns = campaignRepository.findByStatus(CampaignStatus.ACTIVE);
        model.addAttribute("campaigns", campaigns);

        // Add star counts for each campaign
        Map<Long, Long> starCounts = new HashMap<>();
        for (Campaign campaign : campaigns) {
            starCounts.put(campaign.getId(), starService.getStarCount(campaign));
        }
        model.addAttribute("starCounts", starCounts);

        // Show approved advertisements on homepage
        model.addAttribute("approvedAds", advertisementService.getAdvertisementsByStatus(AdvertisementStatus.APPROVED));

        // Add active announcements to home page
        List<Announcement> announcements = announcementService.getActiveAnnouncements();
        model.addAttribute("announcements", announcements);

        return "home/index";
    }
}


