package com.example.Web_Based.Advertising.Agency.dto;

import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.Map;

public class CampaignCreationRequest {

    @NotBlank(message = "Campaign name is required")
    private String campaignName;

    @NotNull(message = "Category is required")
    private CampaignCategory category;

    @NotBlank(message = "Description is required")
    private String description;

    @NotNull(message = "Start date is required")
    @FutureOrPresent(message = "Start date must be today or in the future")
    private LocalDate startDate;

    @NotNull(message = "End date is required")
    private LocalDate endDate;

    @NotBlank(message = "Brand is required")
    private String brand;

    @NotBlank(message = "Target audience is required")
    private String targetAudience;

    // Category-specific data
    private Map<String, Object> categorySpecificData;

    // Image upload
    private org.springframework.web.multipart.MultipartFile imageFile;

    // Constructors
    public CampaignCreationRequest() {}

    public CampaignCreationRequest(String campaignName, CampaignCategory category,
                                   String description, LocalDate startDate, LocalDate endDate,
                                   String brand, String targetAudience) {
        this.campaignName = campaignName;
        this.category = category;
        this.description = description;
        this.startDate = startDate;
        this.endDate = endDate;
        this.brand = brand;
        this.targetAudience = targetAudience;
    }

    // Getters and Setters
    public String getCampaignName() { return campaignName; }
    public void setCampaignName(String campaignName) { this.campaignName = campaignName; }

    public CampaignCategory getCategory() { return category; }
    public void setCategory(CampaignCategory category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public LocalDate getStartDate() { return startDate; }
    public void setStartDate(LocalDate startDate) { this.startDate = startDate; }

    public LocalDate getEndDate() { return endDate; }
    public void setEndDate(LocalDate endDate) { this.endDate = endDate; }

    public String getBrand() { return brand; }
    public void setBrand(String brand) { this.brand = brand; }

    public String getTargetAudience() { return targetAudience; }
    public void setTargetAudience(String targetAudience) { this.targetAudience = targetAudience; }

    public Map<String, Object> getCategorySpecificData() { return categorySpecificData; }
    public void setCategorySpecificData(Map<String, Object> categorySpecificData) {
        this.categorySpecificData = categorySpecificData;
    }

    public org.springframework.web.multipart.MultipartFile getImageFile() { return imageFile; }
    public void setImageFile(org.springframework.web.multipart.MultipartFile imageFile) {
        this.imageFile = imageFile;
    }
}
