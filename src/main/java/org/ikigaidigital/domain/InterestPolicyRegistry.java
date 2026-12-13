package org.ikigaidigital.domain;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class InterestPolicyRegistry {
    private static final InterestPolicy NO_INTEREST = new NoInterestPolicy();

    private final Map<String, InterestPolicy> policies;

    public InterestPolicyRegistry(List<InterestPolicy> policies) {
        this.policies = policies.stream()
                .filter(policy -> policy.planType() != null)
                .collect(Collectors.toUnmodifiableMap(InterestPolicy::planType, policy -> policy));
    }

    public InterestPolicy policyFor(String planType) {
        return policies.getOrDefault(planType, NO_INTEREST);
    }
}
