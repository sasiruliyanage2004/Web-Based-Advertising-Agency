package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Payment;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.PaymentService;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/payments")
public class PaymentManagementController {
    
    private final PaymentService paymentService;
    private final UserService userService;
    
    public PaymentManagementController(PaymentService paymentService, UserService userService) {
        this.paymentService = paymentService;
        this.userService = userService;
    }
    
    @GetMapping
    public String paymentHistory(Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        List<Payment> payments = paymentService.getPaymentHistoryByUser(user.getId());
        model.addAttribute("payments", payments);
        
        return "payment/history";
    }
    
    @GetMapping("/{id}")
    public String viewPayment(@PathVariable Long id, Authentication authentication, Model model) {
        String username = authentication.getName();
        User user = userService.findByUsername(username)
            .orElseThrow(() -> new RuntimeException("User not found"));
        
        Payment payment = paymentService.getPaymentById(id)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        
        // Check if user owns this payment
        if (!payment.getCampaign().getOwner().getId().equals(user.getId())) {
            return "redirect:/payments";
        }
        
        model.addAttribute("payment", payment);
        return "payment/details";
    }
    
    @PostMapping("/{id}/refund")
    public String requestRefund(@PathVariable Long id,
                              Authentication authentication,
                              RedirectAttributes redirectAttributes) {
        try {
            String username = authentication.getName();
            User user = userService.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
            
            Payment payment = paymentService.getPaymentById(id)
                .orElseThrow(() -> new RuntimeException("Payment not found"));
            
            // Check ownership
            if (!payment.getCampaign().getOwner().getId().equals(user.getId())) {
                return "redirect:/payments";
            }
            
            // Update payment status to refund requested
            paymentService.updatePaymentStatus(id, com.example.Web_Based.Advertising.Agency.model.PaymentStatus.REFUND_REQUESTED);
            
            redirectAttributes.addFlashAttribute("successMessage", "Refund request submitted successfully!");
            
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("errorMessage", "Error requesting refund: " + e.getMessage());
        }
        
        return "redirect:/payments";
    }
}
