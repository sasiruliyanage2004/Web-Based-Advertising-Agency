package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.model.DraftPayment;
import com.example.Web_Based.Advertising.Agency.repository.AdvertisementRepository;
import jakarta.persistence.EntityManager;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
public class AdvertisementService {

    @Autowired
    private AdvertisementRepository advertisementRepository;

    @Autowired
    private EntityManager entityManager;

    @Autowired
    private NotificationService notificationService;

    @Autowired
    private DraftPaymentService draftPaymentService;

    private static final String UPLOAD_DIR = "uploads/advertisement-images/";

    public Advertisement createAdvertisement(String title, String content, Campaign campaign, User user, MultipartFile imageFile) throws IOException {
        Advertisement advertisement = new Advertisement();
        advertisement.setTitle(title);
        advertisement.setContent(content);
        advertisement.setCampaign(campaign);
        advertisement.setUser(user);
        advertisement.setStatus(AdvertisementStatus.PENDING);
        advertisement.setCreatedAt(LocalDateTime.now());

        if (imageFile != null && !imageFile.isEmpty()) {
            String imagePath = saveImage(imageFile);
            advertisement.setImagePath(imagePath);
        }

        return advertisementRepository.save(advertisement);
    }

    public Advertisement updateAdvertisement(Long id, String title, String content, MultipartFile imageFile) throws IOException {
        Optional<Advertisement> optionalAdvertisement = advertisementRepository.findById(id);
        if (optionalAdvertisement.isPresent()) {
            Advertisement advertisement = optionalAdvertisement.get();
            advertisement.setTitle(title);
            advertisement.setContent(content);

            if (imageFile != null && !imageFile.isEmpty()) {
                String imagePath = saveImage(imageFile);
                advertisement.setImagePath(imagePath);
            }

            return advertisementRepository.save(advertisement);
        }
        throw new RuntimeException("Advertisement not found");
    }

    @Transactional
    public void deleteAdvertisement(Long id) {
        Optional<Advertisement> optionalAdvertisement = advertisementRepository.findById(id);
        if (optionalAdvertisement.isPresent()) {
            Advertisement advertisement = optionalAdvertisement.get();

            // First, delete all related draft payments directly from repository
            // This avoids the user ownership check since we're already verifying advertisement ownership
            List<DraftPayment> draftPayments = draftPaymentService.getDraftPaymentsByAdvertisement(advertisement);
            for (DraftPayment draftPayment : draftPayments) {
                // Delete directly from repository to avoid user ownership validation
                draftPaymentService.deleteDraftPaymentDirectly(draftPayment.getId());
            }

            // Then delete the advertisement
            advertisementRepository.deleteById(id);
        } else {
            throw new RuntimeException("Advertisement not found");
        }
    }

    @Transactional(readOnly = true)
    public List<Advertisement> getAdvertisementsByCampaign(Campaign campaign) {
        return advertisementRepository.findByCampaignAndStatusInOrderByCreatedAtDesc(campaign,
                Arrays.asList(AdvertisementStatus.APPROVED, AdvertisementStatus.PAID));
    }

    @Transactional(readOnly = true)
    public List<Advertisement> getAdvertisementsByUser(User user) {
        return advertisementRepository.findByUserOrderByCreatedAtDesc(user);
    }

    @Transactional(readOnly = true)
    public List<Advertisement> getApprovedAdvertisementsByUser(User user) {
        return advertisementRepository.findByUserAndStatusOrderByCreatedAtDesc(user, AdvertisementStatus.APPROVED);
    }

    @Transactional(readOnly = true)
    public List<Advertisement> getAdvertisementsByStatus(AdvertisementStatus status) {
        if (status == null) {
            return advertisementRepository.findAll();
        }
        return advertisementRepository.findByStatus(status);
    }

    public List<Advertisement> getPendingAdvertisements() {
        return advertisementRepository.findByStatus(AdvertisementStatus.PENDING);
    }

    @Transactional
    public Advertisement approveAdvertisement(Long id) {
        Optional<Advertisement> optionalAdvertisement = advertisementRepository.findById(id);
        if (optionalAdvertisement.isPresent()) {
            Advertisement advertisement = optionalAdvertisement.get();
            advertisement.setStatus(AdvertisementStatus.APPROVED);
            Advertisement savedAd = advertisementRepository.save(advertisement);
            advertisementRepository.flush();
            entityManager.clear();

            // Create notification for advertisement approval
            notificationService.createNotification(advertisement.getUser(),
                    "Advertisement Approved",
                    "Your advertisement '" + advertisement.getTitle() + "' has been approved and is now live!");

            return savedAd;
        }
        throw new RuntimeException("Advertisement not found");
    }

    public Advertisement rejectAdvertisement(Long id) {
        Optional<Advertisement> optionalAdvertisement = advertisementRepository.findById(id);
        if (optionalAdvertisement.isPresent()) {
            Advertisement advertisement = optionalAdvertisement.get();
            advertisement.setStatus(AdvertisementStatus.REJECTED);
            Advertisement savedAd = advertisementRepository.save(advertisement);

            // Create notification for advertisement rejection
            notificationService.createNotification(advertisement.getUser(),
                    "Advertisement Rejected",
                    "Your advertisement '" + advertisement.getTitle() + "' has been rejected. Please review and resubmit.");

            return savedAd;
        }
        throw new RuntimeException("Advertisement not found");
    }

    public Advertisement getAdvertisementById(Long id) {
        return advertisementRepository.findById(id).orElse(null);
    }

    private String saveImage(MultipartFile imageFile) throws IOException {
        Path uploadPath = Paths.get(UPLOAD_DIR);
        if (!Files.exists(uploadPath)) {
            Files.createDirectories(uploadPath);
        }

        // Generate a shorter filename to avoid database truncation
        String uuid = UUID.randomUUID().toString().substring(0, 8); // Use only first 8 chars of UUID
        String originalFilename = imageFile.getOriginalFilename();
        String extension = ".jpg"; // Default extension
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String filename = "ad_" + uuid + extension;

        Path filePath = uploadPath.resolve(filename);
        Files.copy(imageFile.getInputStream(), filePath);

        return UPLOAD_DIR + filename;
    }
}
