package com.spaclinic.datamining.classification;

import java.util.ArrayList;
import java.util.List;

/**
 * Domain model for time slot recommendation results
 */
public class TimeSlotRecommendation {
    private String timeBucket;
    private double confidence;
    private String predictedSatisfaction;

    public TimeSlotRecommendation(String timeBucket, String predictedSatisfaction,
            double confidence) {
        this.timeBucket = timeBucket;
        this.predictedSatisfaction = predictedSatisfaction;
        this.confidence = confidence;
    }

    public String getTimeBucket() {
        return timeBucket;
    }

    public double getConfidence() {
        return confidence;
    }

    public String getPredictedSatisfaction() {
        return predictedSatisfaction;
    }

    public boolean isHighSatisfaction() {
        return "High".equals(predictedSatisfaction);
    }

    @Override
    public String toString() {
        return String.format("%s (Predicted: %s, Confidence: %.2f%%)",
                timeBucket, predictedSatisfaction, confidence * 100);
    }

    /**
     * Filter recommendations to only include High satisfaction predictions
     */
    public static List<TimeSlotRecommendation> filterHighSatisfaction(
            List<TimeSlotRecommendation> recommendations) {
        List<TimeSlotRecommendation> filtered = new ArrayList<>();
        for (TimeSlotRecommendation rec : recommendations) {
            if (rec.isHighSatisfaction()) {
                filtered.add(rec);
            }
        }
        return filtered;
    }
}
