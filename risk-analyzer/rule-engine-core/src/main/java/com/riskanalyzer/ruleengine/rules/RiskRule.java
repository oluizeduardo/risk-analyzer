package com.riskanalyzer.ruleengine.rules;

import com.riskanalyzer.ruleengine.model.Transaction;

public interface RiskRule {

    boolean isApplicable(Transaction transaction);

    void apply(Transaction transaction);

    RecommendedAction getRecommendedAction(Transaction transaction);

}
