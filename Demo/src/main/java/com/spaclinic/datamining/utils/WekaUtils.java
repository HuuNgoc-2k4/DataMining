package com.spaclinic.datamining.utils;

import weka.core.Instances;
import weka.filters.Filter;
import weka.filters.unsupervised.attribute.NumericToNominal;

/**
 * Common Weka utilities for data transformations
 */
public class WekaUtils {

    /**
     * Convert all numeric attributes to nominal
     * 
     * @param data Dataset to convert
     * @return New dataset with all numeric attributes converted to nominal
     * @throws Exception if conversion fails
     */
    public static Instances convertNumericToNominal(Instances data) throws Exception {
        NumericToNominal filter = new NumericToNominal();
        filter.setInputFormat(data);

        // Set all numeric attributes
        String indices = "first-last";
        filter.setAttributeIndices(indices);

        return Filter.useFilter(data, filter);
    }

    /**
     * Print a separator line for console output
     */
    public static void printSeparator() {
        System.out.println("================================================================================");
    }

    /**
     * Print a section header
     * 
     * @param title Title of the section
     */
    public static void printHeader(String title) {
        System.out.println();
        printSeparator();
        System.out.println("  " + title);
        printSeparator();
        System.out.println();
    }
}
