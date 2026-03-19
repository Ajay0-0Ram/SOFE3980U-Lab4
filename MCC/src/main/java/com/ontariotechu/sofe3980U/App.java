package com.ontariotechu.sofe3980U;

import java.io.FileReader;
import java.util.List;

import com.opencsv.CSVReader;
import com.opencsv.CSVReaderBuilder;

/**
 * Evaluate Multiclass Classification
 */
public class App 
{
    public static void main(String[] args)
    {
        String filePath = "model.csv";
        FileReader filereader;
        List<String[]> allData;

        try {
            filereader = new FileReader(filePath);
            CSVReader csvReader = new CSVReaderBuilder(filereader).withSkipLines(1).build();
            allData = csvReader.readAll();
        }
        catch (Exception e) {
            System.out.println("Error reading the CSV file");
            return;
        }

        double ceSum = 0.0;
        double epsilon = 0.000001;

        int[][] confusionMatrix = new int[5][5];

        for (String[] row : allData) {
            int yTrue = Integer.parseInt(row[0]);

            double[] yPred = new double[5];
            for (int i = 0; i < 5; i++) {
                yPred[i] = Double.parseDouble(row[i + 1]);
            }

            ceSum += -Math.log(yPred[yTrue - 1] + epsilon);

            int predictedClass = 1;
            double maxProb = yPred[0];

            for (int i = 1; i < 5; i++) {
                if (yPred[i] > maxProb) {
                    maxProb = yPred[i];
                    predictedClass = i + 1;
                }
            }

            confusionMatrix[predictedClass - 1][yTrue - 1]++;
        }

        double ce = ceSum / allData.size();

        System.out.println("CE =" + ce);
        System.out.println("Confusion matrix");
        System.out.println("\t\t\ty=1\t\ty=2\t\ty=3\t\ty=4\t\ty=5");

        for (int i = 0; i < 5; i++) {
            System.out.print("\t\t\ty^=" + (i + 1));
            for (int j = 0; j < 5; j++) {
                System.out.print("\t" + confusionMatrix[i][j]);
            }
            System.out.println();
        }
    }
}