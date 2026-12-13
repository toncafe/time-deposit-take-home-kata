package org.ikigaidigital.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class InterestPolicyRegistryTest {

    private final InterestPolicyRegistry registry = registry();
    private final TimeDepositCalculator calculator = new TimeDepositCalculator(registry);

    private static InterestPolicyRegistry registry() {
        return new InterestPolicyRegistry(List.of(
                new BasicInterestPolicy(), new StudentInterestPolicy(), new PremiumInterestPolicy()));
    }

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
    void registryAcceptsACustomPolicyAndStillFallsBackForUnknownPlans() {
        var custom = new InterestPolicy() {
            @Override
            public String planType() {
                return "vip";
            }

            @Override
            public double interest(TimeDeposit deposit, long ageDays) {
                return 42.00;
            }
        };
        var customRegistry = new InterestPolicyRegistry(List.of(custom));

        assertThat(customRegistry.policyFor("vip")).isSameAs(custom);
        assertThat(customRegistry.policyFor("vip").interest(
                new TimeDeposit(21, "vip", 1000.00, LocalDate.of(2024, 1, 1)), 31)).isEqualTo(42.00);
        assertThat(customRegistry.policyFor("basic")).isInstanceOf(NoInterestPolicy.class);
    }

    @Test
    void withdrawalsDoNotAffectBalanceOrLastInterestDate() {
        var withoutWithdrawals = new TimeDeposit(18, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        var withWithdrawals = new TimeDeposit(19, "basic", 1000.00, LocalDate.of(2024, 1, 1), null,
                List.of(new Withdrawal(1, 100.00, LocalDate.of(2024, 1, 15))));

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
        var deposit = new TimeDeposit(20, "basic", 1000.00, LocalDate.of(2024, 1, 1), null,
                List.of(new Withdrawal(1, 100.00, LocalDate.of(2024, 1, 15))));

        assertThatThrownBy(() -> deposit.getWithdrawals().add(new Withdrawal(2, 1.00, LocalDate.of(2024, 1, 16))))
                .isInstanceOf(UnsupportedOperationException.class);
    }
}
