package org.ikigaidigital.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

public class TimeDepositCalculator {
    private final InterestPolicyRegistry registry;

    public TimeDepositCalculator(InterestPolicyRegistry registry) {
        this.registry = registry;
    }

    public void updateBalance(List<TimeDeposit> xs, LocalDate asOfDate) {
        for (int i = 0; i < xs.size(); i++) {
            double interest = 0;
            long age = ChronoUnit.DAYS.between(xs.get(i).getOpenedDate(), asOfDate);

            interest += registry.policyFor(xs.get(i).getPlanType()).interest(xs.get(i), age);

            double a2d = xs.get(i).getBalance() + (new BigDecimal(interest).setScale(2, RoundingMode.HALF_UP)).doubleValue();
            xs.get(i).setBalance(a2d);
            if (interest > 0) {
                xs.get(i).setLastInterestAppliedDate(asOfDate);
            }
        }
    }
}
