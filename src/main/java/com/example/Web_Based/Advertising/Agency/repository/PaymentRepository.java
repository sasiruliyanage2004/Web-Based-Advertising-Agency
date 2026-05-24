package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.Payment;
import com.example.Web_Based.Advertising.Agency.model.User;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    List<Payment> findByCampaign(Campaign campaign);

    @Query("select p from Payment p where p.campaign.owner = :owner order by p.createdAt desc")
    List<Payment> findByOwner(@Param("owner") User owner);
    
    @Query("select p from Payment p where p.campaign.owner.id = :userId order by p.createdAt desc")
    List<Payment> findByCampaignOwnerIdOrderByCreatedAtDesc(@Param("userId") Long userId);
}


