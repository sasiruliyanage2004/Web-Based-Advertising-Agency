package com.example.Web_Based.Advertising.Agency.factory;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import org.springframework.stereotype.Component;

@Component
public class AutomotiveCampaignFactory implements CampaignFactory {

    @Override
    public Campaign createCampaign(CampaignCreationRequest request, User owner) {
        // Validate automotive-specific requirements
        validateAutomotiveRequirements(request);

        // Create base campaign
        Campaign campaign = createBaseCampaign(request, owner);

        // Apply automotive-specific logic
        applyAutomotiveSpecificLogic(campaign, request);

        return campaign;
    }

    @Override
    public boolean supports(CampaignCategory category) {
        return category == CampaignCategory.AUTOMOTIVE;
    }

    @Override
    public CampaignCategory getSupportedCategory() {
        return CampaignCategory.AUTOMOTIVE;
    }

    private Campaign createBaseCampaign(CampaignCreationRequest request, User owner) {
        Campaign campaign = new Campaign();
        campaign.setCampaignName(request.getCampaignName());
        campaign.setCategory(request.getCategory());
        campaign.setDescription(request.getDescription());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());
        campaign.setBrand(request.getBrand());
        campaign.setTargetAudience(request.getTargetAudience());
        campaign.setOwner(owner);
        campaign.setStatus(CampaignStatus.DRAFT);
        return campaign;
    }

    private void applyAutomotiveSpecificLogic(Campaign campaign, CampaignCreationRequest request) {
        // Set automotive-specific defaults
        if (campaign.getTargetAudience() == null || campaign.getTargetAudience().isEmpty()) {
            campaign.setTargetAudience("Car buyers aged 25-65");
        }

        // Add automotive-specific data to description
        String enhancedDescription = campaign.getDescription();
        if (request.getCategorySpecificData() != null) {
            String vehicleType = (String) request.getCategorySpecificData().get("vehicleType");
            String fuelType = (String) request.getCategorySpecificData().get("fuelType");

            if (vehicleType != null) {
                enhancedDescription += "\nVehicle Type: " + vehicleType;
            }
            if (fuelType != null) {
                enhancedDescription += "\nFuel Type: " + fuelType;
            }
        }
        campaign.setDescription(enhancedDescription);
    }

    private void validateAutomotiveRequirements(CampaignCreationRequest request) {
        if (request.getCategorySpecificData() != null) {
            String vehicleType = (String) request.getCategorySpecificData().get("vehicleType");
            if (vehicleType == null || vehicleType.trim().isEmpty()) {
                throw new IllegalArgumentException("Vehicle type is required for automotive campaigns");
            }
        }
    }
}
