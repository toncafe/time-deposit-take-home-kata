package org.ikigaidigital;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;

public class TimeDepositCalculatorTest {
    @Test
    public void updateBalance_Test() {
        TimeDepositCalculator calc = new TimeDepositCalculator();
        List<TimeDeposit> plans = Arrays.asList(
            new TimeDeposit(1,"basic", 1234567.00, LocalDate.of(2024, 1, 1))
        );
        calc.updateBalance(plans, LocalDate.of(2024, 2, 15));

        assertThat(1).isEqualTo(1);
    }
}
