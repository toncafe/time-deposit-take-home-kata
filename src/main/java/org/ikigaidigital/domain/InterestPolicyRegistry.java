package org.ikigaidigital.domain;

import java.util.Map;

public class InterestPolicyRegistry {
    private static final InterestPolicy NO_INTEREST = new NoInterestPolicy();

    private final Map<String, InterestPolicy> policies = Map.of(
            "basic", new BasicInterestPolicy(),
            "student", new StudentInterestPolicy(),
            "premium", new PremiumInterestPolicy());

    public InterestPolicy policyFor(String planType) {
        return policies.getOrDefault(planType, NO_INTEREST);
    }
}
