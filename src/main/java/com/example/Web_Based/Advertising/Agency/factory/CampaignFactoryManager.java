package com.example.Web_Based.Advertising.Agency.factory;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.CampaignCategory;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.dto.CampaignCreationRequest;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class CampaignFactoryManager {

    private final List<CampaignFactory> factories;

    public CampaignFactoryManager(List<CampaignFactory> factories) {
        this.factories = factories;
    }

    public Campaign createCampaign(CampaignCreationRequest request, User owner) {
        CampaignFactory factory = findFactory(request.getCategory());
        return factory.createCampaign(request, owner);
    }

    private CampaignFactory findFactory(CampaignCategory category) {
        return factories.stream()
                .filter(factory -> factory.supports(category))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(
                        "No factory found for campaign category: " + category));
    }

    public List<CampaignFactory> getAvailableFactories() {
        return factories;
    }
}
