package com.riskanalyzer.ruleengine;

import com.riskanalyzer.ruleengine.core.PluginLoader;
import com.riskanalyzer.ruleengine.core.RuleEngine;
import com.riskanalyzer.ruleengine.model.Transaction;
import com.riskanalyzer.ruleengine.rules.RecommendedAction;
import com.riskanalyzer.ruleengine.rules.RiskRule;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@SpringBootApplication
public class RuleEngineApplication implements CommandLineRunner {

    @Value("${plugins.path}")
    private String pluginsPath;

    public static void main(String[] args) {
        SpringApplication.run(RuleEngineApplication.class, args);
    }

    @Override
    public void run(String... args) throws Exception {

        // load rules
        Map<String, List<RiskRule>> rulesByClient = new PluginLoader(pluginsPath).loadRulesByClient();

        RuleEngine engine = new RuleEngine();

        Transaction transaction = new Transaction("123", BigDecimal.valueOf(1500), "US", true, 2);

        // Processes rules
        for (var entry : rulesByClient.entrySet()) {
            String clientName = entry.getKey();
            List<RiskRule> rules = entry.getValue();

            RecommendedAction action = engine.process(transaction, rules);

            System.out.printf(
                    "Client %s decided: %s (final score=%.2f)%n",
                    clientName,
                    action,
                    transaction.getRiskScore()
            );
        }
    }
}
