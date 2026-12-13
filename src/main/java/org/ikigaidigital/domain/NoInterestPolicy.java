package org.ikigaidigital.domain;

public class NoInterestPolicy implements InterestPolicy {
    @Override
    public String planType() {
        return null;
    }

    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        return 0;
    }
}
