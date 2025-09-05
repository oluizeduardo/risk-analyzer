package com.riskanalyzer.ruleengine.model;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;

@Getter
@Setter
@RequiredArgsConstructor
public class Transaction {

    private final String id;
    private final BigDecimal value;
    private final String country;
    private final boolean suspectedCard;
    private final int failedAttempts;
    private double riskScore = 100.0;

}
