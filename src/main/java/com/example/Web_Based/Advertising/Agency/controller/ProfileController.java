package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.DraftPaymentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.util.List;

@Controller
public class ProfileController {

    private final UserService userService;
    
    @Autowired
    private AdvertisementService advertisementService;
    
    @Autowired
    private DraftPaymentService draftPaymentService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String viewProfile(@AuthenticationPrincipal UserDetails principal, Model model) {
        User user = userService.findByUsername(principal.getUsername()).orElseThrow();
        
        // Get user's advertisements with pending status
        List<Advertisement> pendingAdvertisements = advertisementService.getAdvertisementsByUser(user)
            .stream()
            .filter(ad -> ad.getStatus() == AdvertisementStatus.PENDING)
            .toList();
        
        // Get user's draft payments
        List<DraftPayment> draftPayments = draftPaymentService.getDraftPaymentsByUser(user);
        
        model.addAttribute("user", user);
        model.addAttribute("pendingAdvertisements", pendingAdvertisements);
        model.addAttribute("draftPayments", draftPayments);
        
        return "profile/view";
    }

    @PostMapping("/profile")
    public String updateProfile(@Valid @ModelAttribute("user") User form,
                                BindingResult bindingResult,
                                @AuthenticationPrincipal UserDetails principal,
                                Model model) {
        if (bindingResult.hasErrors()) {
            return "profile/view";
        }
        User existing = userService.findByUsername(principal.getUsername()).orElseThrow();
        form.setId(existing.getId());
        form.setPassword(existing.getPassword());
        form.setRole(existing.getRole());
        form.setEnabled(existing.isEnabled());
        userService.updateProfile(form);
        return "redirect:/profile?updated";
    }

    @PostMapping("/profile/delete")
    public String deleteAccount(@AuthenticationPrincipal UserDetails principal) {
        User existing = userService.findByUsername(principal.getUsername()).orElseThrow();
        userService.deleteAccount(existing.getId());
        return "redirect:/login?deleted";
    }
}


