package org.ikigaidigital.api;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.inject.Produces;
import org.ikigaidigital.domain.TimeDepositCalculator;

@ApplicationScoped
public class CalculatorProducer {

    @Produces
    @ApplicationScoped
    public TimeDepositCalculator timeDepositCalculator() {
        return new TimeDepositCalculator();
    }
}
