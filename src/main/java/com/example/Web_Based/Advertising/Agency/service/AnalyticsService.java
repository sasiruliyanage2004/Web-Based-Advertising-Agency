package com.example.Web_Based.Advertising.Agency.service;

import com.example.Web_Based.Advertising.Agency.model.Campaign;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.repository.CampaignRepository;
import com.example.Web_Based.Advertising.Agency.repository.ClickRepository;
import com.example.Web_Based.Advertising.Agency.repository.ConversionRepository;
import com.example.Web_Based.Advertising.Agency.repository.ImpressionRepository;
import com.example.Web_Based.Advertising.Agency.repository.StarRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AnalyticsService {

    private final CampaignRepository campaignRepository;
    private final ClickRepository clickRepository;
    private final ImpressionRepository impressionRepository;
    private final ConversionRepository conversionRepository;
    private final StarRepository starRepository;

    public AnalyticsService(CampaignRepository campaignRepository,
                            ClickRepository clickRepository,
                            ImpressionRepository impressionRepository,
                            ConversionRepository conversionRepository,
                            StarRepository starRepository) {
        this.campaignRepository = campaignRepository;
        this.clickRepository = clickRepository;
        this.impressionRepository = impressionRepository;
        this.conversionRepository = conversionRepository;
        this.starRepository = starRepository;
    }

    /**
     * Get analytics data for a specific campaign
     */
    public Map<String, Object> getCampaignAnalytics(Campaign campaign, LocalDate startDate, LocalDate endDate) {
        Map<String, Object> analytics = new HashMap<>();

        try {
            // Get total counts for the campaign
            long impressions = impressionRepository.countByCampaign(campaign);
            long clicks = clickRepository.countByCampaign(campaign);
            long conversions = conversionRepository.countByCampaign(campaign);
            long stars = starRepository.countByCampaign(campaign);

            // Calculate metrics - Using clicks and stars for engagement rate instead of traditional CTR
            double clickThroughRate = clicks > 0 ? (double) stars / clicks * 100 : 0.0;
            double conversionRate = clicks > 0 ? (double) conversions / clicks * 100 : 0.0;

            // Get daily breakdown
            Map<String, Long> dailyImpressions = getDailyImpressions(campaign, startDate, endDate);
            Map<String, Long> dailyClicks = getDailyClicks(campaign, startDate, endDate);
            Map<String, Long> dailyConversions = getDailyConversions(campaign, startDate, endDate);
            Map<String, Long> dailyStars = getDailyStars(campaign, startDate, endDate);

            analytics.put("campaignId", campaign.getId());
            analytics.put("campaignName", campaign.getCampaignName());
            analytics.put("impressions", impressions);
            analytics.put("clicks", clicks);
            analytics.put("conversions", conversions);
            analytics.put("stars", stars);
            analytics.put("clickThroughRate", clickThroughRate);
            analytics.put("conversionRate", conversionRate);
            analytics.put("dailyImpressions", dailyImpressions);
            analytics.put("dailyClicks", dailyClicks);
            analytics.put("dailyConversions", dailyConversions);
            analytics.put("dailyStars", dailyStars);

        } catch (Exception e) {
            System.err.println("Error getting campaign analytics: " + e.getMessage());
            e.printStackTrace();

            // Return default values on error
            analytics.put("campaignId", campaign.getId());
            analytics.put("campaignName", campaign.getCampaignName());
            analytics.put("impressions", 0);
            analytics.put("clicks", 0);
            analytics.put("conversions", 0);
            analytics.put("stars", 0);
            analytics.put("clickThroughRate", 0.0);
            analytics.put("conversionRate", 0.0);
            analytics.put("dailyImpressions", new HashMap<String, Long>());
            analytics.put("dailyClicks", new HashMap<String, Long>());
            analytics.put("dailyConversions", new HashMap<String, Long>());
            analytics.put("dailyStars", new HashMap<String, Long>());
        }

        return analytics;
    }

    /**
     * Get analytics summary for a user's all campaigns
     */
    public Map<String, Object> getUserAnalyticsSummary(User user) {
        Map<String, Object> summary = new HashMap<>();

        try {
            List<Campaign> userCampaigns = campaignRepository.findByOwner(user);

            long totalImpressions = 0;
            long totalClicks = 0;
            long totalConversions = 0;
            long totalStars = 0;

            for (Campaign campaign : userCampaigns) {
                totalImpressions += impressionRepository.countByCampaign(campaign);
                totalClicks += clickRepository.countByCampaign(campaign);
                totalConversions += conversionRepository.countByCampaign(campaign);
                totalStars += starRepository.countByCampaign(campaign);
            }

            double overallCTR = totalClicks > 0 ? (double) totalStars / totalClicks * 100 : 0.0;
            double overallConversionRate = totalClicks > 0 ? (double) totalConversions / totalClicks * 100 : 0.0;

            summary.put("totalCampaigns", userCampaigns.size());
            summary.put("totalImpressions", totalImpressions);
            summary.put("totalClicks", totalClicks);
            summary.put("totalConversions", totalConversions);
            summary.put("totalStars", totalStars);
            summary.put("overallCTR", overallCTR);
            summary.put("overallConversionRate", overallConversionRate);

        } catch (Exception e) {
            System.err.println("Error getting user analytics summary: " + e.getMessage());
            e.printStackTrace();

            // Return default values on error
            summary.put("totalCampaigns", 0);
            summary.put("totalImpressions", 0);
            summary.put("totalClicks", 0);
            summary.put("totalConversions", 0);
            summary.put("totalStars", 0);
            summary.put("overallCTR", 0.0);
            summary.put("overallConversionRate", 0.0);
        }

        return summary;
    }

    /**
     * Get campaign performance comparison
     */
    public Map<String, Object> getCampaignPerformanceComparison(User user) {
        Map<String, Object> comparison = new HashMap<>();

        List<Campaign> campaigns = campaignRepository.findByOwner(user);
        Map<String, Map<String, Object>> campaignStats = new HashMap<>();

        for (Campaign campaign : campaigns) {
            Map<String, Object> stats = new HashMap<>();

            long impressions = impressionRepository.countByCampaign(campaign);
            long clicks = clickRepository.countByCampaign(campaign);
            long conversions = conversionRepository.countByCampaign(campaign);
            long stars = starRepository.countByCampaign(campaign);

            double ctr = clicks > 0 ? (double) stars / clicks * 100 : 0.0;
            double conversionRate = clicks > 0 ? (double) conversions / clicks * 100 : 0.0;

            stats.put("impressions", impressions);
            stats.put("clicks", clicks);
            stats.put("conversions", conversions);
            stats.put("stars", stars);
            stats.put("ctr", ctr);
            stats.put("conversionRate", conversionRate);

            campaignStats.put(campaign.getCampaignName(), stats);
        }

        comparison.put("campaignStats", campaignStats);
        return comparison;
    }

    private Map<String, Long> getDailyImpressions(Campaign campaign, LocalDate start, LocalDate end) {
        Map<String, Long> dailyData = new HashMap<>();
        try {
            List<Object[]> results = impressionRepository.dailyCounts(campaign, start, end);

            for (Object[] result : results) {
                if (result.length >= 2 && result[0] != null && result[1] != null) {
                    LocalDate date = convertToLocalDate(result[0]);
                    Long count = (Long) result[1];
                    dailyData.put(date.toString(), count);
                }
            }
        } catch (Exception e) {
            // Log error and return empty map
            System.err.println("Error getting daily impressions: " + e.getMessage());
        }

        return dailyData;
    }

    private Map<String, Long> getDailyClicks(Campaign campaign, LocalDate start, LocalDate end) {
        Map<String, Long> dailyData = new HashMap<>();
        try {
            List<Object[]> results = clickRepository.dailyCounts(campaign, start, end);

            for (Object[] result : results) {
                if (result.length >= 2 && result[0] != null && result[1] != null) {
                    LocalDate date = convertToLocalDate(result[0]);
                    Long count = (Long) result[1];
                    dailyData.put(date.toString(), count);
                }
            }
        } catch (Exception e) {
            // Log error and return empty map
            System.err.println("Error getting daily clicks: " + e.getMessage());
        }

        return dailyData;
    }

    private Map<String, Long> getDailyConversions(Campaign campaign, LocalDate start, LocalDate end) {
        Map<String, Long> dailyData = new HashMap<>();
        try {
            List<Object[]> results = conversionRepository.dailyCounts(campaign, start, end);

            for (Object[] result : results) {
                if (result.length >= 2 && result[0] != null && result[1] != null) {
                    LocalDate date = convertToLocalDate(result[0]);
                    Long count = (Long) result[1];
                    dailyData.put(date.toString(), count);
                }
            }
        } catch (Exception e) {
            // Log error and return empty map
            System.err.println("Error getting daily conversions: " + e.getMessage());
        }

        return dailyData;
    }

    private Map<String, Long> getDailyStars(Campaign campaign, LocalDate start, LocalDate end) {
        Map<String, Long> dailyData = new HashMap<>();
        try {
            List<Object[]> results = starRepository.dailyCounts(campaign, start, end);

            for (Object[] result : results) {
                if (result.length >= 2 && result[0] != null && result[1] != null) {
                    LocalDate date = convertToLocalDate(result[0]);
                    Long count = (Long) result[1];
                    dailyData.put(date.toString(), count);
                }
            }
        } catch (Exception e) {
            // Log error and return empty map
            System.err.println("Error getting daily stars: " + e.getMessage());
        }

        return dailyData;
    }


    private LocalDate convertToLocalDate(Object dateObj) {
        if (dateObj instanceof java.sql.Date) {
            return ((java.sql.Date) dateObj).toLocalDate();
        } else if (dateObj instanceof java.time.LocalDate) {
            return (java.time.LocalDate) dateObj;
        } else if (dateObj instanceof java.util.Date) {
            return ((java.util.Date) dateObj).toInstant()
                    .atZone(java.time.ZoneId.systemDefault())
                    .toLocalDate();
        } else {
            throw new IllegalArgumentException("Unsupported date type: " + dateObj.getClass());
        }
    }
}

