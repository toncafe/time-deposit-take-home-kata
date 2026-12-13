package org.ikigaidigital.domain;

public interface InterestPolicy {
    String planType();

    double interest(TimeDeposit deposit, long ageDays);
}
