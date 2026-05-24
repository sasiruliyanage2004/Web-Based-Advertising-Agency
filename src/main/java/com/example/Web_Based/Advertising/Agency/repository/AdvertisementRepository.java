package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Advertisement;
import com.example.Web_Based.Advertising.Agency.model.AdvertisementStatus;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AdvertisementRepository extends JpaRepository<Advertisement, Long> {

    List<Advertisement> findByCampaign(Campaign campaign);

    List<Advertisement> findByUser(User user);

    List<Advertisement> findByStatus(AdvertisementStatus status);

    List<Advertisement> findByCampaignAndStatus(Campaign campaign, AdvertisementStatus status);

    @Query("SELECT a FROM Advertisement a WHERE a.campaign = :campaign ORDER BY a.createdAt DESC")
    List<Advertisement> findByCampaignOrderByCreatedAtDesc(@Param("campaign") Campaign campaign);

    @Query("SELECT a FROM Advertisement a WHERE a.user = :user ORDER BY a.createdAt DESC")
    List<Advertisement> findByUserOrderByCreatedAtDesc(@Param("user") User user);

    @Query("SELECT a FROM Advertisement a WHERE a.campaign = :campaign AND a.status = :status ORDER BY a.createdAt DESC")
    List<Advertisement> findByCampaignAndStatusOrderByCreatedAtDesc(@Param("campaign") Campaign campaign, @Param("status") AdvertisementStatus status);

    @Query("SELECT a FROM Advertisement a WHERE a.user = :user AND a.status = :status ORDER BY a.createdAt DESC")
    List<Advertisement> findByUserAndStatusOrderByCreatedAtDesc(@Param("user") User user, @Param("status") AdvertisementStatus status);

    @Query("SELECT a FROM Advertisement a WHERE a.campaign = :campaign AND a.status IN :statuses ORDER BY a.createdAt DESC")
    List<Advertisement> findByCampaignAndStatusInOrderByCreatedAtDesc(@Param("campaign") Campaign campaign, @Param("statuses") List<AdvertisementStatus> statuses);

    @Query("SELECT a FROM Advertisement a WHERE a.user = :user AND a.status IN :statuses ORDER BY a.createdAt DESC")
    List<Advertisement> findByUserAndStatusInOrderByCreatedAtDesc(@Param("user") User user, @Param("statuses") List<AdvertisementStatus> statuses);
}
