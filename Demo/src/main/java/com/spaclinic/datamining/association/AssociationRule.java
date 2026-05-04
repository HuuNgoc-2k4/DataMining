package com.spaclinic.datamining.association;

/**
 * Domain model representing an association rule
 */
public class AssociationRule {
    private String premise; // Left-hand side (LHS)
    private String conclusion; // Right-hand side (RHS)
    private double support; // Support value
    private double confidence; // Confidence value
    private double lift; // Lift value

    public AssociationRule(String premise, String conclusion, double support,
            double confidence, double lift) {
        this.premise = premise;
        this.conclusion = conclusion;
        this.support = support;
        this.confidence = confidence;
        this.lift = lift;
    }

    public String getPremise() {
        return premise;
    }

    public String getConclusion() {
        return conclusion;
    }

    public double getSupport() {
        return support;
    }

    public double getConfidence() {
        return confidence;
    }

    public double getLift() {
        return lift;
    }

    /**
     * Check if the conclusion (RHS) contains TimeBucket or Service
     */
    public boolean hasRelevantConclusion() {
        return conclusion.contains("TimeBucket=") || conclusion.contains("Service=");
    }

    @Override
    public String toString() {
        return String.format("IF %s THEN %s [Support=%.3f, Confidence=%.3f, Lift=%.3f]",
                premise, conclusion, support, confidence, lift);
    }
}
