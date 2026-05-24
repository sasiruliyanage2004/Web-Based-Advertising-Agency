package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Click;
import com.example.Web_Based.Advertising.Agency.repository.ClickRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class ClickService {
    
    private final ClickRepository clickRepository;
    
    public ClickService(ClickRepository clickRepository) {
        this.clickRepository = clickRepository;
    }
    
    public Click save(Click click) {
        return clickRepository.save(click);
    }
    
    public Optional<Click> findById(Long id) {
        return clickRepository.findById(id);
    }
    
    public List<Click> findAll() {
        return clickRepository.findAll();
    }
    
    public long countByCampaign(com.example.Web_Based.Advertising.Agency.model.Campaign campaign) {
        return clickRepository.countByCampaign(campaign);
    }
    
    public long countByCampaignAndIsRegisteredUser(com.example.Web_Based.Advertising.Agency.model.Campaign campaign, boolean isRegisteredUser) {
        return clickRepository.countByCampaignAndIsRegisteredUser(campaign, isRegisteredUser);
    }
    
    public void deleteById(Long id) {
        clickRepository.deleteById(id);
    }
    
    public void trackClick(com.example.Web_Based.Advertising.Agency.model.Campaign campaign, 
                          com.example.Web_Based.Advertising.Agency.model.User user, 
                          boolean isRegisteredUser) {
        Click click = new Click();
        click.setCampaign(campaign);
        click.setUser(user);
        click.setRegisteredUser(isRegisteredUser);
        click.setOccurredAt(java.time.LocalDateTime.now());
        
        clickRepository.save(click);
    }
}
