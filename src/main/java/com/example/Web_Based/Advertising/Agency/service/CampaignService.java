package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.CampaignRepository;
import com.example.Web_Based.Advertising.Agency.factory.CampaignFactoryManager;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.Assert;

@Service
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final NotificationService notificationService;
    private final CampaignFactoryManager factoryManager;

    public CampaignService(CampaignRepository campaignRepository,
                           NotificationService notificationService,
                           CampaignFactoryManager factoryManager) {
        this.campaignRepository = campaignRepository;
        this.notificationService = notificationService;
        this.factoryManager = factoryManager;
    }

    public List<Campaign> list(User owner, CampaignStatus status) {
        if (status == null) return campaignRepository.findByOwner(owner);
        return campaignRepository.findByOwnerAndStatus(owner, status);
    }

    @Transactional
    public Campaign create(@Valid Campaign campaign, User owner) {
        validateDates(campaign.getStartDate(), campaign.getEndDate());
        campaign.setOwner(owner);
        campaign.setStatus(CampaignStatus.DRAFT);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign createCampaign(@Valid CampaignCreationRequest request, User owner) {
        validateDates(request.getStartDate(), request.getEndDate());

        Campaign campaign = factoryManager.createCampaign(request, owner);
        Campaign savedCampaign = campaignRepository.save(campaign);

        // Handle image upload if provided
        if (request.getImageFile() != null && !request.getImageFile().isEmpty()) {
            handleImageUpload(savedCampaign, request.getImageFile());
        }

        return savedCampaign;
    }

    @Transactional
    public Campaign createWithImage(@Valid Campaign campaign, User owner, org.springframework.web.multipart.MultipartFile image) {
        Campaign saved = create(campaign, owner);
        handleImageUpload(saved, image);
        return saved;
    }

    @Transactional
    public Campaign update(@Valid Campaign updates, Long id, User owner) {
        Campaign existing = getOwned(id, owner);
        validateDates(updates.getStartDate(), updates.getEndDate());
        existing.setCampaignName(updates.getCampaignName());
        existing.setCategory(updates.getCategory());
        existing.setDescription(updates.getDescription());
        existing.setStartDate(updates.getStartDate());
        existing.setEndDate(updates.getEndDate());
        existing.setBrand(updates.getBrand());
        existing.setTargetAudience(updates.getTargetAudience());
        return campaignRepository.save(existing);
    }

    @Transactional
    public Campaign updateWithImage(@Valid Campaign updates, Long id, User owner, org.springframework.web.multipart.MultipartFile image) {
        Campaign saved = update(updates, id, owner);
        handleImageUpload(saved, image);
        return saved;
    }

    public void handleImageUpload(Campaign campaign, org.springframework.web.multipart.MultipartFile image) {
        if (image == null || image.isEmpty()) return;
        try {
            java.nio.file.Path uploadDir = java.nio.file.Paths.get(System.getProperty("user.dir"), "uploads", "campaign-images").toAbsolutePath();
            java.nio.file.Files.createDirectories(uploadDir);

            // Generate a shorter filename to avoid database truncation
            String uuid = java.util.UUID.randomUUID().toString().substring(0, 8); // Use only first 8 chars of UUID
            String extension = "";
            String original = image.getOriginalFilename();
            if (original != null && original.contains(".")) {
                extension = original.substring(original.lastIndexOf("."));
            }
            String filename = "c" + campaign.getId() + "_" + uuid + extension;

            java.nio.file.Path target = uploadDir.resolve(filename);
            try (java.io.InputStream in = image.getInputStream()) {
                java.nio.file.Files.copy(in, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            }
            campaign.setImagePath("uploads/campaign-images/" + filename);
            campaignRepository.save(campaign);
        } catch (Exception ex) {
            throw new RuntimeException("Failed to store image", ex);
        }
    }

    @Transactional
    public Campaign schedule(Long id, LocalDate start, LocalDate end, User owner) {
        Campaign campaign = getOwned(id, owner);
        validateDates(start, end);
        campaign.setStartDate(start);
        campaign.setEndDate(end);
        if (LocalDate.now().isBefore(start)) {
            campaign.setStatus(CampaignStatus.DRAFT);
        } else {
            campaign.setStatus(CampaignStatus.ACTIVE);
        }
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign pause(Long id, User owner) {
        Campaign campaign = getOwned(id, owner);
        if (campaign.getStatus() == CampaignStatus.ACTIVE) {
            campaign.setStatus(CampaignStatus.PAUSED);
        }
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign resume(Long id, User owner) {
        Campaign campaign = getOwned(id, owner);
        if (campaign.getStatus() == CampaignStatus.PAUSED) {
            campaign.setStatus(CampaignStatus.ACTIVE);
        }
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign complete(Long id, User owner) {
        Campaign campaign = getOwned(id, owner);
        campaign.setStatus(CampaignStatus.COMPLETED);
        return campaignRepository.save(campaign);
    }

    public Campaign getOwned(Long id, User owner) {
        Campaign campaign = campaignRepository.findById(id).orElseThrow();
        Assert.isTrue(campaign.getOwner().getId().equals(owner.getId()), "Not your campaign");
        return campaign;
    }

    @Transactional
    public void deleteOwned(Long id, User owner) {
        Campaign campaign = getOwned(id, owner);
        campaignRepository.delete(campaign);
    }

    // Admin operations (no ownership checks)
    public List<Campaign> listAll(CampaignStatus status) {
        if (status == null) return campaignRepository.findAll();
        return campaignRepository.findByStatus(status);
    }

    @Transactional
    public Campaign adminUpdate(Long id, @Valid Campaign updates) {
        Campaign existing = campaignRepository.findById(id).orElseThrow();
        validateDates(updates.getStartDate(), updates.getEndDate());
        existing.setCampaignName(updates.getCampaignName());
        existing.setStartDate(updates.getStartDate());
        existing.setEndDate(updates.getEndDate());
        existing.setBrand(updates.getBrand());
        existing.setTargetAudience(updates.getTargetAudience());
        return campaignRepository.save(existing);
    }

    @Transactional
    public Campaign adminSchedule(Long id, LocalDate start, LocalDate end) {
        Campaign campaign = campaignRepository.findById(id).orElseThrow();
        validateDates(start, end);
        campaign.setStartDate(start);
        campaign.setEndDate(end);
        campaign.setStatus(LocalDate.now().isBefore(start) ? CampaignStatus.DRAFT : CampaignStatus.ACTIVE);
        return campaignRepository.save(campaign);
    }

    @Transactional
    public Campaign adminSetStatus(Long id, CampaignStatus status) {
        Campaign campaign = campaignRepository.findById(id).orElseThrow();
        CampaignStatus oldStatus = campaign.getStatus();
        campaign.setStatus(status);
        Campaign savedCampaign = campaignRepository.save(campaign);

        // Create notification for campaign status change
        if (oldStatus != status) {
            String message = "";
            switch (status) {
                case ACTIVE:
                    message = "Your campaign '" + campaign.getCampaignName() + "' has been activated and is now live!";
                    notificationService.createNotification(campaign.getOwner(), "Campaign Activated", message);
                    break;
                case PAUSED:
                    message = "Your campaign '" + campaign.getCampaignName() + "' has been paused.";
                    notificationService.createNotification(campaign.getOwner(), "Campaign Paused", message);
                    break;
                case COMPLETED:
                    message = "Your campaign '" + campaign.getCampaignName() + "' has been completed.";
                    notificationService.createNotification(campaign.getOwner(), "Campaign Completed", message);
                    break;
                case DRAFT:
                    message = "Your campaign '" + campaign.getCampaignName() + "' has been moved back to draft status.";
                    notificationService.createNotification(campaign.getOwner(), "Campaign Draft", message);
                    break;
            }
        }

        return savedCampaign;
    }

    public Campaign getById(Long id) {
        return campaignRepository.findById(id).orElseThrow();
    }

    public java.util.Optional<Campaign> findById(Long id) {
        return campaignRepository.findById(id);
    }

    public List<Campaign> findByOwner(User owner) {
        return campaignRepository.findByOwner(owner);
    }

    public Campaign save(Campaign campaign) {
        return campaignRepository.save(campaign);
    }

    public void deleteById(Long id) {
        campaignRepository.deleteById(id);
    }

    private void validateDates(LocalDate start, LocalDate end) {
        Assert.notNull(start, "startDate is required");
        Assert.notNull(end, "endDate is required");
        Assert.isTrue(!end.isBefore(start), "endDate must be on/after startDate");
    }
}


