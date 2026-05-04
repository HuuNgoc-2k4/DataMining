package com.spaclinic.datamining;

import com.spaclinic.datamining.association.AssociationRuleMiner;
import com.spaclinic.datamining.classification.DecisionTreeClassifier;
import com.spaclinic.datamining.classification.TimeSlotRecommendation;
import com.spaclinic.datamining.clustering.ClusterProfile;
import com.spaclinic.datamining.clustering.CustomerClustering;
import com.spaclinic.datamining.utils.WekaUtils;
import java.util.List;

/**
 * Main application demonstrating all three data mining modules
 * for Spa Clinic business intelligence
 */
public class SpaClinicDataMining {

    public static void main(String[] args) {
        try {
            System.out.println("╔══════════════════════════════════════════════════════════════════════════╗");
            System.out.println("║         SPA CLINIC DATA MINING - BUSINESS INTELLIGENCE SYSTEM           ║");
            System.out.println("╚══════════════════════════════════════════════════════════════════════════╝");
            System.out.println();

            // Module 1: Association Rule Mining
            demonstrateAssociationRules();

            // Module 2: Decision Tree Classification
            demonstrateDecisionTree();

            // Module 3: Customer Clustering
            demonstrateClustering();

            System.out.println("\n╔══════════════════════════════════════════════════════════════════════════╗");
            System.out.println("║                    ALL MODULES COMPLETED SUCCESSFULLY                    ║");
            System.out.println("╚══════════════════════════════════════════════════════════════════════════╝");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Demonstrate Module 1: Association Rule Mining with Apriori
     */
    private static void demonstrateAssociationRules() throws Exception {
        WekaUtils.printHeader("MODULE 1: ASSOCIATION RULE MINING (Apriori)");

        AssociationRuleMiner miner = new AssociationRuleMiner();

        // Task 1: Load data
        miner.loadData("association_rules.arff");

        // Task 2: Data is already in nominal format (checked in loadData)

        // Task 3 & 4: Configure and run Apriori with filtering
        miner.setMinSupport(0.1); // 10% minimum support
        miner.setMinConfidence(0.7); // 70% minimum confidence
        miner.runApriori();

        // Display filtered rules (only Service/TimeBucket in RHS)
        miner.displayFilteredRules();

        System.out.println("\n✓ Association rules discovered successfully!");
        System.out.println("✓ Rules show patterns like: IF Service=X THEN Time=Y");
    }

    /**
     * Demonstrate Module 2: Decision Tree Classification with J48
     */
    private static void demonstrateDecisionTree() throws Exception {
        WekaUtils.printHeader("MODULE 2: DECISION TREE CLASSIFICATION (J48)");

        DecisionTreeClassifier classifier = new DecisionTreeClassifier();

        // Task 1: Load data
        classifier.loadData("decision_tree.arff");

        // Task 2: Set class attribute (Satisfaction)
        classifier.setClassAttribute();

        // Task 3: Split and train model (80/20)
        classifier.splitData();
        classifier.trainModel();
        classifier.evaluateModel();

        // Show decision tree
        classifier.displayTree();

        // Task 4: Demonstrate prediction function
        System.out.println("\n=== TIME SLOT RECOMMENDATION DEMO ===\n");

        // Example: Female customer, age 35, wants Massage service
        System.out.println("Customer Profile:");
        System.out.println("  Age: 35");
        System.out.println("  Gender: Female");
        System.out.println("  Service: Massage");
        System.out.println("  Price: 650000.00 VND");
        System.out.println("  Returning Customer: Yes");
        System.out.println();

        List<TimeSlotRecommendation> recommendations = classifier.recommendTimeSlots(
                35, "Female", "Massage", 650000.00, 1);

        System.out.println("Recommended Time Slots (High Satisfaction Predicted):");
        if (recommendations.isEmpty()) {
            System.out.println("  No time slots predicted to give High satisfaction for this combination.");
        } else {
            for (TimeSlotRecommendation rec : recommendations) {
                System.out.println("  ✓ " + rec);
            }
        }

        System.out.println("\n✓ Decision tree trained and tested successfully!");
        System.out.println("✓ Time slot recommendation system operational!");
    }

    /**
     * Demonstrate Module 3: Customer Clustering with SimpleKMeans
     */
    private static void demonstrateClustering() throws Exception {
        WekaUtils.printHeader("MODULE 3: CUSTOMER CLUSTERING (SimpleKMeans)");

        CustomerClustering clustering = new CustomerClustering();

        // Task 1: Load data
        clustering.loadData("clustering.arff");

        // Task 2: Normalize data
        clustering.normalizeData();

        // Task 3: Run SimpleKMeans with k=3
        clustering.setNumClusters(3);
        clustering.runKMeans();

        // Task 4: Build and display cluster profiles
        clustering.buildClusterProfiles();
        clustering.displayClusters();

        // Demonstrate new customer classification
        System.out.println("=== NEW CUSTOMER CLASSIFICATION DEMO ===\n");

        // Example 1: VIP customer profile
        System.out.println("New Customer #1:");
        System.out.println("  Visit Count: 50");
        System.out.println("  Total Spent: 9,000,000 VND");
        System.out.println("  Avg Rating: 4.5");
        System.out.println("  Avg Days Between Visits: 3");

        ClusterProfile cluster1 = clustering.classifyNewCustomer(
                50, 9000000, 4.5, 3);
        System.out.println("  → Classified as: " + cluster1.getClusterName());
        System.out.println();

        // Example 2: Occasional customer profile
        System.out.println("New Customer #2:");
        System.out.println("  Visit Count: 2");
        System.out.println("  Total Spent: 300,000 VND");
        System.out.println("  Avg Rating: 4.0");
        System.out.println("  Avg Days Between Visits: 60");

        ClusterProfile cluster2 = clustering.classifyNewCustomer(
                2, 300000, 4.0, 60);
        System.out.println("  → Classified as: " + cluster2.getClusterName());
        System.out.println();

        // Example 3: Regular customer profile
        System.out.println("New Customer #3:");
        System.out.println("  Visit Count: 25");
        System.out.println("  Total Spent: 4,500,000 VND");
        System.out.println("  Avg Rating: 4.7");
        System.out.println("  Avg Days Between Visits: 12");

        ClusterProfile cluster3 = clustering.classifyNewCustomer(
                25, 4500000, 4.7, 12);
        System.out.println("  → Classified as: " + cluster3.getClusterName());
        System.out.println();

        System.out.println("✓ Customer segmentation completed!");
        System.out.println("✓ New customer classification system operational!");
        System.out.println("\nBusiness Application:");
        System.out.println("  - VIP Customers: Offer premium packages, priority booking, exclusive discounts");
        System.out.println("  - Regular Customers: Maintain engagement with loyalty rewards");
        System.out.println("  - Occasional Customers: Send re-engagement campaigns, special offers");
    }
}
