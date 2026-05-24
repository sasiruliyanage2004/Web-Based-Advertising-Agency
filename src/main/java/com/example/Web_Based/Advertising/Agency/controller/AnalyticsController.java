package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.CampaignRepository;
import com.example.Web_Based.Advertising.Agency.service.AnalyticsService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

import java.time.LocalDate;
import java.util.Map;
import java.util.HashMap;

@Controller
@RequestMapping("/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final CampaignRepository campaignRepository;
    private final UserService userService;

    public AnalyticsController(AnalyticsService analyticsService,
                               CampaignRepository campaignRepository,
                               UserService userService) {
        this.analyticsService = analyticsService;
        this.campaignRepository = campaignRepository;
        this.userService = userService;
    }

    /**
     * Display the main analytics dashboard
     */
    @GetMapping
    public String dashboard(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        // Get user's campaigns for selection
        model.addAttribute("campaigns", campaignRepository.findByOwner(user));

        // Get overall analytics summary
        Map<String, Object> summary = analyticsService.getUserAnalyticsSummary(user);
        model.addAttribute("summary", summary);

        return "analytics/dashboard";
    }

    /**
     * Get analytics for a specific campaign
     */
    @GetMapping("/campaign/{campaignId}")
    public String campaignAnalytics(@PathVariable Long campaignId,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                    @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                    Authentication authentication,
                                    Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new RuntimeException("Campaign not found"));

        // Verify ownership
        if (!campaign.getOwner().getId().equals(user.getId())) {
            return "redirect:/analytics?error=access_denied";
        }

        // Set default date range if not provided
        if (startDate == null) {
            startDate = LocalDate.now().minusDays(30);
        }
        if (endDate == null) {
            endDate = LocalDate.now();
        }

        Map<String, Object> analytics = analyticsService.getCampaignAnalytics(campaign, startDate, endDate);
        model.addAttribute("analytics", analytics);
        model.addAttribute("campaign", campaign);
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);

        return "analytics/campaign-detail";
    }

    /**
     * API endpoint to get campaign analytics data (for AJAX calls)
     */
    @GetMapping("/api/campaign/{campaignId}")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getCampaignAnalyticsData(@PathVariable Long campaignId,
                                                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
                                                                        @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
                                                                        Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Campaign campaign = campaignRepository.findById(campaignId)
                    .orElseThrow(() -> new RuntimeException("Campaign not found"));

            // Verify ownership
            if (!campaign.getOwner().getId().equals(user.getId())) {
                Map<String, Object> errorResponse = new HashMap<>();
                errorResponse.put("error", "Access denied");
                return ResponseEntity.status(403).body(errorResponse);
            }

            // Set default date range if not provided
            if (startDate == null) {
                startDate = LocalDate.now().minusDays(30);
            }
            if (endDate == null) {
                endDate = LocalDate.now();
            }

            Map<String, Object> analytics = analyticsService.getCampaignAnalytics(campaign, startDate, endDate);
            return ResponseEntity.ok(analytics);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to load campaign analytics: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * API endpoint to get user analytics summary (for AJAX calls)
     */
    @GetMapping("/api/summary")
    @ResponseBody
    public ResponseEntity<Map<String, Object>> getUserAnalyticsSummary(Authentication authentication) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                    .orElseThrow(() -> new RuntimeException("User not found"));

            Map<String, Object> summary = analyticsService.getUserAnalyticsSummary(user);
            return ResponseEntity.ok(summary);
        } catch (Exception e) {
            Map<String, Object> errorResponse = new HashMap<>();
            errorResponse.put("error", "Failed to load analytics summary: " + e.getMessage());
            return ResponseEntity.status(500).body(errorResponse);
        }
    }

    /**
     * API endpoint to get campaign performance comparison
     */
    @GetMapping("/api/comparison")
    @ResponseBody
    public Map<String, Object> getCampaignComparison(Authentication authentication) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        return analyticsService.getCampaignPerformanceComparison(user);
    }
}

