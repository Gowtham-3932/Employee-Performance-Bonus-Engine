package com.klu.epbe.template;

public abstract class EvaluationTemplate {

    public final void evaluatePipeline() {
        normalize();
        applyWeighting();
        generateRatings();
    }

    protected abstract void normalize();
    protected abstract void applyWeighting();
    protected abstract void generateRatings();
}
