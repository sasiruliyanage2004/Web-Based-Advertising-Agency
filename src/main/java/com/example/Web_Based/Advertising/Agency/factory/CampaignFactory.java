package com.example.Web_Based.Advertising.Agency.factory;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;

public interface CampaignFactory {
    Campaign createCampaign(CampaignCreationRequest request, User owner);
    boolean supports(CampaignCategory category);
    CampaignCategory getSupportedCategory();
}
