package com.spaclinic.datamining.clustering;

/**
 * Domain model for cluster profile
 * Represents customer segment characteristics
 */
public class ClusterProfile {
    private int clusterNumber;
    private String clusterName;
    private int customerCount;
    private double avgTotalSpent;
    private double avgVisitCount;
    private double avgBookingValue;
    private double avgDaysSinceLastVisit;

    public ClusterProfile(int clusterNumber, String clusterName) {
        this.clusterNumber = clusterNumber;
        this.clusterName = clusterName;
    }

    public int getClusterNumber() {
        return clusterNumber;
    }

    public String getClusterName() {
        return clusterName;
    }

    public void setClusterName(String clusterName) {
        this.clusterName = clusterName;
    }

    public int getCustomerCount() {
        return customerCount;
    }

    public void setCustomerCount(int customerCount) {
        this.customerCount = customerCount;
    }

    public double getAvgTotalSpent() {
        return avgTotalSpent;
    }

    public void setAvgTotalSpent(double avgTotalSpent) {
        this.avgTotalSpent = avgTotalSpent;
    }

    public double getAvgVisitCount() {
        return avgVisitCount;
    }

    public void setAvgVisitCount(double avgVisitCount) {
        this.avgVisitCount = avgVisitCount;
    }

    public double getAvgBookingValue() {
        return avgBookingValue;
    }

    public void setAvgBookingValue(double avgBookingValue) {
        this.avgBookingValue = avgBookingValue;
    }

    public double getAvgDaysSinceLastVisit() {
        return avgDaysSinceLastVisit;
    }

    public void setAvgDaysSinceLastVisit(double avgDaysSinceLastVisit) {
        this.avgDaysSinceLastVisit = avgDaysSinceLastVisit;
    }

    @Override
    public String toString() {
        return String.format(
                "Cluster %d: %s\n" +
                        "  Customers: %d\n" +
                        "  Avg Total Spent: %.0f VND\n" +
                        "  Avg Visit Count: %.1f\n" +
                        "  Avg Booking Value: %.0f VND\n" +
                        "  Avg Days Since Last Visit: %.1f",
                clusterNumber, clusterName, customerCount,
                avgTotalSpent, avgVisitCount, avgBookingValue, avgDaysSinceLastVisit);
    }
}
