package org.ikigaidigital.domain;

public class PremiumInterestPolicy implements InterestPolicy {
    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        if (ageDays > 45) {
            return deposit.getBalance() * 0.05 / 12;
        }
        return 0;
    }
}
