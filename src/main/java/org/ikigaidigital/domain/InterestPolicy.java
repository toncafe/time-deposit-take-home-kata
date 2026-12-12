package org.ikigaidigital.domain;

public interface InterestPolicy {
    double interest(TimeDeposit deposit, long ageDays);
}
