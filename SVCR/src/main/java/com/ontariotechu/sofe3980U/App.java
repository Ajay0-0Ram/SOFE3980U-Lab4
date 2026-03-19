package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Continuous Regression
 */
public class App 
{
    public static void main(String[] args)
    {
        String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};

        float bestMSE = Float.MAX_VALUE;
        float bestMAE = Float.MAX_VALUE;
        float bestMARE = Float.MAX_VALUE;

        String bestMSEModel = "";
        String bestMAEModel = "";
        String bestMAREModel = "";

        for (String file : files) {
            Metrics metrics = evaluateModel(file);

            if (metrics == null) {
                continue;
            }

            System.out.println("for " + file);
            System.out.println("\tMSE = " + metrics.mse);
            System.out.println("\tMAE = " + metrics.mae);
            System.out.println("\tMARE = " + metrics.mare);

            if (metrics.mse < bestMSE) {
                bestMSE = metrics.mse;
                bestMSEModel = file;
            }

            if (metrics.mae < bestMAE) {
                bestMAE = metrics.mae;
                bestMAEModel = file;
            }

            if (metrics.mare < bestMARE) {
                bestMARE = metrics.mare;
                bestMAREModel = file;
            }
        }

        System.out.println("According to MSE, The best model is " + bestMSEModel);
        System.out.println("According to MAE, The best model is " + bestMAEModel);
        System.out.println("According to MARE, The best model is " + bestMAREModel);
    }

    public static Metrics evaluateModel(String filePath) {
        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        } catch (Exception e) {
            System.out.println("Error reading the CSV file: " + filePath);
            return null;
        }

        float sumSquaredError = 0;
        float sumAbsoluteError = 0;
        float sumAbsoluteRelativeError = 0;
        float epsilon = 0.000001f;

        int n = allData.size();

        for (String[] row : allData) {
            float y_true = Float.parseFloat(row[0]);
            float y_predicted = Float.parseFloat(row[1]);

            float error = y_true - y_predicted;

            sumSquaredError += error * error;
            sumAbsoluteError += Math.abs(error);
            sumAbsoluteRelativeError += Math.abs(error) / (Math.abs(y_true) + epsilon);
        }

        Metrics metrics = new Metrics();
        metrics.mse = sumSquaredError / n;
        metrics.mae = sumAbsoluteError / n;
        metrics.mare = sumAbsoluteRelativeError / n;

        return metrics;
    }
}

class Metrics {
    float mse;
    float mae;
    float mare;
}