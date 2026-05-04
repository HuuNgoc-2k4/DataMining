package com.spaclinic.datamining.clustering;

import com.spaclinic.datamining.utils.DataLoader;
import weka.clusterers.SimpleKMeans;
import weka.core.Instance;
import weka.core.Instances;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.Normalize;
import java.util.ArrayList;
import java.util.List;

/**
 * Customer Clustering using SimpleKMeans algorithm
 * Purpose: Segment customers into VIP, Regular, and Occasional groups
 */
public class CustomerClustering {

    private Instances originalData;
    private Instances normalizedData;
    private SimpleKMeans kmeans;
    private List<ClusterProfile> clusterProfiles;
    private int numClusters = 3; // VIP, Regular, Occasional

    /**
     * Load data from ARFF file
     */
    public void loadData(String filename) throws Exception {
        System.out.println("Loading data from: " + filename);
        originalData = DataLoader.loadARFF(filename);
        DataLoader.printDatasetInfo(originalData);
    }

    /**
     * Normalize data using Weka's Normalize filter
     * Scales all numeric attributes to [0,1] range
     */
    public void normalizeData() throws Exception {
        if (originalData == null) {
            throw new Exception("Data not loaded. Call loadData() first.");
        }

        System.out.println("Normalizing data to [0,1] range...");

        // Normalize all attributes (no CustomerID to remove)
        Normalize normalizeFilter = new Normalize();
        normalizeFilter.setInputFormat(originalData);
        normalizedData = Filter.useFilter(originalData, normalizeFilter);

        System.out.println("Data normalized successfully.");
        System.out.println("Attributes: " + normalizedData.numAttributes());
        System.out.println();
    }

    /**
     * Run SimpleKMeans clustering algorithm
     */
    public void runKMeans() throws Exception {
        if (normalizedData == null) {
            throw new Exception("Data not normalized. Call normalizeData() first.");
        }

        System.out.println("Running SimpleKMeans with k=" + numClusters + "...");

        kmeans = new SimpleKMeans();
        kmeans.setNumClusters(numClusters);
        kmeans.setSeed(42); // For reproducibility
        kmeans.setPreserveInstancesOrder(true);
        kmeans.setDistanceFunction(
                new weka.core.EuclideanDistance(normalizedData));

        kmeans.buildClusterer(normalizedData);

        System.out.println("Clustering completed!");
        System.out.println();
    }

    /**
     * Build cluster profiles by analyzing cluster centroids and member
     * characteristics
     */
    public void buildClusterProfiles() throws Exception {
        if (kmeans == null) {
            throw new Exception("KMeans not run. Call runKMeans() first.");
        }

        clusterProfiles = new ArrayList<>();

        // Get cluster assignments
        int[] assignments = new int[normalizedData.numInstances()];
        for (int i = 0; i < normalizedData.numInstances(); i++) {
            assignments[i] = kmeans.clusterInstance(normalizedData.instance(i));
        }

        // Calculate statistics for each cluster using ORIGINAL (non-normalized) data
        for (int clusterNum = 0; clusterNum < numClusters; clusterNum++) {
            ClusterProfile profile = new ClusterProfile(clusterNum, "Cluster " + clusterNum);

            double sumTotalSpent = 0;
            double sumVisitCount = 0;
            double sumBookingValue = 0;
            double sumDaysSince = 0;
            int count = 0;

            // Sum values for instances in this cluster
            for (int i = 0; i < assignments.length; i++) {
                if (assignments[i] == clusterNum) {
                    Instance orig = originalData.instance(i);
                    sumVisitCount += orig.value(0); // VisitCount
                    sumTotalSpent += orig.value(1); // TotalSpent
                    sumBookingValue += orig.value(2); // AvgRating (used as AvgBookingValue)
                    sumDaysSince += orig.value(3); // AvgDaysBetweenVisits
                    count++;
                }
            }

            // Calculate averages
            profile.setCustomerCount(count);
            if (count > 0) {
                profile.setAvgVisitCount(sumVisitCount / count);
                profile.setAvgTotalSpent(sumTotalSpent / count);
                profile.setAvgBookingValue(sumBookingValue / count);
                profile.setAvgDaysSinceLastVisit(sumDaysSince / count);
            }

            clusterProfiles.add(profile);
        }

        // Assign meaningful names based on characteristics
        assignClusterNames();
    }

    /**
     * Assign meaningful names to clusters based on their characteristics
     */
    private void assignClusterNames() {
        // Find cluster with highest avg total spent and visit count -> VIP
        // Find cluster with lowest avg total spent and visit count -> Occasional
        // Middle one -> Regular

        ClusterProfile highest = clusterProfiles.get(0);
        ClusterProfile lowest = clusterProfiles.get(0);

        for (ClusterProfile profile : clusterProfiles) {
            double score = profile.getAvgTotalSpent() + (profile.getAvgVisitCount() * 100000);
            double highestScore = highest.getAvgTotalSpent() + (highest.getAvgVisitCount() * 100000);
            double lowestScore = lowest.getAvgTotalSpent() + (lowest.getAvgVisitCount() * 100000);

            if (score > highestScore) {
                highest = profile;
            }
            if (score < lowestScore) {
                lowest = profile;
            }
        }

        highest.setClusterName("VIP Customers (High Spend, Frequent Visits)");
        lowest.setClusterName("Occasional Customers (Low Spend, Infrequent Visits)");

        // Find the middle one
        for (ClusterProfile profile : clusterProfiles) {
            if (profile != highest && profile != lowest) {
                profile.setClusterName("Regular Customers (Medium Spend, Moderate Visits)");
            }
        }
    }

    /**
     * Classify a new customer into a cluster
     * 
     * @param visitCount           Number of visits
     * @param totalSpent           Total amount spent by customer
     * @param avgRating            Average rating
     * @param avgDaysBetweenVisits Average days between visits
     * @return Cluster profile the customer belongs to
     */
    public ClusterProfile classifyNewCustomer(double visitCount, double totalSpent,
            double avgRating, double avgDaysBetweenVisits)
            throws Exception {

        if (kmeans == null) {
            throw new Exception("KMeans not run. Call runKMeans() first.");
        }

        // Create instance with normalized values
        Instance newInstance = (Instance) normalizedData.instance(0).copy();
        newInstance.setDataset(normalizedData);

        // We need to manually normalize the new values
        // Get min and max from original data for normalization
        double[] minValues = new double[4];
        double[] maxValues = new double[4];

        for (int attr = 0; attr < 4; attr++) { // Attributes at indices 0-3
            minValues[attr] = Double.MAX_VALUE;
            maxValues[attr] = Double.MIN_VALUE;

            for (int i = 0; i < originalData.numInstances(); i++) {
                double val = originalData.instance(i).value(attr);
                minValues[attr] = Math.min(minValues[attr], val);
                maxValues[attr] = Math.max(maxValues[attr], val);
            }
        }

        // Normalize new values (order: visitCount, totalSpent, avgRating,
        // avgDaysBetweenVisits)
        double[] newValues = { visitCount, totalSpent, avgRating, avgDaysBetweenVisits };
        for (int i = 0; i < 4; i++) {
            double normalized = (newValues[i] - minValues[i]) / (maxValues[i] - minValues[i]);
            newInstance.setValue(i, normalized);
        }

        // Classify
        int clusterNum = kmeans.clusterInstance(newInstance);

        return clusterProfiles.get(clusterNum);
    }

    /**
     * Display cluster statistics and profiles
     */
    public void displayClusters() {
        if (clusterProfiles == null || clusterProfiles.isEmpty()) {
            System.out.println("No cluster profiles available.");
            return;
        }

        System.out.println("\n=== CLUSTER PROFILES ===\n");

        for (ClusterProfile profile : clusterProfiles) {
            System.out.println(profile);
            System.out.println();
        }

        System.out.println("Total customers clustered: " + originalData.numInstances());
    }

    /**
     * Get cluster centroids
     */
    public void displayCentroids() throws Exception {
        if (kmeans == null) {
            throw new Exception("KMeans not run. Call runKMeans() first.");
        }

        System.out.println("\n=== CLUSTER CENTROIDS (Normalized) ===\n");
        System.out.println(kmeans.toString());
    }

    /**
     * Set number of clusters
     */
    public void setNumClusters(int numClusters) {
        this.numClusters = numClusters;
    }

    public Instances getOriginalData() {
        return originalData;
    }

    public Instances getNormalizedData() {
        return normalizedData;
    }

    public List<ClusterProfile> getClusterProfiles() {
        return clusterProfiles;
    }
}
