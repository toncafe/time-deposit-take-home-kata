package org.ikigaidigital.domain;

public class BasicInterestPolicy implements InterestPolicy {
    @Override
    public String planType() {
        return "basic";
    }

    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        if (ageDays <= 30) {
            return 0;
        }
        return deposit.getBalance() * 0.01 / 12;
    }
}
