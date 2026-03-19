package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Single Variable Binary Regression
 */
public class App 
{
    public static void main(String[] args)
    {
        String[] files = {"model_1.csv", "model_2.csv", "model_3.csv"};

        double bestBCE = Double.MAX_VALUE;
        double bestAccuracy = -1;
        double bestPrecision = -1;
        double bestRecall = -1;
        double bestF1 = -1;
        double bestAUC = -1;

        String bestBCEModel = "";
        String bestAccuracyModel = "";
        String bestPrecisionModel = "";
        String bestRecallModel = "";
        String bestF1Model = "";
        String bestAUCModel = "";

        for (String file : files) {
            Metrics metrics = evaluateModel(file);
            if (metrics == null) {
                continue;
            }

            System.out.println("for " + file);
            System.out.println("\tBCE =" + metrics.bce);
            System.out.println("\tConfusion matrix");
            System.out.println("\t\t\t\ty=1\t\ty=0");
            System.out.println("\t\t\ty^=1\t" + metrics.tp + "\t" + metrics.fp);
            System.out.println("\t\t\ty^=0\t" + metrics.fn + "\t" + metrics.tn);
            System.out.println("\tAccuracy =" + metrics.accuracy);
            System.out.println("\tPrecision =" + metrics.precision);
            System.out.println("\tRecall =" + metrics.recall);
            System.out.println("\tf1 score =" + metrics.f1Score);
            System.out.println("\tauc roc =" + metrics.aucRoc);

            if (metrics.bce < bestBCE) {
                bestBCE = metrics.bce;
                bestBCEModel = file;
            }
            if (metrics.accuracy > bestAccuracy) {
                bestAccuracy = metrics.accuracy;
                bestAccuracyModel = file;
            }
            if (metrics.precision > bestPrecision) {
                bestPrecision = metrics.precision;
                bestPrecisionModel = file;
            }
            if (metrics.recall > bestRecall) {
                bestRecall = metrics.recall;
                bestRecallModel = file;
            }
            if (metrics.f1Score > bestF1) {
                bestF1 = metrics.f1Score;
                bestF1Model = file;
            }
            if (metrics.aucRoc > bestAUC) {
                bestAUC = metrics.aucRoc;
                bestAUCModel = file;
            }
        }

        System.out.println("According to BCE, The best model is " + bestBCEModel);
        System.out.println("According to Accuracy, The best model is " + bestAccuracyModel);
        System.out.println("According to Precision, The best model is " + bestPrecisionModel);
        System.out.println("According to Recall, The best model is " + bestRecallModel);
        System.out.println("According to F1 score, The best model is " + bestF1Model);
        System.out.println("According to AUC ROC, The best model is " + bestAUCModel);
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

        Metrics metrics = new Metrics();

        double epsilon = 0.000001;
        double bceSum = 0.0;

        for (String[] row : allData) {
            int yTrue = Integer.parseInt(row[0]);
            double yPred = Double.parseDouble(row[1]);

            bceSum += yTrue * Math.log(yPred + epsilon) + (1 - yTrue) * Math.log(1 - yPred + epsilon);

            int yBinary = (yPred >= 0.5) ? 1 : 0;

            if (yTrue == 1 && yBinary == 1) {
                metrics.tp++;
            } else if (yTrue == 0 && yBinary == 1) {
                metrics.fp++;
            } else if (yTrue == 1 && yBinary == 0) {
                metrics.fn++;
            } else if (yTrue == 0 && yBinary == 0) {
                metrics.tn++;
            }
        }

        int total = metrics.tp + metrics.fp + metrics.fn + metrics.tn;

        metrics.bce = -bceSum / total;
        metrics.accuracy = (double)(metrics.tp + metrics.tn) / total;
        metrics.precision = (double)metrics.tp / (metrics.tp + metrics.fp);
        metrics.recall = (double)metrics.tp / (metrics.tp + metrics.fn);
        metrics.f1Score = 2.0 * metrics.precision * metrics.recall / (metrics.precision + metrics.recall);

        int nPositive = 0;
        int nNegative = 0;

        for (String[] row : allData) {
            int yTrue = Integer.parseInt(row[0]);
            if (yTrue == 1) {
                nPositive++;
            } else {
                nNegative++;
            }
        }

        double[] x = new double[101];
        double[] y = new double[101];

        for (int i = 0; i <= 100; i++) {
            double th = i / 100.0;
            int tp = 0;
            int fp = 0;

            for (String[] row : allData) {
                int yTrue = Integer.parseInt(row[0]);
                double yPred = Double.parseDouble(row[1]);

                if (yTrue == 1 && yPred >= th) {
                    tp++;
                }
                if (yTrue == 0 && yPred >= th) {
                    fp++;
                }
            }

            y[i] = (double) tp / nPositive;
            x[i] = (double) fp / nNegative;
        }

        double auc = 0.0;
        for (int i = 1; i <= 100; i++) {
            auc += (y[i - 1] + y[i]) * Math.abs(x[i - 1] - x[i]) / 2.0;
        }
        metrics.aucRoc = auc;

        return metrics;
    }
}

class Metrics {
    double bce;
    int tp;
    int fp;
    int fn;
    int tn;
    double accuracy;
    double precision;
    double recall;
    double f1Score;
    double aucRoc;
}