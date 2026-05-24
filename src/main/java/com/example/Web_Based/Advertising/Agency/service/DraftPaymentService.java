package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.model.DraftPaymentStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.DraftPaymentRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class DraftPaymentService {

    @Autowired
    private DraftPaymentRepository draftPaymentRepository;

    @Autowired
    private NotificationService notificationService;

    private static final String UPLOAD_DIR = "uploads/payment-slips/";

    public DraftPayment createDraftPayment(User user, Advertisement advertisement, BigDecimal amount, String payerName, MultipartFile moneySlipFile, String notes) throws IOException {
        DraftPayment draftPayment = new DraftPayment();
        draftPayment.setUser(user);
        draftPayment.setAdvertisement(advertisement);
        draftPayment.setAmount(amount);
        draftPayment.setPayerName(payerName);
        draftPayment.setNotes(notes);
        draftPayment.setStatus(DraftPaymentStatus.DRAFT);
        draftPayment.setCreatedAt(LocalDateTime.now());
        draftPayment.setUpdatedAt(LocalDateTime.now());

        if (moneySlipFile != null && !moneySlipFile.isEmpty()) {
            String moneySlipPath = saveMoneySlip(moneySlipFile);
            draftPayment.setMoneySlipPath(moneySlipPath);
        }

        return draftPaymentRepository.save(draftPayment);
    }

    public DraftPayment updateDraftPayment(Long id, BigDecimal amount, String payerName, MultipartFile moneySlipFile, String notes, User user) throws IOException {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();

            // Check if user owns the draft payment
            if (!draftPayment.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You can only edit your own draft payments");
            }

            draftPayment.setAmount(amount);
            draftPayment.setPayerName(payerName);
            draftPayment.setNotes(notes);

            if (moneySlipFile != null && !moneySlipFile.isEmpty()) {
                String moneySlipPath = saveMoneySlip(moneySlipFile);
                draftPayment.setMoneySlipPath(moneySlipPath);
            }

            draftPayment.setUpdatedAt(LocalDateTime.now());

            return draftPaymentRepository.save(draftPayment);
        }
        throw new RuntimeException("Draft payment not found");
    }

    public DraftPayment submitDraftPayment(Long id, User user) {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();

            // Check if user owns the draft payment
            if (!draftPayment.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You can only submit your own draft payments");
            }

            draftPayment.setStatus(DraftPaymentStatus.SUBMITTED);
            draftPayment.setUpdatedAt(LocalDateTime.now());

            return draftPaymentRepository.save(draftPayment);
        }
        throw new RuntimeException("Draft payment not found");
    }

    public void deleteDraftPayment(Long id, User user) {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();

            // Check if user owns the draft payment
            if (!draftPayment.getUser().getId().equals(user.getId())) {
                throw new RuntimeException("You can only delete your own draft payments");
            }

            draftPaymentRepository.delete(draftPayment);
        } else {
            throw new RuntimeException("Draft payment not found");
        }
    }

    public void deleteDraftPaymentDirectly(Long id) {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();
            draftPaymentRepository.delete(draftPayment);
        } else {
            throw new RuntimeException("Draft payment not found");
        }
    }

    public List<DraftPayment> getDraftPaymentsByUser(User user) {
        return draftPaymentRepository.findByUserOrderByCreatedAtDesc(user);
    }

    public List<DraftPayment> getDraftPaymentsByAdvertisement(Advertisement advertisement) {
        return draftPaymentRepository.findByAdvertisementOrderByCreatedAtDesc(advertisement);
    }

    public List<DraftPayment> getDraftPaymentsByStatus(DraftPaymentStatus status) {
        if (status == null) {
            return draftPaymentRepository.findAll();
        }
        return draftPaymentRepository.findByStatus(status);
    }

    public DraftPayment getDraftPaymentById(Long id) {
        return draftPaymentRepository.findById(id).orElse(null);
    }

    public DraftPayment approveDraftPayment(Long id) {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();
            draftPayment.setStatus(DraftPaymentStatus.APPROVED);
            draftPayment.setUpdatedAt(LocalDateTime.now());

            // Update advertisement status to PAID when payment is approved
            Advertisement advertisement = draftPayment.getAdvertisement();
            if (advertisement != null) {
                advertisement.setStatus(com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus.PAID);
            }

            DraftPayment savedPayment = draftPaymentRepository.save(draftPayment);

            // Create notification for payment approval
            String adTitle = advertisement != null ? advertisement.getTitle() : "Unknown Advertisement";
            notificationService.createNotification(draftPayment.getUser(),
                    "Payment Approved",
                    "Your payment of Rs. " + draftPayment.getAmount() + " for advertisement '" +
                            adTitle + "' has been approved. Your advertisement is now live!");

            return savedPayment;
        }
        throw new RuntimeException("Draft payment not found");
    }

    public DraftPayment rejectDraftPayment(Long id) {
        Optional<DraftPayment> optionalDraftPayment = draftPaymentRepository.findById(id);
        if (optionalDraftPayment.isPresent()) {
            DraftPayment draftPayment = optionalDraftPayment.get();
            draftPayment.setStatus(DraftPaymentStatus.REJECTED);
            draftPayment.setUpdatedAt(LocalDateTime.now());
            DraftPayment savedPayment = draftPaymentRepository.save(draftPayment);

            // Create notification for payment rejection
            Advertisement advertisement = draftPayment.getAdvertisement();
            String adTitle = advertisement != null ? advertisement.getTitle() : "Unknown Advertisement";
            notificationService.createNotification(draftPayment.getUser(),
                    "Payment Rejected",
                    "Your payment of Rs. " + draftPayment.getAmount() + " for advertisement '" +
                            adTitle + "' has been rejected. Please review and resubmit.");

            return savedPayment;
        }
        throw new RuntimeException("Draft payment not found");
    }

    private String saveMoneySlip(MultipartFile moneySlipFile) throws IOException {
        // Create upload directory if it doesn't exist
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate a shorter filename to avoid database truncation
        String uuid = UUID.randomUUID().toString().substring(0, 8); // Use only first 8 chars of UUID
        String originalFilename = moneySlipFile.getOriginalFilename();
        String extension = ".jpg"; // Default extension
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = "pay_" + uuid + extension;

        // Save file
        Path filePath = uploadPath.resolve(filename);
        Files.copy(moneySlipFile.getInputStream(), filePath);

        return UPLOAD_DIR + filename;
    }
}
