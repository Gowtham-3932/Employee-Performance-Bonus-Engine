package com.klu.epbe.service;

import java.util.*;
import java.util.stream.Collectors;

import com.klu.epbe.model.*;
import com.klu.epbe.policy.WeightingPolicy;
import com.klu.epbe.template.EvaluationTemplate;

public class EvaluationService extends EvaluationTemplate {

    private Map<String, Employee> employees = new HashMap<>();
    private Map<String, List<KpiRecord>> kpis = new HashMap<>();
    private Map<String, Double> scores = new HashMap<>();
    private Map<String, Integer> ratings = new HashMap<>();

    private WeightingPolicy policy;

    public void setPolicy(WeightingPolicy policy) {
        this.policy = policy;
    }

    public void setEmployees(Map<String, Employee> employees) {
        this.employees = employees;
    }

    public void setKpis(Map<String, List<KpiRecord>> kpis) {
        this.kpis = kpis;
    }

    public Map<String, Double> evaluate() {
        evaluatePipeline();
        return scores;
    }

    @Override
    protected void normalize() {
        // optional
    }

    @Override
    protected void applyWeighting() {
        scores.clear();
        for (String id : employees.keySet()) {
            try {
                scores.put(id, policy.calculateScore(kpis.get(id)));
            } catch (Exception e) {
                scores.put(id, 0.0);
            }
        }
    }

    @Override
    protected void generateRatings() {
        ratings.clear();
        for (var e : scores.entrySet()) {
            double s = e.getValue();
            int rating;

            if (s >= 90) rating = 5;
            else if (s >= 80) rating = 4;
            else if (s >= 70) rating = 3;
            else if (s >= 60) rating = 2;
            else rating = 1;

            ratings.put(e.getKey(), rating);
        }
    }

    public Map<String, Integer> getRatings() {
        return ratings;
    }

    public Map<String, Double> getScores() {
        return scores;
    }

    public List<Employee> topPerformers(int n) {
        return scores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(n)
                .map(e -> employees.get(e.getKey()))
                .collect(Collectors.toList());
    }

    public Map<String, Double> deptAverages() {
        return employees.values().stream()
                .collect(Collectors.groupingBy(
                        Employee::getDept,
                        Collectors.averagingDouble(e -> scores.get(e.getId()))
                ));
    }
}
