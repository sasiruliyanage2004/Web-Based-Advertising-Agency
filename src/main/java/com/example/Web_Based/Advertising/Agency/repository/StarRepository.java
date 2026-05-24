package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Star;
import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface StarRepository extends JpaRepository<Star, Long> {
    Optional<Star> findByCampaignAndUser(Campaign campaign, User user);
    long countByCampaign(Campaign campaign);
    boolean existsByCampaignAndUser(Campaign campaign, User user);

    @Query("select DATE(s.createdAt) as d, count(s) from Star s where s.campaign = :campaign and DATE(s.createdAt) between :start and :end group by DATE(s.createdAt) order by d")
    List<Object[]> dailyCounts(@Param("campaign") Campaign campaign, @Param("start") LocalDate start, @Param("end") LocalDate end);
}
