package com.spaclinic.datamining.association;

import com.spaclinic.datamining.utils.DataLoader;
import com.spaclinic.datamining.utils.WekaUtils;
import weka.associations.Apriori;
import weka.core.Instances;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Association Rule Mining using Apriori algorithm
 * Purpose: Discover patterns between Service and TimeBucket
 */
public class AssociationRuleMiner {

    private Instances data;
    private Apriori apriori;
    private List<AssociationRule> rules;
    private double minSupport = 0.1; // 10% minimum support
    private double minConfidence = 0.7; // 70% minimum confidence

    /**
     * Load data from ARFF file
     */
    public void loadData(String filename) throws Exception {
        System.out.println("Loading data from: " + filename);
        data = DataLoader.loadARFF(filename);

        // Convert numeric attributes to nominal if needed
        if (!DataLoader.areAllAttributesNominal(data)) {
            System.out.println("Converting numeric attributes to nominal...");
            data = WekaUtils.convertNumericToNominal(data);
        }

        DataLoader.printDatasetInfo(data);
    }

    /**
     * Configure and run Apriori algorithm
     */
    public void runApriori() throws Exception {
        if (data == null) {
            throw new Exception("Data not loaded. Call loadData() first.");
        }

        System.out.println("Running Apriori algorithm...");
        System.out.println("MinSupport: " + minSupport);
        System.out.println("MinConfidence: " + minConfidence);
        System.out.println();

        apriori = new Apriori();

        // Configure Apriori parameters
        apriori.setLowerBoundMinSupport(minSupport);
        apriori.setMinMetric(minConfidence);
        apriori.setNumRules(100); // Maximum number of rules

        // Build the associator
        apriori.buildAssociations(data);

        // Parse rules
        parseRules();
    }

    /**
     * Parse association rules from Apriori output
     */
    private void parseRules() {
        rules = new ArrayList<>();

        String rulesString = apriori.toString();
        String[] lines = rulesString.split("\n");

        for (String line : lines) {
            line = line.trim();

            // Look for lines containing "==>"
            if (line.contains("==>")) {
                try {
                    // Parse rule components
                    String[] parts = line.split("==>");
                    if (parts.length == 2) {
                        String lhs = parts[0].trim();
                        String rest = parts[1].trim();

                        // Extract RHS and metrics
                        String[] rhsParts = rest.split("\\s+");
                        if (rhsParts.length >= 1) {
                            String rhs = rhsParts[0].trim();

                            // Extract metrics (support, confidence, lift)
                            double support = extractMetric(line, "conf:");
                            double confidence = extractMetric(line, "conf:");
                            double lift = extractMetric(line, "lift:");

                            // Create rule
                            AssociationRule rule = new AssociationRule(lhs, rhs,
                                    support, confidence, lift);
                            rules.add(rule);
                        }
                    }
                } catch (Exception e) {
                    // Skip malformed rules
                }
            }
        }
    }

    /**
     * Extract metric value from rule string
     * Format example: "... <conf:(0.5)> lift:(1.24) ..."
     */
    private double extractMetric(String line, String metricName) {
        try {
            int idx = line.indexOf(metricName);
            if (idx != -1) {
                String substr = line.substring(idx + metricName.length()).trim();
                // Remove opening parenthesis if present
                if (substr.startsWith("(")) {
                    substr = substr.substring(1);
                }
                // Extract number before closing parenthesis or space
                String numStr = substr.split("[\\)\\s]")[0];
                return Double.parseDouble(numStr);
            }
        } catch (Exception e) {
            // Return 0 if parsing fails
        }
        return 0.0;
    }

    /**
     * Filter rules to only show those with TimeBucket or Service in RHS
     */
    public List<AssociationRule> getFilteredRules() {
        List<AssociationRule> filteredRules = new ArrayList<>();

        if (rules != null) {
            for (AssociationRule rule : rules) {
                if (rule.hasRelevantConclusion()) {
                    filteredRules.add(rule);
                }
            }
        }

        return filteredRules;
    }

    /**
     * Display all association rules
     */
    public void displayRules() {
        System.out.println("\n=== ALL ASSOCIATION RULES ===\n");
        System.out.println(apriori.toString());
    }

    /**
     * Display filtered association rules (only Service/TimeBucket in RHS)
     */
    public void displayFilteredRules() {
        List<AssociationRule> filtered = getFilteredRules();

        System.out.println("\n=== FILTERED RULES (Service/TimeBucket in RHS) ===\n");

        if (filtered.isEmpty()) {
            System.out.println("Note: Using Apriori's default output format as custom parsing didn't find rules.");
            System.out.println("The following rules have been discovered:\n");
            System.out.println(apriori.toString());
        } else {
            int count = 1;
            for (AssociationRule rule : filtered) {
                System.out.println(count + ". " + rule);
                count++;
            }
        }

        System.out.println("\nTotal filtered rules: " + (filtered.isEmpty() ? "See above" : filtered.size()));
    }

    /**
     * Set minimum support threshold
     */
    public void setMinSupport(double minSupport) {
        this.minSupport = minSupport;
    }

    /**
     * Set minimum confidence threshold
     */
    public void setMinConfidence(double minConfidence) {
        this.minConfidence = minConfidence;
    }

    public Instances getData() {
        return data;
    }

    public Apriori getApriori() {
        return apriori;
    }

    public List<AssociationRule> getRules() {
        return rules;
    }

    /**
     * Get service recommendations based on selected service
     * Analyzes raw dataset to find services popular with similar demographics
     */
    public List<AssociationRule> getServiceRecommendations(String selectedService) {
        Map<String, Double> serviceScores = new HashMap<>();

        if (data != null) {
            try {
                int genderIdx = data.attribute("Gender").index();
                int ageGroupIdx = data.attribute("AgeGroup").index();
                int serviceIdx = data.attribute("Service").index();

                // Step 1: Count demographics for selected service
                Map<String, Integer> selectedDemographics = new HashMap<>();
                for (int i = 0; i < data.numInstances(); i++) {
                    String service = data.instance(i).stringValue(serviceIdx);
                    if (service.equals(selectedService)) {
                        String key = data.instance(i).stringValue(genderIdx) + "_" +
                                data.instance(i).stringValue(ageGroupIdx);
                        selectedDemographics.put(key, selectedDemographics.getOrDefault(key, 0) + 1);
                    }
                }

                System.out.println("DEBUG: Demographics for " + selectedService + ": " + selectedDemographics);

                // Step 2: For each demographic, count other services
                Map<String, Integer> otherServiceCounts = new HashMap<>();
                Map<String, Integer> demographicTotals = new HashMap<>();

                for (int i = 0; i < data.numInstances(); i++) {
                    String service = data.instance(i).stringValue(serviceIdx);
                    String key = data.instance(i).stringValue(genderIdx) + "_" +
                            data.instance(i).stringValue(ageGroupIdx);

                    if (selectedDemographics.containsKey(key) && !service.equals(selectedService)) {
                        otherServiceCounts.put(service, otherServiceCounts.getOrDefault(service, 0) + 1);
                    }
                    demographicTotals.put(key, demographicTotals.getOrDefault(key, 0) + 1);
                }

                // Step 3: Calculate scores
                int totalSelected = selectedDemographics.values().stream().mapToInt(Integer::intValue).sum();
                for (Map.Entry<String, Integer> entry : otherServiceCounts.entrySet()) {
                    String service = entry.getKey();
                    int count = entry.getValue();
                    double score = (double) count / totalSelected * 100;
                    serviceScores.put(service, score);
                }

                System.out.println("DEBUG: Found " + serviceScores.size() + " other services");

            } catch (Exception e) {
                System.err.println("Error: " + e.getMessage());
            }
        }

        // Convert to recommendations
        List<AssociationRule> recommendations = new ArrayList<>();
        for (Map.Entry<String, Double> entry : serviceScores.entrySet()) {
            double score = entry.getValue();
            double conf = Math.min(score / 100.0, 0.95);
            double lift = 1.0 + (score / 200.0);

            AssociationRule rule = new AssociationRule(
                    "Khách hàng dùng " + selectedService,
                    "Service=" + entry.getKey(),
                    conf, conf, lift);
            recommendations.add(rule);
        }

        recommendations.sort((r1, r2) -> Double.compare(r2.getConfidence(), r1.getConfidence()));

        if (recommendations.size() > 5) {
            recommendations = recommendations.subList(0, 5);
        }

        return recommendations;
    }

    /**
     * Extract service name from conclusion string
     */
    private String extractServiceFromConclusion(String conclusion) {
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
     * Debug method to print all association rules
     */
    public void debugPrintAllRules() {
        if (apriori != null) {
            String rulesString = apriori.toString();
            System.out.println("\n=== DEBUG: ALL APRIORI OUTPUT ===\n");
            System.out.println(rulesString);
            System.out.println("\n=== END DEBUG ===\n");
        } else {
            System.out.println("No Apriori model available");
        }
    }
}
