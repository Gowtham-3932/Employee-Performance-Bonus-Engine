package com.klu.epbe.io;

import java.io.*;
import java.util.Map;
import com.klu.epbe.model.Employee;

public class ReportWriter {

    public static void writeRatings(String file, Map<String, Double> scores) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("EmpId,Score\n");
        for (var e : scores.entrySet()) {
            bw.write(e.getKey() + "," + e.getValue() + "\n");
        }
        bw.close();
    }

    public static void writeBonusAndPromotion(
            String file,
            Map<String, Employee> employees,
            Map<String, Integer> ratings) throws IOException {

        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("EmpId,Rating(out of 5),Bonus,Promotion\n");

        for (String id : ratings.keySet()) {
            Employee e = employees.get(id);
            int rating = ratings.get(id);

            String bonus = (rating >= 4) ? "YES" : "NO";
            String promo = (rating == 5 && e.getLevel().equals("L3")) ? "YES" : "NO";

            bw.write(id + "," + rating + "," + bonus + "," + promo + "\n");
        }
        bw.close();
    }

    public static void writeDeptSummary(String file, Map<String, Double> deptAvg)
            throws IOException {

        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("Dept,AvgScore\n");
        for (var e : deptAvg.entrySet()) {
            bw.write(e.getKey() + "," + e.getValue() + "\n");
        }
        bw.close();
    }
}
