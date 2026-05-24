package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.Impression;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ImpressionRepository extends JpaRepository<Impression, Long> {
    long countByCampaign(Campaign campaign);
    long countByCampaignAndIsRegisteredUser(Campaign campaign, boolean isRegisteredUser);

    @Query("select DATE(i.occurredAt) as d, count(i) from Impression i where i.campaign = :campaign and DATE(i.occurredAt) between :start and :end group by DATE(i.occurredAt) order by d")
    List<Object[]> dailyCounts(@Param("campaign") Campaign campaign, @Param("start") LocalDate start, @Param("end") LocalDate end);
}


