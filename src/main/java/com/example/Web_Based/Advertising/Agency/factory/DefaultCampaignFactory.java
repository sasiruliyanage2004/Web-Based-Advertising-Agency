package com.example.Web_Based.Advertising.Agency.factory;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import com.example.Web_Based.Advertising.Agency.model.CampaignStatus;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import org.springframework.stereotype.Component;

@Component
public class DefaultCampaignFactory implements CampaignFactory {

    @Override
    public Campaign createCampaign(CampaignCreationRequest request, User owner) {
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

    @Override
    public boolean supports(CampaignCategory category) {
        return category == CampaignCategory.MOBILE_PHONES ||
                category == CampaignCategory.ELECTRONICS ||
                category == CampaignCategory.FASHION_AND_BEAUTY ||
                category == CampaignCategory.EDUCATION ||
                category == CampaignCategory.OTHER;
    }

    @Override
    public CampaignCategory getSupportedCategory() {
        return null; // Supports multiple categories
    }
}
