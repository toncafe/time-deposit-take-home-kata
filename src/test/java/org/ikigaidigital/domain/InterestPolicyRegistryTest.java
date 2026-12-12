package org.ikigaidigital.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InterestPolicyRegistryTest {

    private final InterestPolicyRegistry registry = new InterestPolicyRegistry();
    private final TimeDepositCalculator calculator = new TimeDepositCalculator();

    @Test
    void registrySelectsPolicyForEachKnownPlanType() {
        assertThat(registry.policyFor("basic")).isInstanceOf(BasicInterestPolicy.class);
        assertThat(registry.policyFor("student")).isInstanceOf(StudentInterestPolicy.class);
        assertThat(registry.policyFor("premium")).isInstanceOf(PremiumInterestPolicy.class);
    }

    @Test
    void registryFallsBackToNoInterestForUnknownPlanType() {
        assertThat(registry.policyFor("unknown")).isInstanceOf(NoInterestPolicy.class);
    }

    @Test
    void withdrawalsDoNotAffectBalanceOrLastInterestDate() {
        TimeDeposit withoutWithdrawals = new TimeDeposit(18, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        TimeDeposit withWithdrawals = new TimeDeposit(19, "basic", 1000.00, LocalDate.of(2024, 1, 1), null,
                List.of(new Withdrawal(100.00, LocalDate.of(2024, 1, 15))));

        calculator.updateBalance(List.of(withoutWithdrawals), LocalDate.of(2024, 2, 15));
        calculator.updateBalance(List.of(withWithdrawals), LocalDate.of(2024, 2, 15));

        assertThat(withWithdrawals.getBalance()).isEqualTo(1000.83);
        assertThat(withWithdrawals.getBalance()).isEqualTo(withoutWithdrawals.getBalance());
        assertThat(withWithdrawals.getLastInterestAppliedDate())
                .isEqualTo(withoutWithdrawals.getLastInterestAppliedDate())
                .isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void withdrawalsGetterIsReadOnly() {
        TimeDeposit deposit = new TimeDeposit(20, "basic", 1000.00, LocalDate.of(2024, 1, 1), null,
                List.of(new Withdrawal(100.00, LocalDate.of(2024, 1, 15))));

        assertThatThrownBy(() -> deposit.getWithdrawals().add(new Withdrawal(1.00, LocalDate.of(2024, 1, 16))))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
