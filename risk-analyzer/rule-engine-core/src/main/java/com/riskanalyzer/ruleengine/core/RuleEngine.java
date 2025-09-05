package com.riskanalyzer.ruleengine.core;


import com.riskanalyzer.ruleengine.model.Transaction;
import com.riskanalyzer.ruleengine.rules.RecommendedAction;
import com.riskanalyzer.ruleengine.rules.RiskRule;

import java.util.List;

public class RuleEngine {

    public RecommendedAction process(Transaction transaction, List<RiskRule> rules) {

        RecommendedAction finalAction = RecommendedAction.APPROVE;

        for (RiskRule rule : rules) {
            if (rule.isApplicable(transaction)) {
                rule.apply(transaction);
                RecommendedAction action = rule.getRecommendedAction(transaction);

                // Se alguma regra recomendar negar → prioridade máxima
                if (action == RecommendedAction.DENY) {
                    return RecommendedAction.DENY;
                }

                // Se recomendar revisão manual → guarda essa decisão
                if (action == RecommendedAction.MANUAL_REVIEW) {
                    finalAction = RecommendedAction.MANUAL_REVIEW;
                }
            }
        }

        return finalAction;
    }
}
