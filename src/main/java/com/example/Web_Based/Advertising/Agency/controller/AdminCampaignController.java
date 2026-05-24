package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.service.CampaignService;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin/campaigns")
public class AdminCampaignController {

    private final CampaignService campaignService;

    public AdminCampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @GetMapping
    public String list(@RequestParam(value = "status", required = false) CampaignStatus status, Model model) {
        List<Campaign> campaigns = campaignService.listAll(status);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("statuses", CampaignStatus.values());
        model.addAttribute("selectedStatus", status);
        return "admin/campaigns";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        Campaign existing = campaignService.getById(id);
        model.addAttribute("campaign", existing);
        return "campaign/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id,
                         @Valid @ModelAttribute("campaign") Campaign campaign,
                         BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "campaign/form";
        }
        campaignService.adminUpdate(id, campaign);
        return "redirect:/admin/campaigns";
    }

    @PostMapping("/{id}/schedule")
    public String schedule(@PathVariable Long id,
                           @RequestParam("start") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate start,
                           @RequestParam("end") @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate end) {
        campaignService.adminSchedule(id, start, end);
        return "redirect:/admin/campaigns";
    }

    @PostMapping("/{id}/status")
    public String setStatus(@PathVariable Long id, @RequestParam CampaignStatus status) {
        campaignService.adminSetStatus(id, status);
        return "redirect:/admin/campaigns";
    }
}


