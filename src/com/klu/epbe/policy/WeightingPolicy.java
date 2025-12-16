package com.klu.epbe.policy;

import java.util.List;
import com.klu.epbe.model.KpiRecord;
import com.klu.epbe.exception.*;

public interface WeightingPolicy {
    double calculateScore(List<KpiRecord> kpis)
            throws InvalidKpiWeightException, MissingKpiException;
}
