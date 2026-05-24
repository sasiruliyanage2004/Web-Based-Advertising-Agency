package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.Click;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ClickRepository extends JpaRepository<Click, Long> {
    long countByCampaign(Campaign campaign);
    long countByCampaignAndIsRegisteredUser(Campaign campaign, boolean isRegisteredUser);

    @Query("select DATE(c.occurredAt) as d, count(c) from Click c where c.campaign = :campaign and DATE(c.occurredAt) between :start and :end group by DATE(c.occurredAt) order by d")
    List<Object[]> dailyCounts(@Param("campaign") Campaign campaign, @Param("start") LocalDate start, @Param("end") LocalDate end);
}


