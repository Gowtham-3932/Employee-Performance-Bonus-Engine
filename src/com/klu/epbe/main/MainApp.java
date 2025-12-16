package com.klu.epbe.main;

import java.util.*;

import com.klu.epbe.model.Employee;
import com.klu.epbe.model.KpiRecord;
import com.klu.epbe.io.CsvUtil;
import com.klu.epbe.io.ReportWriter;
import com.klu.epbe.policy.LinearWeights;
import com.klu.epbe.service.EvaluationService;

public class MainApp {

    public static void main(String[] args) {

        Scanner sc = new Scanner(System.in);

        EvaluationService service = new EvaluationService();
        service.setPolicy(new LinearWeights());

        List<Employee> tempEmployees = new ArrayList<>();
        List<KpiRecord> tempKpis = new ArrayList<>();

        boolean employeesLoaded = false;
        boolean kpisLoaded = false;
        boolean evaluated = false;

        while (true) {
            System.out.println("========================================");
            System.out.println("   EMPLOYEE PERFORMANCE & BONUS ENGINE   ");
            System.out.println("========================================");
            System.out.println("1. Enter Employee Details");
            System.out.println("2. Load Employees");
            System.out.println("3. Enter KPI Details");
            System.out.println("4. Load KPIs");
            System.out.println("5. Evaluate Performance (Show Results)");
            System.out.println("6. Show Top Performers");
            System.out.println("7. Export Reports");
            System.out.println("8. Exit");
            System.out.print("Enter your choice: ");

            int choice = sc.nextInt();

            try {
                switch (choice) {

                    case 1 -> {
                        System.out.print("Enter number of employees: ");
                        int n = sc.nextInt();

                        for (int i = 0; i < n; i++) {
                            System.out.println("\nEmployee " + (i + 1));
                            System.out.print("ID: ");
                            String id = sc.next();
                            System.out.print("Department: ");
                            String dept = sc.next();
                            System.out.print("Level (L1/L2/L3): ");
                            String level = sc.next();

                            tempEmployees.add(new Employee(id, dept, level));
                        }

                        CsvUtil.saveEmployees("employees.csv", tempEmployees);
                        employeesLoaded = false;
                        evaluated = false;

                        System.out.println("✔ Employees saved successfully");
                    }

                    case 2 -> {
                        service.setEmployees(CsvUtil.loadEmployees("employees.csv"));
                        employeesLoaded = true;
                        evaluated = false;

                        System.out.println("✔ Employees loaded");
                    }

                    case 3 ->  {
                        System.out.print("Enter number of KPI records: ");
                        int n = sc.nextInt();

                        for (int i = 0; i < n; i++) {
                            System.out.println("\nKPI Record " + (i + 1));
                            System.out.print("Employee ID: ");
                            String empId = sc.next();
                            System.out.print("KPI Name (QUALITY/SPEED): ");
                            String metric = sc.next();
                            System.out.print("KpiScore (0–100): ");
                            double value = sc.nextDouble();
                            System.out.print("Weightage (0–1): ");
                            double weight = sc.nextDouble();

                            tempKpis.add(new KpiRecord(empId, metric, value, weight));
                        }

                        CsvUtil.saveKpis("kpi.csv", tempKpis);
                        kpisLoaded = false;
                        evaluated = false;

                        System.out.println("✔ KPI data saved");
                    }

                    case 4 -> {
                        service.setKpis(CsvUtil.loadKpis("kpi.csv"));
                        kpisLoaded = true;
                        evaluated = false;

                        System.out.println("✔ KPIs loaded");
                    }

                    case 5 -> {
                        if (!employeesLoaded || !kpisLoaded) {
                            System.out.println("⚠ Load both Employees and KPIs first.");
                            break;
                        }

                        service.evaluate();
                        evaluated = true;

                        Map<String, Double> scores = service.getScores();
                        Map<String, Integer> ratings = service.getRatings();
                        Map<String, Double> deptAvg = service.deptAverages();
                        Map<String, Employee> empMap =
                                CsvUtil.loadEmployees("employees.csv");

                        System.out.println("\n========= EVALUATION RESULTS =========");
                        System.out.printf("%-6s %-6s %-6s %-6s %-8s %-10s %-10s%n", "ID", "Score", "Rate", "Dept", "DeptAvg", "Bonus", "Promotion");

                        for (String id : scores.keySet()) {
                            Employee e = empMap.get(id);
                            double score = scores.get(id);
                            int rating = ratings.get(id);
                            double avg = deptAvg.get(e.getDept());

                            String bonus = (rating >= 4) ? "YES" : "NO";
                            String promo = (rating == 5 && e.getLevel().equals("L3"))
                                    ? "YES" : "NO";

                            System.out.printf("%-6s %-6.1f %-6d %-6s %-8.1f %-10s %-10s%n",
                                    id, score, rating, e.getDept(), avg, bonus, promo);
                        }
                        System.out.println("=====================================");
                    }
                    case 6 -> {
                        if (!evaluated) {
                            System.out.println("⚠ Evaluate first.");
                            break;
                        }

                        System.out.print("Enter Top N: ");
                        int n = sc.nextInt();

                        System.out.println("\n--- TOP PERFORMERS ---");
                        service.topPerformers(n).forEach(System.out::println);
                    }

                    case 7 -> {
                        if (!evaluated) {
                            System.out.println("⚠ Evaluate before export.");
                            break;
                        }

                        ReportWriter.writeRatings("ratings.csv", service.getScores());

                        ReportWriter.writeBonusAndPromotion(
                                "bonus_list.csv",
                                CsvUtil.loadEmployees("employees.csv"),
                                service.getRatings()
                        );

                        ReportWriter.writeDeptSummary(
                                "dept_summary.csv",
                                service.deptAverages()
                        );

                        System.out.println("✔ Reports exported successfully");
                    }

                    case 8 -> {
                        System.out.println("Exiting application.");
                        sc.close();
                        return;
                    }

                    default -> System.out.println("❌ Invalid choice");
                }

            } catch (Exception e) {
                System.out.println("❌ Error: " + e.getMessage());
            }
        }
    }
}
