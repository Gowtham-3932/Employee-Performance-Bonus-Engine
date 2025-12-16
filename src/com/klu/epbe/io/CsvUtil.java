package com.klu.epbe.io;

import java.io.*;
import java.util.*;
import com.klu.epbe.model.*;

public class CsvUtil {

    public static void saveEmployees(String file, List<Employee> list) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("EmpId,Dept,Level\n");
        for (Employee e : list) {
            bw.write(e + "\n");
        }
        bw.close();
    }

    public static Map<String, Employee> loadEmployees(String file) throws IOException {
        Map<String, Employee> map = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        br.readLine();
        String line;
        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");
            map.put(p[0], new Employee(p[0], p[1], p[2]));
        }
        br.close();
        return map;
    }

    public static void saveKpis(String file, List<KpiRecord> list) throws IOException {
        BufferedWriter bw = new BufferedWriter(new FileWriter(file));
        bw.write("EmpId,Metric,Value,Weight\n");
        for (KpiRecord k : list) {
            bw.write(k.getEmpId() + "," + k.getMetric() + "," +
                     k.getValue() + "," + k.getWeight() + "\n");
        }
        bw.close();
    }

    public static Map<String, List<KpiRecord>> loadKpis(String file) throws IOException {
        Map<String, List<KpiRecord>> map = new HashMap<>();
        BufferedReader br = new BufferedReader(new FileReader(file));
        br.readLine();
        String line;
        while ((line = br.readLine()) != null) {
            String[] p = line.split(",");
            map.computeIfAbsent(p[0], k -> new ArrayList<>())
               .add(new KpiRecord(p[0], p[1],
                       Double.parseDouble(p[2]),
                       Double.parseDouble(p[3])));
        }
        br.close();
        return map;
    }
}
