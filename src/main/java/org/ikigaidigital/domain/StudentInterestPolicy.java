package org.ikigaidigital.domain;

public class StudentInterestPolicy implements InterestPolicy {
    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        if (ageDays < 366) {
            return deposit.getBalance() * 0.03 / 12;
        }
        return 0;
    }
}
