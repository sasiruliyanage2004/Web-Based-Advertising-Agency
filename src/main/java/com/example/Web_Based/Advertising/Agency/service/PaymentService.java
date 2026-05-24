package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Payment;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.PaymentStatus;
import com.example.Web_Based.Advertising.Agency.repository.PaymentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class PaymentService {
    
    private final PaymentRepository paymentRepository;
    private static final BigDecimal WEEKLY_RATE = new BigDecimal("500.00");
    
    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
    }
    
    public Payment createPayment(Campaign campaign, int durationWeeks, String cardNumber, 
                               String cvv, String expirationDate, String cardholderName) {
        Payment payment = new Payment();
        payment.setCampaign(campaign);
        payment.setDurationWeeks(durationWeeks);
        payment.setAmount(calculateAmount(durationWeeks));
        payment.setCardNumber(maskCardNumber(cardNumber));
        payment.setCvv("***"); // Never store actual CVV
        payment.setExpirationDate(expirationDate);
        payment.setCardholderName(cardholderName);
        payment.setTransactionId(generateTransactionId());
        payment.setStatus(PaymentStatus.PENDING);
        payment.setCreatedAt(LocalDateTime.now());
        
        return paymentRepository.save(payment);
    }
    
    public BigDecimal calculateAmount(int durationWeeks) {
        return WEEKLY_RATE.multiply(new BigDecimal(durationWeeks));
    }
    
    public List<Payment> getPaymentHistoryByUser(Long userId) {
        return paymentRepository.findByCampaignOwnerIdOrderByCreatedAtDesc(userId);
    }
    
    public Optional<Payment> getPaymentById(Long id) {
        return paymentRepository.findById(id);
    }
    
    public Payment updatePaymentStatus(Long paymentId, PaymentStatus status) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new RuntimeException("Payment not found"));
        payment.setStatus(status);
        return paymentRepository.save(payment);
    }
    
    public void deletePayment(Long id) {
        paymentRepository.deleteById(id);
    }
    
    private String maskCardNumber(String cardNumber) {
        if (cardNumber == null || cardNumber.length() < 4) {
            return "****";
        }
        return "****-****-****-" + cardNumber.substring(cardNumber.length() - 4);
    }
    
    private String generateTransactionId() {
        return "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}