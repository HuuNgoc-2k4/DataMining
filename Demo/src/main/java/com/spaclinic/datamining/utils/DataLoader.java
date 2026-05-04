package com.spaclinic.datamining.utils;

import weka.core.Instances;
import weka.core.converters.ConverterUtils.DataSource;
import java.io.File;

/**
 * Utility class for loading data files in various formats
 */
public class DataLoader {
    
    /**
     * Load an ARFF file from the data directory
     * @param filename Name of the ARFF file (e.g., "association_rules.arff")
     * @return Instances object containing the loaded data
     * @throws Exception if file not found or data cannot be loaded
     */
    public static Instances loadARFF(String filename) throws Exception {
        String filepath = getDataPath(filename);
        
        File file = new File(filepath);
        if (!file.exists()) {
            throw new Exception("Data file not found: " + filepath);
        }
        
        DataSource source = new DataSource(filepath);
        Instances data = source.getDataSet();
        
        if (data == null || data.numInstances() == 0) {
            throw new Exception("No data loaded from file: " + filepath);
        }
        
        return data;
    }
    
    /**
     * Get the full path to a data file
     * @param filename Name of the data file
     * @return Full path to the data file
     */
    private static String getDataPath(String filename) {
        // Get the project root directory
        String projectRoot = System.getProperty("user.dir");
        return projectRoot + File.separator + "data" + File.separator + filename;
    }
    
    /**
     * Validate that all attributes in the dataset are nominal
     * @param data Dataset to validate
     * @return true if all attributes are nominal
     */
    public static boolean areAllAttributesNominal(Instances data) {
        for (int i = 0; i < data.numAttributes(); i++) {
            if (!data.attribute(i).isNominal() && !data.attribute(i).isString()) {
                return false;
            }
        }
        return true;
    }
    
    /**
     * Print basic information about a dataset
     * @param data Dataset to describe
     */
    public static void printDatasetInfo(Instances data) {
        System.out.println("Dataset: " + data.relationName());
        System.out.println("Instances: " + data.numInstances());
        System.out.println("Attributes: " + data.numAttributes());
        System.out.println();
    }
}
