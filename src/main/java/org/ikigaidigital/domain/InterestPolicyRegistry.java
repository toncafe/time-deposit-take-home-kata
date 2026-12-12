package org.ikigaidigital.domain;

public class InterestPolicyRegistry {
    public InterestPolicy policyFor(String planType) {
        return switch (planType) {
            case "basic" -> new BasicInterestPolicy();
            case "student" -> new StudentInterestPolicy();
            case "premium" -> new PremiumInterestPolicy();
            default -> new NoInterestPolicy();
        };
    }
}
