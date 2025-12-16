package com.klu.epbe.policy;

import java.util.List;
import com.klu.epbe.model.KpiRecord;
import com.klu.epbe.exception.*;

public class LinearWeights implements WeightingPolicy {

    @Override
    public double calculateScore(List<KpiRecord> kpis)
            throws InvalidKpiWeightException, MissingKpiException {

        if (kpis == null || kpis.isEmpty())
            throw new MissingKpiException("No KPI data");

        double score = 0;
        for (KpiRecord k : kpis) {
            if (k.getWeight() < 0 || k.getWeight() > 1)
                throw new InvalidKpiWeightException("Invalid KPI weight");
            score += k.weightedValue();
        }
        return score;
    }
}
