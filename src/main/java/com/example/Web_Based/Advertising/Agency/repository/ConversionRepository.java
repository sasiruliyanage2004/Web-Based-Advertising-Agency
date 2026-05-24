package com.example.Web_Based.Advertising.Agency.repository;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.Conversion;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ConversionRepository extends JpaRepository<Conversion, Long> {
    long countByCampaign(Campaign campaign);

    @Query("select DATE(v.occurredAt) as d, count(v) from Conversion v where v.campaign = :campaign and DATE(v.occurredAt) between :start and :end group by DATE(v.occurredAt) order by d")
    List<Object[]> dailyCounts(@Param("campaign") Campaign campaign, @Param("start") LocalDate start, @Param("end") LocalDate end);
}


