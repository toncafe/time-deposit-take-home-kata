package org.ikigaidigital;

import io.quarkus.test.common.QuarkusTestResource;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.RestAssured;
import io.restassured.config.JsonConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.path.json.JsonPath;
import io.restassured.path.json.config.JsonPathConfig.NumberReturnType;
import io.restassured.response.Response;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.DatabaseMetaData;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static io.restassured.RestAssured.given;
import static org.assertj.core.api.Assertions.assertThat;

@QuarkusTest
@QuarkusTestResource(PostgresTestResource.class)
class TimeDepositApiIntegrationTest {
    private static final String GET_PATH = "/api/v1/time-deposits";
    private static final String UPDATE_PATH = "/api/v1/time-deposits/balance-updates";

    @BeforeAll
    static void readMoneyAsDouble() {
        RestAssured.config = RestAssuredConfig.config()
                .jsonConfig(JsonConfig.jsonConfig().numberReturnType(NumberReturnType.DOUBLE));
    }

    @BeforeEach
    void cleanBefore() throws SQLException {
        truncate();
    }

    @AfterEach
    void cleanAfter() throws SQLException {
        truncate();
    }

    @Test
    void getReturnsEveryDocumentedField() throws SQLException {
        insertDeposit(1, "premium", LocalDate.of(2024, 1, 1), "2500.00");
        insertWithdrawal(1, 1, "25.00", LocalDate.of(2024, 1, 5));

        JsonPath json = given().when().get(GET_PATH).then().statusCode(200).extract().jsonPath();

        assertThat(json.getList("$")).hasSize(1);
        Map<String, Object> deposit = json.getMap("[0]");
        assertThat(deposit).containsKeys(
                "id", "planType", "balance", "openedDate", "lastInterestAppliedDate", "withdrawals");
        assertThat(json.getInt("[0].id")).isEqualTo(1);
        assertThat(json.getString("[0].planType")).isEqualTo("premium");
        assertThat(json.getDouble("[0].balance")).isEqualTo(2500.00);
        assertThat(json.getString("[0].openedDate")).isEqualTo("2024-01-01");
        assertThat(json.getString("[0].lastInterestAppliedDate")).isNull();
        assertThat(json.getInt("[0].withdrawals[0].id")).isEqualTo(1);
        assertThat(json.getDouble("[0].withdrawals[0].amount")).isEqualTo(25.00);
        assertThat(json.getString("[0].withdrawals[0].date")).isEqualTo("2024-01-05");
    }

    @Test
    void updateWithExplicitDateAppliesOneMonthOfBasicInterest() throws SQLException {
        insertDeposit(1, "basic", LocalDate.of(2024, 1, 1), "1000.00");

        JsonPath json = postUpdate("2024-02-15").then().statusCode(200).extract().jsonPath();

        assertThat(json.getDouble("[0].balance")).isEqualTo(1000.83);
        assertThat(json.getString("[0].lastInterestAppliedDate")).isEqualTo("2024-02-15");
        assertThat(json.getString("[0].openedDate")).isEqualTo("2024-01-01");
    }

    @Test
    void updateWithoutDateAppliesInterestForToday() throws SQLException {
        LocalDate earliestExpectedDate = LocalDate.now(ZoneOffset.UTC).minusDays(1);
        insertDeposit(1, "basic", LocalDate.now(ZoneOffset.UTC).minusDays(100), "1000.00");

        JsonPath json = given().when().post(UPDATE_PATH).then().statusCode(200).extract().jsonPath();

        LocalDate latestExpectedDate = LocalDate.now(ZoneOffset.UTC).plusDays(1);
        assertThat(json.getDouble("[0].balance")).isEqualTo(1000.83);
        String lastInterestAppliedDate = json.getString("[0].lastInterestAppliedDate");
        assertThat(lastInterestAppliedDate).isNotNull();
        assertThat(LocalDate.parse(lastInterestAppliedDate))
                .isBetween(earliestExpectedDate, latestExpectedDate);
    }

    @Test
    void unparseableDateIsRejectedWithoutTouchingBalances() throws SQLException {
        insertDeposit(1, "basic", LocalDate.of(2024, 1, 1), "1000.00");
        double before = currentBalance(1);

        given().queryParam("date", "not-a-date").when().post(UPDATE_PATH).then().statusCode(400);

        assertThat(currentBalance(1)).isEqualTo(before);
        assertThat(currentLastInterestAppliedDate(1)).isNull();
    }

    @Test
    void flywayCreatesBothTablesAndSkipsTheSeedUnderTest() throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection()) {
            DatabaseMetaData metadata = connection.getMetaData();

            assertThat(tableExists(metadata, "timeDeposits")).isTrue();
            assertThat(tableExists(metadata, "withdrawals")).isTrue();
            assertThat(migrationCount(connection, "1")).isEqualTo(1);
            assertThat(migrationCount(connection, "1000")).isZero();
        }
    }

    @Test
    void concurrentUpdatesSerializeOnThePessimisticLock() throws Exception {
        insertDeposit(1, "basic", LocalDate.of(2024, 1, 15), "1000.00");
        postUpdate("2024-02-15").then().statusCode(200);
        postUpdate("2024-02-15").then().statusCode(200);
        double sequential = currentBalance(1);
        assertThat(sequential).isEqualTo(1001.66);

        resetDepositTo(1, "1000.00");
        assertThat(currentBalance(1)).isEqualTo(1000.00);

        List<Integer> statuses = postConcurrentlyTwice("2024-02-15");

        assertThat(statuses).containsExactlyInAnyOrder(200, 200);
        assertThat(currentBalance(1)).isEqualTo(sequential);
    }

    @Test
    void bothEndpointsReturnInsertedDepositsInAscendingIdOrder() throws SQLException {
        execute("""
                INSERT INTO "timeDeposits"
                    ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                VALUES (10, 'premium', CURRENT_DATE - 200, NULL, 4000.00),
                       (3, 'student', CURRENT_DATE - 45, NULL, 2000.00),
                       (7, 'premium', CURRENT_DATE - 45, NULL, 5000.00),
                       (1, 'basic', CURRENT_DATE - 30, NULL, 1000.00),
                       (9, 'basic', CURRENT_DATE - 100, NULL, 3000.00),
                       (2, 'basic', CURRENT_DATE - 31, NULL, 1000.00),
                       (5, 'student', CURRENT_DATE - 366, NULL, 2000.00),
                       (8, 'unknown', CURRENT_DATE - 100, NULL, 750.00),
                       (4, 'student', CURRENT_DATE - 365, NULL, 2000.00),
                       (6, 'premium', CURRENT_DATE - 46, NULL, 5000.00)
                """);

        JsonPath listed = given().when().get(GET_PATH).then().statusCode(200).extract().jsonPath();
        assertThat(listed.getList("id")).isEqualTo(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));

        JsonPath updated = given().when().post(UPDATE_PATH).then().statusCode(200).extract().jsonPath();
        assertThat(updated.getList("id")).isEqualTo(List.of(1, 2, 3, 4, 5, 6, 7, 8, 9, 10));
    }

    @Test
    void unknownPlanIsReturnedAndNeverEarnsInterest() throws SQLException {
        insertDeposit(1, "unknown", LocalDate.of(2024, 1, 1), "750.00");

        JsonPath listed = given().when().get(GET_PATH).then().statusCode(200).extract().jsonPath();
        assertThat(listed.getString("[0].planType")).isEqualTo("unknown");

        JsonPath updated = postUpdate("2024-02-15").then().statusCode(200).extract().jsonPath();
        assertThat(updated.getDouble("[0].balance")).isEqualTo(750.00);
        assertThat(updated.getString("[0].lastInterestAppliedDate")).isNull();
        assertThat(currentBalance(1)).isEqualTo(750.00);
    }

    private static Response postUpdate(String date) {
        return given().queryParam("date", date).when().post(UPDATE_PATH);
    }

    private static List<Integer> postConcurrentlyTwice(String date) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        try {
            List<Future<Integer>> responses = new ArrayList<>();
            for (int i = 0; i < 2; i++) {
                responses.add(pool.submit(() -> {
                    ready.countDown();
                    start.await();
                    return given().queryParam("date", date).when().post(UPDATE_PATH).statusCode();
                }));
            }
            assertThat(ready.await(10, TimeUnit.SECONDS)).isTrue();
            start.countDown();

            List<Integer> statuses = new ArrayList<>();
            for (Future<Integer> response : responses) {
                statuses.add(response.get(30, TimeUnit.SECONDS));
            }
            return statuses;
        } finally {
            pool.shutdownNow();
        }
    }

    private static void truncate() throws SQLException {
        execute("TRUNCATE TABLE \"withdrawals\", \"timeDeposits\" RESTART IDENTITY CASCADE");
    }

    private static void insertDeposit(int id, String planType, LocalDate openedDate, String balance)
            throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO "timeDeposits"
                         ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance")
                     VALUES (?, ?, ?, NULL, ?)
                     """)) {
            statement.setInt(1, id);
            statement.setString(2, planType);
            statement.setObject(3, openedDate);
            statement.setBigDecimal(4, new BigDecimal(balance));
            statement.executeUpdate();
        }
    }

    private static void insertWithdrawal(int id, int depositId, String amount, LocalDate date)
            throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             PreparedStatement statement = connection.prepareStatement("""
                     INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date")
                     VALUES (?, ?, ?, ?)
                     """)) {
            statement.setInt(1, id);
            statement.setInt(2, depositId);
            statement.setBigDecimal(3, new BigDecimal(amount));
            statement.setObject(4, date);
            statement.executeUpdate();
        }
    }

    private static void resetDepositTo(int id, String balance) throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "UPDATE \"timeDeposits\" SET \"balance\" = ?, \"lastInterestAppliedDate\" = NULL WHERE \"id\" = ?")) {
            statement.setBigDecimal(1, new BigDecimal(balance));
            statement.setInt(2, id);
            statement.executeUpdate();
        }
    }

    private static double currentBalance(int id) throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT \"balance\" FROM \"timeDeposits\" WHERE \"id\" = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getBigDecimal("balance").doubleValue();
            }
        }
    }

    private static LocalDate currentLastInterestAppliedDate(int id) throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             PreparedStatement statement = connection.prepareStatement(
                     "SELECT \"lastInterestAppliedDate\" FROM \"timeDeposits\" WHERE \"id\" = ?")) {
            statement.setInt(1, id);
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getObject("lastInterestAppliedDate", LocalDate.class);
            }
        }
    }

    private static boolean tableExists(DatabaseMetaData metadata, String table) throws SQLException {
        try (ResultSet tables = metadata.getTables(null, "public", table, new String[]{"TABLE"})) {
            return tables.next();
        }
    }

    private static int migrationCount(Connection connection, String version) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT count(*) FROM \"flyway_schema_history\" WHERE \"version\" = ?")) {
            statement.setString(1, version);
            try (ResultSet result = statement.executeQuery()) {
                assertThat(result.next()).isTrue();
                return result.getInt(1);
            }
        }
    }

    private static void execute(String sql) throws SQLException {
        try (Connection connection = PostgresTestResource.openConnection();
             Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }
}
