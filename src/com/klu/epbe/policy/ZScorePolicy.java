package com.klu.epbe.policy;

import java.util.List;
import com.klu.epbe.model.KpiRecord;
import com.klu.epbe.exception.MissingKpiException;

public class ZScorePolicy implements WeightingPolicy {

    @Override
    public double calculateScore(List<KpiRecord> kpis)
            throws MissingKpiException {

        if (kpis == null || kpis.isEmpty())
            throw new MissingKpiException("No KPI records");

        double mean = kpis.stream().mapToDouble(KpiRecord::getValue).average().orElse(0);
        double std = Math.sqrt(
                kpis.stream()
                    .mapToDouble(k -> Math.pow(k.getValue() - mean, 2))
                    .average().orElse(1)
        );

        double score = 0;
        for (KpiRecord k : kpis) {
            score += (k.getValue() - mean) / std;
        }
        return score;
    }
}
