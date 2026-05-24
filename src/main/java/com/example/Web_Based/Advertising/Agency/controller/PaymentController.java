package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.Payment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.CampaignRepository;
import com.example.Web_Based.Advertising.Agency.service.PaymentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import jakarta.validation.constraints.DecimalMin;
import java.math.BigDecimal;
import java.util.List;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Controller
@RequestMapping("/payments")
@Validated
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;
    private final CampaignRepository campaignRepository;

    public PaymentController(PaymentService paymentService, UserService userService, CampaignRepository campaignRepository) {
        this.paymentService = paymentService;
        this.userService = userService;
        this.campaignRepository = campaignRepository;
    }

    @GetMapping("/new")
    public String newPaymentForm(@AuthenticationPrincipal UserDetails principal,
                                 @RequestParam(value = "campaignId", required = false) Long preselectId,
                                 Model model) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        List<Campaign> campaigns = campaignRepository.findByOwner(owner);
        model.addAttribute("campaigns", campaigns);
        model.addAttribute("selectedCampaignId", preselectId);
        return "payment/new";
    }

    @PostMapping
    public String pay(@RequestParam("campaignId") Long campaignId,
                      @RequestParam("amount") @DecimalMin("0.01") BigDecimal amount,
                      @AuthenticationPrincipal UserDetails principal) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();

        Campaign campaign = campaignRepository.findById(campaignId).orElseThrow();
        paymentService.createPayment(campaign, 1, "****-****-****-1234", "123", "12/2025", owner.getUsername());
        return "redirect:/payments/history";
    }

    @GetMapping("/history")
    public String history(@AuthenticationPrincipal UserDetails principal, Model model) {
        User owner = userService.findByUsername(principal.getUsername()).orElseThrow();
        List<Payment> payments = paymentService.getPaymentHistoryByUser(owner.getId());
        model.addAttribute("payments", payments);
        return "payment/history";
    }
}


