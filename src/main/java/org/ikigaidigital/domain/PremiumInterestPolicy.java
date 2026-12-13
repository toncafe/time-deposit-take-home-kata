package org.ikigaidigital.domain;

public class PremiumInterestPolicy implements InterestPolicy {
    @Override
    public String planType() {
        return "premium";
    }

    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        if (ageDays <= 45) {
            return 0;
        }
        return deposit.getBalance() * 0.05 / 12;
    }
}
