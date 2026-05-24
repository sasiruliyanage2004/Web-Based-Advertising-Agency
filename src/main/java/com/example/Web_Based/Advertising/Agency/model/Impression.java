package com.example.Web_Based.Advertising.Agency.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "impressions")
public class Impression {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campaign_id", nullable = false)
    private Campaign campaign;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id")
    private User user;

    @Column(nullable = false)
    private boolean isRegisteredUser = false;

    @Column(nullable = false)
    private LocalDateTime occurredAt = LocalDateTime.now();

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Campaign getCampaign() { return campaign; }
    public void setCampaign(Campaign campaign) { this.campaign = campaign; }
    public User getUser() { return user; }
    public void setUser(User user) { this.user = user; }
    public boolean isRegisteredUser() { return isRegisteredUser; }
    public void setRegisteredUser(boolean registeredUser) { isRegisteredUser = registeredUser; }
    public LocalDateTime getOccurredAt() { return occurredAt; }
    public void setOccurredAt(LocalDateTime occurredAt) { this.occurredAt = occurredAt; }
}

