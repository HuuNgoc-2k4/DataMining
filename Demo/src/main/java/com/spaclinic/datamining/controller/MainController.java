package com.spaclinic.datamining.controller;

import com.spaclinic.datamining.association.AssociationRuleMiner;
import com.spaclinic.datamining.classification.DecisionTreeClassifier;
import com.spaclinic.datamining.classification.TimeSlotRecommendation;
import com.spaclinic.datamining.clustering.ClusterProfile;
import com.spaclinic.datamining.clustering.CustomerClustering;
import java.util.List;

/**
 * Main Controller to orchestrate all data mining modules
 * Integrates: Clustering, Association Rules, and Decision Tree
 */
public class MainController {

    private CustomerClustering clustering;
    private AssociationRuleMiner associationMiner;
    private DecisionTreeClassifier decisionTree;

    private boolean isInitialized = false;

    /**
     * Initialize all data mining modules with ARFF files
     */
    public void initialize() throws Exception {
        System.out.println("Initializing Spa Clinic Data Mining System...\n");

        // Initialize Clustering Module
        System.out.println("Loading Clustering Module...");
        clustering = new CustomerClustering();
        clustering.loadData("clustering.arff");
        clustering.normalizeData();
        clustering.setNumClusters(3);
        clustering.runKMeans();
        clustering.buildClusterProfiles();
        System.out.println("✓ Clustering Module Ready\n");

        // Initialize Association Rules Module
        System.out.println("Loading Association Rules Module...");
        associationMiner = new AssociationRuleMiner();
        associationMiner.loadData("association_rules.arff");
        // Very low thresholds to generate many rules with services
        associationMiner.setMinSupport(0.02); // 2%
        associationMiner.setMinConfidence(0.2); // 20% (lowered from 40%)
        associationMiner.runApriori();
        System.out.println("✓ Association Rules Module Ready\n");

        // Initialize Decision Tree Module
        System.out.println("Loading Decision Tree Module...");
        decisionTree = new DecisionTreeClassifier();
        decisionTree.loadData("decision_tree.arff");
        decisionTree.setClassAttribute();
        decisionTree.splitData();
        decisionTree.trainModel();
        System.out.println("✓ Decision Tree Module Ready\n");

        isInitialized = true;
        System.out.println("=== System Initialized Successfully ===\n");
    }

    /**
     * Identify customer type based on their profile
     * 
     * @param visitCount           Number of visits
     * @param totalSpent           Total amount spent
     * @param avgRating            Average rating
     * @param avgDaysBetweenVisits Average days between visits
     * @return Customer cluster profile
     */
    public ClusterProfile identifyCustomer(double visitCount, double totalSpent,
            double avgRating, double avgDaysBetweenVisits) throws Exception {
        checkInitialized();
        return clustering.classifyNewCustomer(visitCount, totalSpent, avgRating, avgDaysBetweenVisits);
    }

    /**
     * Get service recommendations based on association rules
     * 
     * @param selectedService The service to get recommendations for
     * @return Formatted string with service recommendations
     */
    public String getServiceRecommendations(String selectedService) throws Exception {
        checkInitialized();

        System.out.println("\n=== DEBUG: Getting recommendations for " + selectedService + " ===");

        // Debug: Print all rules
        associationMiner.debugPrintAllRules();

        List<com.spaclinic.datamining.association.AssociationRule> recommendations = associationMiner
                .getServiceRecommendations(selectedService);

        System.out.println("Filtered recommendations count: " + recommendations.size());

        if (recommendations.isEmpty()) {
            return "Không tìm thấy dịch vụ kèm theo nào cho " + selectedService + ".\n" +
                    "Hãy thử với dịch vụ khác hoặc điều chỉnh tham số Apriori.";
        }

        StringBuilder result = new StringBuilder();
        result.append("=== GỢI Ý DỊCH VỤ KÈM THEO ===\n\n");
        result.append("Dựa trên dịch vụ đã chọn: ").append(selectedService).append("\n\n");
        result.append("Các dịch vụ được gợi ý:\n\n");

        int count = 1;
        for (com.spaclinic.datamining.association.AssociationRule rule : recommendations) {
            // Extract the recommended service from conclusion
            String conclusion = rule.getConclusion();
            String recommendedService = extractServiceName(conclusion);

            if (recommendedService != null && !recommendedService.isEmpty()) {
                result.append(String.format("%d. %s\n", count, recommendedService));
                result.append(String.format("   Độ tin cậy: %.1f%%\n", rule.getConfidence() * 100));
                result.append(String.format("   Lift: %.2f\n", rule.getLift()));
                result.append(String.format("   Điều kiện: %s\n\n", rule.getPremise()));
                count++;
            }
        }

        return result.toString();
    }

    /**
     * Extract service name from rule conclusion
     */
    private String extractServiceName(String conclusion) {
        if (conclusion.contains("Service=")) {
            int startIdx = conclusion.indexOf("Service=") + 8;
            int endIdx = conclusion.indexOf(" ", startIdx);
            if (endIdx == -1) {
                endIdx = conclusion.length();
            }
            return conclusion.substring(startIdx, endIdx).trim();
        }
        return null;
    }

    /**
     * Get time slot recommendations for a customer booking
     * 
     * @param age         Customer age
     * @param gender      Customer gender
     * @param service     Service type
     * @param price       Service price
     * @param isReturning 1 if returning customer, 0 if new
     * @return List of recommended time slots
     */
    public List<TimeSlotRecommendation> getTimeSlotRecommendations(
            int age, String gender, String service, double price, int isReturning) throws Exception {
        checkInitialized();
        return decisionTree.recommendTimeSlots(age, gender, service, price, isReturning);
    }

    /**
     * Get all available time buckets
     */
    public String[] getAvailableTimeBuckets() {
        return new String[] { "AM_Peak", "Mid_Morning", "Lunch", "Mid_Afternoon", "PM_Peak", "Evening" };
    }

    /**
     * Get all available services (only those with data)
     */
    public String[] getAvailableServices() {
        // Only services with actual data in association_rules.arff
        return new String[] { "Massage", "Skincare", "BodyCare", "HairCare" };
    }

    /**
     * Get cluster profiles for display
     */
    public List<ClusterProfile> getClusterProfiles() {
        if (clustering != null) {
            return clustering.getClusterProfiles();
        }
        return null;
    }

    private void checkInitialized() throws Exception {
        if (!isInitialized) {
            throw new Exception("System not initialized. Call initialize() first.");
        }
    }

    public boolean isInitialized() {
        return isInitialized;
    }
}
