package com.spaclinic.datamining.classification;

import com.spaclinic.datamining.utils.DataLoader;
import weka.classifiers.Evaluation;
import weka.classifiers.trees.J48;
import weka.core.Attribute;
import weka.core.DenseInstance;
import weka.core.Instance;
import weka.core.Instances;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Decision Tree Classifier using J48 algorithm
 * Purpose: Predict customer satisfaction and recommend optimal time slots
 */
public class DecisionTreeClassifier {

    private Instances data;
    private Instances trainData;
    private Instances testData;
    private J48 tree;
    private Evaluation evaluation;

    /**
     * Load data from ARFF file
     */
    public void loadData(String filename) throws Exception {
        System.out.println("Loading data from: " + filename);
        data = DataLoader.loadARFF(filename);
        DataLoader.printDatasetInfo(data);
    }

    /**
     * Set the class attribute (last column - Satisfaction)
     */
    public void setClassAttribute() {
        if (data != null) {
            data.setClassIndex(data.numAttributes() - 1);
            System.out.println("Class attribute set to: " + data.classAttribute().name());
            System.out.println("Class values: " + getClassValues());
            System.out.println();
        }
    }

    /**
     * Get possible class values
     */
    private String getClassValues() {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < data.classAttribute().numValues(); i++) {
            if (i > 0)
                sb.append(", ");
            sb.append(data.classAttribute().value(i));
        }
        return sb.toString();
    }

    /**
     * Split data into training (80%) and testing (20%) sets
     */
    public void splitData() throws Exception {
        if (data == null) {
            throw new Exception("Data not loaded. Call loadData() first.");
        }

        // Randomize data
        data.randomize(new Random(42));

        // Calculate split point (80% train, 20% test)
        int trainSize = (int) Math.round(data.numInstances() * 0.8);
        int testSize = data.numInstances() - trainSize;

        trainData = new Instances(data, 0, trainSize);
        testData = new Instances(data, trainSize, testSize);

        System.out.println("Data split:");
        System.out.println("  Training set: " + trainData.numInstances() + " instances (80%)");
        System.out.println("  Test set: " + testData.numInstances() + " instances (20%)");
        System.out.println();
    }

    /**
     * Train the J48 decision tree model
     */
    public void trainModel() throws Exception {
        if (trainData == null) {
            throw new Exception("Data not split. Call splitData() first.");
        }

        System.out.println("Training J48 Decision Tree...");

        tree = new J48();
        // Disable pruning to create a more complex tree
        tree.setUnpruned(true); // Changed from false - no pruning for full tree
        tree.setMinNumObj(1); // Reduced from 2 - allow smaller splits

        tree.buildClassifier(trainData);

        System.out.println("Model trained successfully!");
        System.out.println();
    }

    /**
     * Evaluate the model on test data
     */
    public void evaluateModel() throws Exception {
        if (tree == null) {
            throw new Exception("Model not trained. Call trainModel() first.");
        }

        System.out.println("Evaluating model on test set...");

        evaluation = new Evaluation(trainData);
        evaluation.evaluateModel(tree, testData);

        System.out.println(evaluation.toSummaryString("\n=== Evaluation Results ===\n", false));
        System.out.println("Accuracy: " + String.format("%.2f%%", evaluation.pctCorrect()));
        System.out.println("\nConfusion Matrix:");
        System.out.println(evaluation.toMatrixString());
        System.out.println("\nDetailed Statistics:");
        System.out.println(evaluation.toClassDetailsString());
    }

    /**
     * Display the decision tree structure
     */
    public void displayTree() {
        if (tree != null) {
            System.out.println("\n=== Decision Tree Structure ===\n");
            System.out.println(tree.toString());
        }
    }

    /**
     * Predict satisfaction for a single instance
     */
    public TimeSlotRecommendation predict(Instance instance) throws Exception {
        if (tree == null) {
            throw new Exception("Model not trained. Call trainModel() first.");
        }

        // Get prediction
        double prediction = tree.classifyInstance(instance);
        String predictedClass = instance.classAttribute().value((int) prediction);

        // Get confidence
        double[] distribution = tree.distributionForInstance(instance);
        double confidence = distribution[(int) prediction];

        // Get time bucket value
        int timeBucketIndex = instance.dataset().attribute("TimeBucket").index();
        String timeBucket = instance.stringValue(timeBucketIndex);

        return new TimeSlotRecommendation(timeBucket, predictedClass, confidence);
    }

    /**
     * Recommend time slots for a customer
     * Loops through all time buckets and returns those predicted as 'High'
     * satisfaction
     * 
     * @param age         Customer age
     * @param gender      Customer gender
     * @param service     Service type
     * @param price       Price
     * @param isReturning Whether customer is returning (1 or 0)
     * @return List of recommended time slots (only High satisfaction)
     */
    public List<TimeSlotRecommendation> recommendTimeSlots(
            int age, String gender, String service, double price, int isReturning) throws Exception {

        if (tree == null) {
            throw new Exception("Model not trained. Call trainModel() first.");
        }

        List<TimeSlotRecommendation> allRecommendations = new ArrayList<>();

        // Get possible time buckets from data
        Attribute timeBucketAttr = data.attribute("TimeBucket");

        // Loop through all time buckets
        for (int i = 0; i < timeBucketAttr.numValues(); i++) {
            String timeBucket = timeBucketAttr.value(i);

            // Create instance for this time bucket
            Instance instance = createInstance(age, gender, service, price, timeBucket, isReturning);

            // Predict satisfaction
            TimeSlotRecommendation recommendation = predict(instance);
            allRecommendations.add(recommendation);
        }

        // Filter to only return High satisfaction time slots
        return TimeSlotRecommendation.filterHighSatisfaction(allRecommendations);
    }

    /**
     * Create an instance with given attributes
     * Attributes: Age, Gender, Service, Price, TimeBucket, IsReturning,
     * Satisfaction
     */
    private Instance createInstance(int age, String gender, String service,
            double price, String timeBucket, int isReturning) {
        // Create instance with same structure as training data
        Instance instance = new DenseInstance(data.numAttributes());
        instance.setDataset(data);

        // Set attribute values in the correct order
        instance.setValue(data.attribute("Age"), age);
        instance.setValue(data.attribute("Gender"), gender);
        instance.setValue(data.attribute("Service"), service);
        instance.setValue(data.attribute("Price"), price);
        instance.setValue(data.attribute("TimeBucket"), timeBucket);
        instance.setValue(data.attribute("IsReturning"), isReturning);

        // Class value (Satisfaction) will be set by prediction

        return instance;
    }

    public Instances getData() {
        return data;
    }

    public J48 getTree() {
        return tree;
    }

    public Evaluation getEvaluation() {
        return evaluation;
    }
}
