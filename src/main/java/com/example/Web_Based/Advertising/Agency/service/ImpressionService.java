package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Impression;
import com.example.Web_Based.Advertising.Agency.repository.ImpressionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ImpressionService {
    
    private final ImpressionRepository impressionRepository;
    
    public ImpressionService(ImpressionRepository impressionRepository) {
        this.impressionRepository = impressionRepository;
    }
    
    public Impression save(Impression impression) {
        return impressionRepository.save(impression);
    }
    
    public Optional<Impression> findById(Long id) {
        return impressionRepository.findById(id);
    }
    
    public List<Impression> findAll() {
        return impressionRepository.findAll();
    }
    
    public long countByCampaign(com.example.Web_Based.Advertising.Agency.model.Campaign campaign) {
        return impressionRepository.countByCampaign(campaign);
    }
    
    public long countByCampaignAndIsRegisteredUser(com.example.Web_Based.Advertising.Agency.model.Campaign campaign, boolean isRegisteredUser) {
        return impressionRepository.countByCampaignAndIsRegisteredUser(campaign, isRegisteredUser);
    }
    
    public void deleteById(Long id) {
        impressionRepository.deleteById(id);
    }
}
