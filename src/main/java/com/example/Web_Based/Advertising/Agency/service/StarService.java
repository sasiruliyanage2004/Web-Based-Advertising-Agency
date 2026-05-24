package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Star;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.StarRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.Optional;

@Service
@Transactional
public class StarService {
    
    private final StarRepository starRepository;
    
    public StarService(StarRepository starRepository) {
        this.starRepository = starRepository;
    }
    
    public boolean toggleStar(Campaign campaign, User user) {
        Optional<Star> existingStar = starRepository.findByCampaignAndUser(campaign, user);
        
        if (existingStar.isPresent()) {
            starRepository.delete(existingStar.get());
            return false; // Unstarred
        } else {
            Star star = new Star();
            star.setCampaign(campaign);
            star.setUser(user);
            starRepository.save(star);
            return true; // Starred
        }
    }
    
    public boolean isStarred(Campaign campaign, User user) {
        return starRepository.existsByCampaignAndUser(campaign, user);
    }
    
    public long getStarCount(Campaign campaign) {
        return starRepository.countByCampaign(campaign);
    }
}
