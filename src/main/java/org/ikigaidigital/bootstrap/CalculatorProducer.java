package org.ikigaidigital.bootstrap;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.ikigaidigital.domain.BasicInterestPolicy;
import org.ikigaidigital.domain.InterestPolicyRegistry;
import org.ikigaidigital.domain.PremiumInterestPolicy;
import org.ikigaidigital.domain.StudentInterestPolicy;
import org.ikigaidigital.domain.TimeDepositCalculator;

import java.util.List;

@ApplicationScoped
public class CalculatorProducer {

    @Produces
    @ApplicationScoped
    InterestPolicyRegistry interestPolicyRegistry() {
        return new InterestPolicyRegistry(List.of(
                new BasicInterestPolicy(),
                new StudentInterestPolicy(),
                new PremiumInterestPolicy()));
    }

    @Produces
    @ApplicationScoped
    TimeDepositCalculator timeDepositCalculator(InterestPolicyRegistry registry) {
        return new TimeDepositCalculator(registry);
    }
}
