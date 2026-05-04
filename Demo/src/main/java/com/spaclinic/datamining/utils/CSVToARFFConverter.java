package com.spaclinic.datamining.utils;

import java.io.*;
import java.util.*;

/**
 * CSV to ARFF Converter for Spa Clinic data
 * Converts the 3 CSV files from database views to Weka ARFF format
 */
public class CSVToARFFConverter {

    public static void main(String[] args) {
        try {
            System.out.println("=== CSV to ARFF Converter ===\n");

            // Convert all three files
            convertAssociationData();
            convertDecisionTreeData();
            convertClusteringData();

            System.out.println("\nConversion completed successfully!");
            System.out.println("ARFF files created in data/ directory");

        } catch (Exception e) {
            System.err.println("Error: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * Convert Association Rules CSV to ARFF
     * Input: v_Weka_Association.csv
     * Format: Gender,AgeGroup,Service,TimeBucket,DayOfWeek
     */
    private static void convertAssociationData() throws IOException {
        System.out.println("Converting v_Weka_Association.csv...");

        String inputFile = "csv/v_Weka_Association.csv";
        String outputFile = "data/association_rules.arff";

        // Read CSV
        List<String[]> records = readCSV(inputFile);

        // Create ARFF file
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            // Write ARFF header
            writer.println("@relation spa_association_rules");
            writer.println();
            writer.println("@attribute Gender {Male,Female}");
            writer.println("@attribute AgeGroup {Young,Adult,Senior}");
            writer.println("@attribute Service {Massage,Facial,Skincare,BodyCare,HairCare,Manicure,Pedicure}");
            writer.println("@attribute TimeBucket {AM_Peak,Mid_Morning,Lunch,Mid_Afternoon,PM_Peak,Evening}");
            writer.println("@attribute DayOfWeek {Monday,Tuesday,Wednesday,Thursday,Friday,Saturday,Sunday}");
            writer.println();
            writer.println("@data");

            // Write data
            for (String[] record : records) {
                if (record.length >= 5) {
                    String ageGroup = normalizeAgeGroup(record[1]);
                    String service = normalizeServiceName(record[2]);
                    String timeBucket = normalizeTimeBucket(record[3]);
                    writer.printf("%s,%s,%s,%s,%s%n",
                            record[0], ageGroup, service, timeBucket, record[4]);
                }
            }
        }

        System.out.println("  → Created: " + outputFile + " (" + records.size() + " records)");
    }

    /**
     * Convert Decision Tree CSV to ARFF
     * Input: v_Weka_DecisionTree.csv
     * Format: Age,Gender,Service,Price,TimeBucket,IsReturning,Satisfaction
     */
    private static void convertDecisionTreeData() throws IOException {
        System.out.println("Converting v_Weka_DecisionTree.csv...");

        String inputFile = "csv/v_Weka_DecisionTree.csv";
        String outputFile = "data/decision_tree.arff";

        // Read CSV
        List<String[]> records = readCSV(inputFile);

        // Create ARFF file
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            // Write ARFF header
            writer.println("@relation spa_decision_tree");
            writer.println();
            writer.println("@attribute Age numeric");
            writer.println("@attribute Gender {Male,Female}");
            writer.println("@attribute Service {Massage,Facial,Skincare,BodyCare,HairCare,Manicure,Pedicure}");
            writer.println("@attribute Price numeric");
            writer.println("@attribute TimeBucket {AM_Peak,Mid_Morning,Lunch,Mid_Afternoon,PM_Peak,Evening}");
            writer.println("@attribute IsReturning numeric");
            writer.println("@attribute Satisfaction {High,Medium,Low}");
            writer.println();
            writer.println("@data");

            // Write data
            for (String[] record : records) {
                if (record.length >= 7) {
                    String service = normalizeServiceName(record[2]);
                    String timeBucket = normalizeTimeBucket(record[4]);
                    String satisfaction = normalizeSatisfaction(record[6]);
                    writer.printf("%s,%s,%s,%s,%s,%s,%s%n",
                            record[0], record[1], service, record[3],
                            timeBucket, record[5], satisfaction);
                }
            }
        }

        System.out.println("  → Created: " + outputFile + " (" + records.size() + " records)");
    }

    /**
     * Convert Clustering CSV to ARFF
     * Input: v_Weka_Clustering.csv
     * Format: VisitCount,TotalSpent,AvgRating,AvgDaysBetweenVisits
     */
    private static void convertClusteringData() throws IOException {
        System.out.println("Converting v_Weka_Clustering.csv...");

        String inputFile = "csv/v_Weka_Clustering.csv";
        String outputFile = "data/clustering.arff";

        // Read CSV
        List<String[]> records = readCSV(inputFile);

        // Create ARFF file
        try (PrintWriter writer = new PrintWriter(new FileWriter(outputFile))) {
            // Write ARFF header
            writer.println("@relation spa_clustering");
            writer.println();
            writer.println("@attribute VisitCount numeric");
            writer.println("@attribute TotalSpent numeric");
            writer.println("@attribute AvgRating numeric");
            writer.println("@attribute AvgDaysBetweenVisits numeric");
            writer.println();
            writer.println("@data");

            // Write data
            for (String[] record : records) {
                if (record.length >= 4 && !record[0].trim().isEmpty()) {
                    writer.printf("%s,%s,%s,%s%n",
                            record[0], record[1], record[2], record[3]);
                }
            }
        }

        System.out.println("  → Created: " + outputFile + " (" + records.size() + " records)");
    }

    /**
     * Read CSV file and return list of records
     * Handles UTF-8 BOM characters properly
     */
    private static List<String[]> readCSV(String filename) throws IOException {
        List<String[]> records = new ArrayList<>();
        String projectRoot = System.getProperty("user.dir");
        String filepath = projectRoot + File.separator + filename;

        try (BufferedReader br = new BufferedReader(
                new InputStreamReader(new FileInputStream(filepath), "UTF-8"))) {
            String line;
            boolean firstLine = true;
            while ((line = br.readLine()) != null) {
                // Remove BOM if present on first line
                if (firstLine) {
                    line = line.replace("\uFEFF", ""); // Remove UTF-8 BOM
                    firstLine = false;
                }

                // Skip empty lines
                if (line.trim().isEmpty()) {
                    continue;
                }

                // Split by comma and trim each value
                String[] values = line.split(",");
                for (int i = 0; i < values.length; i++) {
                    values[i] = values[i].trim();
                }
                records.add(values);
            }
        }

        return records;
    }

    /**
     * Normalize service names to avoid duplicate labels in ARFF
     * Standardizes variations like "SkinCare", "Skincare", "Body Care", "BodyCare"
     */
    private static String normalizeServiceName(String service) {
        if (service == null)
            return service;

        String normalized = service.trim();

        // Standardize to consistent naming (use camelCase, no spaces)
        if (normalized.equalsIgnoreCase("SkinCare") || normalized.equalsIgnoreCase("Skin Care")) {
            return "Skincare";
        } else if (normalized.equalsIgnoreCase("BodyCare") || normalized.equalsIgnoreCase("Body Care")) {
            return "BodyCare";
        } else if (normalized.equalsIgnoreCase("HairCare") || normalized.equalsIgnoreCase("Hair Care")
                || normalized.equalsIgnoreCase("HairRemoval")
                || normalized.equalsIgnoreCase("Hair Removal")) {
            return "HairCare";
        }

        return normalized;
    }

    /**
     * Normalize TimeBucket names to simplified underscore format
     */
    private static String normalizeTimeBucket(String timeBucket) {
        if (timeBucket == null)
            return timeBucket;

        String normalized = timeBucket.trim();

        // Convert long format to short underscore format
        if (normalized.contains("AM Peak") || normalized.contains("7:00 AM")) {
            return "AM_Peak";
        } else if (normalized.contains("Mid Morning") || normalized.contains("9:00 AM")) {
            return "Mid_Morning";
        } else if (normalized.contains("Lunch") || normalized.contains("12:00 PM")) {
            return "Lunch";
        } else if (normalized.contains("Mid Afternoon") || normalized.contains("14:00 PM")) {
            return "Mid_Afternoon";
        } else if (normalized.contains("PM Peak") || normalized.contains("16:00 PM")) {
            return "PM_Peak";
        } else if (normalized.contains("Evening") || normalized.contains("18:00 PM")) {
            return "Evening";
        }

        return normalized;
    }

    /**
     * Normalize AgeGroup to remove special characters
     * Converts "Young (18-25)" -> "Young", etc.
     */
    private static String normalizeAgeGroup(String ageGroup) {
        if (ageGroup == null)
            return ageGroup;

        String normalized = ageGroup.trim();

        // Remove parentheses and content within them
        if (normalized.contains("Young")) {
            return "Young";
        } else if (normalized.contains("Adult")) {
            return "Adult";
        } else if (normalized.contains("Senior")) {
            return "Senior";
        }

        return normalized;
    }

    /**
     * Normalize Satisfaction levels to simple format
     * Converts "High_Satisfaction" -> "High", etc.
     */
    private static String normalizeSatisfaction(String satisfaction) {
        if (satisfaction == null)
            return satisfaction;

        String normalized = satisfaction.trim();

        // Simplify satisfaction levels
        if (normalized.contains("High")) {
            return "High";
        } else if (normalized.contains("Medium")) {
            return "Medium";
        } else if (normalized.contains("Low")) {
            return "Low";
        }

        return normalized;
    }
}
