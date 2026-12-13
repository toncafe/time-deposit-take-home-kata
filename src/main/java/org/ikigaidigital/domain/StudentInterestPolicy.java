package org.ikigaidigital.domain;

public class StudentInterestPolicy implements InterestPolicy {
    @Override
    public String planType() {
        return "student";
    }

    @Override
    public double interest(TimeDeposit deposit, long ageDays) {
        if (ageDays <= 30 || ageDays >= 366) {
            return 0;
        }
        return deposit.getBalance() * 0.03 / 12;
    }
}
