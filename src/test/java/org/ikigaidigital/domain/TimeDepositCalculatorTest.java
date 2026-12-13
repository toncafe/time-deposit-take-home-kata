package org.ikigaidigital.domain;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class TimeDepositCalculatorTest {

    private final TimeDepositCalculator calculator = calculator();

    private static TimeDepositCalculator calculator() {
        return new TimeDepositCalculator(new InterestPolicyRegistry(List.of(
                new BasicInterestPolicy(), new StudentInterestPolicy(), new PremiumInterestPolicy())));
    }

    @Test
    void basicPlanCreditsMonthlyInterestOnLargeBalance() {
        TimeDeposit deposit = new TimeDeposit(1, "basic", 1234567.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1235595.81);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void basicPlanCreditsMonthlyInterest() {
        TimeDeposit deposit = new TimeDeposit(2, "basic", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void studentPlanCreditsMonthlyInterest() {
        TimeDeposit deposit = new TimeDeposit(3, "student", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1002.50);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void premiumPlanAtAge45EarnsNothing() {
        TimeDeposit deposit = new TimeDeposit(4, "premium", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void unknownPlanEarnsNothing() {
        TimeDeposit deposit = new TimeDeposit(5, "unknown", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void basicPlanRoundsHalfUpFromExactlyHalfCent() {
        TimeDeposit deposit = new TimeDeposit(6, "basic", 6.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(6.01);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void studentPlanRoundsHalfUpFromExactlyHalfCent() {
        TimeDeposit deposit = new TimeDeposit(7, "student", 2.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(2.01);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void basicPlanKeepsBalanceWhenInterestRoundsToZeroButStillStampsDate() {
        TimeDeposit deposit = new TimeDeposit(8, "basic", 5.99, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 15));

        assertThat(deposit.getBalance()).isEqualTo(5.99);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
    }

    @Test
    void basicPlanAtAge30EarnsNothing() {
        TimeDeposit deposit = new TimeDeposit(9, "basic", 1000.00, LocalDate.of(2024, 1, 2));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 1));

        assertThat(deposit.getBalance()).isEqualTo(1000.00);
        assertThat(deposit.getLastInterestAppliedDate()).isNull();
    }

    @Test
    void basicPlanAtAge31EarnsInterest() {
        TimeDeposit deposit = new TimeDeposit(10, "basic", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 1));

        assertThat(deposit.getBalance()).isEqualTo(1000.83);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 1));
    }

    @Test
    void studentPlanEarnsAtAge365AndStopsAtAge366WithoutRestamping() {
        TimeDeposit deposit = new TimeDeposit(11, "student", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 12, 31));
        assertThat(deposit.getBalance()).isEqualTo(1002.50);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 12, 31));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2025, 1, 1));
        assertThat(deposit.getBalance()).isEqualTo(1002.50);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 12, 31));
    }

    @Test
    void premiumPlanAtAge46CreditsMonthlyInterest() {
        TimeDeposit deposit = new TimeDeposit(12, "premium", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 16));

        assertThat(deposit.getBalance()).isEqualTo(1004.17);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 16));
    }

    @Test
    void premiumPlanAtAge46RoundsHalfUpFromExactlyHalfCent() {
        TimeDeposit deposit = new TimeDeposit(13, "premium", 1.20, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(deposit), LocalDate.of(2024, 2, 16));

        assertThat(deposit.getBalance()).isEqualTo(1.21);
        assertThat(deposit.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 16));
    }

    @Test
    void mixedPlanListIsUpdatedInPlace() {
        TimeDeposit basic = new TimeDeposit(14, "basic", 1000.00, LocalDate.of(2024, 1, 1));
        TimeDeposit student = new TimeDeposit(15, "student", 1000.00, LocalDate.of(2024, 1, 1));
        TimeDeposit premium = new TimeDeposit(16, "premium", 1000.00, LocalDate.of(2024, 1, 1));
        TimeDeposit unknown = new TimeDeposit(17, "unknown", 1000.00, LocalDate.of(2024, 1, 1));

        calculator.updateBalance(List.of(basic, student, premium, unknown), LocalDate.of(2024, 2, 15));

        assertThat(basic.getBalance()).isEqualTo(1000.83);
        assertThat(basic.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
        assertThat(student.getBalance()).isEqualTo(1002.50);
        assertThat(student.getLastInterestAppliedDate()).isEqualTo(LocalDate.of(2024, 2, 15));
        assertThat(premium.getBalance()).isEqualTo(1000.00);
        assertThat(premium.getLastInterestAppliedDate()).isNull();
        assertThat(unknown.getBalance()).isEqualTo(1000.00);
        assertThat(unknown.getLastInterestAppliedDate()).isNull();
    }
}
