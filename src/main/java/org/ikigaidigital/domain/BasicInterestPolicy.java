package org.ikigaidigital.domain;

public class BasicInterestPolicy implements InterestPolicy {
    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        return deposit.getBalance() * 0.01 / 12;
    }
}
