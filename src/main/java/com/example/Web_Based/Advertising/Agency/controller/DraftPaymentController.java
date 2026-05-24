package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.AdvertisementService;
import com.example.Web_Based.Advertising.Agency.service.DraftPaymentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.List;

@Controller
@RequestMapping("/draft-payments")
public class DraftPaymentController {
    
    @Autowired
    private DraftPaymentService draftPaymentService;
    
    @Autowired
    private AdvertisementService advertisementService;
    
    @Autowired
    private UserService userService;
    
    @GetMapping("/create/{advertisementId}")
    public String showCreateDraftPaymentForm(@PathVariable Long advertisementId, Model model) {
        Advertisement advertisement = advertisementService.getAdvertisementById(advertisementId);
        if (advertisement == null) {
            return "error/404";
        }
        
        model.addAttribute("advertisement", advertisement);
        model.addAttribute("draftPayment", new DraftPayment());
        
        return "draft-payment/form";
    }
    
    @PostMapping("/create/{advertisementId}")
    public String createDraftPayment(@PathVariable Long advertisementId,
                                  @RequestParam BigDecimal amount,
                                  @RequestParam String payerName,
                                  @RequestParam(required = false) MultipartFile moneySlipFile,
                                  @RequestParam(required = false) String notes,
                                  Authentication authentication) {
        try {
            Advertisement advertisement = advertisementService.getAdvertisementById(advertisementId);
            if (advertisement == null) {
                return "error/404";
            }
            
            User user = userService.getCurrentUser(authentication);
            draftPaymentService.createDraftPayment(user, advertisement, amount, payerName, moneySlipFile, notes);
            
            return "redirect:/draft-payments/my-payments";
        } catch (IOException e) {
            return "error/500";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @GetMapping("/edit/{id}")
    public String showEditDraftPaymentForm(@PathVariable Long id, Model model, Authentication authentication) {
        DraftPayment draftPayment = draftPaymentService.getDraftPaymentById(id);
        if (draftPayment == null) {
            return "error/404";
        }
        
        User currentUser = userService.getCurrentUser(authentication);
        if (!draftPayment.getUser().getId().equals(currentUser.getId())) {
            return "error/403";
        }
        
        model.addAttribute("draftPayment", draftPayment);
        return "draft-payment/edit";
    }
    
    @PostMapping("/edit/{id}")
    public String updateDraftPayment(@PathVariable Long id,
                                   @RequestParam BigDecimal amount,
                                   @RequestParam String payerName,
                                   @RequestParam(required = false) MultipartFile moneySlipFile,
                                   @RequestParam(required = false) String notes,
                                   Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            draftPaymentService.updateDraftPayment(id, amount, payerName, moneySlipFile, notes, currentUser);
            
            return "redirect:/draft-payments/my-payments";
        } catch (IOException e) {
            return "error/500";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @PostMapping("/submit/{id}")
    public String submitDraftPayment(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            draftPaymentService.submitDraftPayment(id, currentUser);
            
            return "redirect:/draft-payments/my-payments";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @PostMapping("/delete/{id}")
    public String deleteDraftPayment(@PathVariable Long id, Authentication authentication) {
        try {
            User currentUser = userService.getCurrentUser(authentication);
            draftPaymentService.deleteDraftPayment(id, currentUser);
            
            return "redirect:/draft-payments/my-payments";
        } catch (RuntimeException e) {
            return "error/403";
        }
    }
    
    @GetMapping("/my-payments")
    public String getMyDraftPayments(Model model, Authentication authentication) {
        User user = userService.getCurrentUser(authentication);
        List<DraftPayment> draftPayments = draftPaymentService.getDraftPaymentsByUser(user);
        model.addAttribute("draftPayments", draftPayments);
        
        return "draft-payment/my-payments";
    }
    
    @GetMapping("/pending")
    public String getPendingDraftPayments(Model model) {
        List<DraftPayment> draftPayments = draftPaymentService.getDraftPaymentsByStatus(com.example.Web_Based.Advertising.Agency.model.DraftPaymentStatus.SUBMITTED);
        model.addAttribute("draftPayments", draftPayments);
        
        return "draft-payment/pending";
    }
    
    @PostMapping("/approve/{id}")
    public String approveDraftPayment(@PathVariable Long id) {
        draftPaymentService.approveDraftPayment(id);
        return "redirect:/draft-payments/pending";
    }
    
    @PostMapping("/reject/{id}")
    public String rejectDraftPayment(@PathVariable Long id) {
        draftPaymentService.rejectDraftPayment(id);
        return "redirect:/draft-payments/pending";
    }
}
