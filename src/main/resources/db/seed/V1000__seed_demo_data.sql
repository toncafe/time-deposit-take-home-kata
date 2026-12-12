INSERT INTO "timeDeposits" ("id", "planType", "openedDate", "lastInterestAppliedDate", "balance") VALUES
    (1, 'basic', CURRENT_DATE - 30, NULL, 1000.00),
    (2, 'basic', CURRENT_DATE - 31, NULL, 1000.00),
    (3, 'student', CURRENT_DATE - 45, NULL, 2000.00),
    (4, 'student', CURRENT_DATE - 365, NULL, 2000.00),
    (5, 'student', CURRENT_DATE - 366, NULL, 2000.00),
    (6, 'premium', CURRENT_DATE - 46, NULL, 5000.00),
    (7, 'premium', CURRENT_DATE - 45, NULL, 5000.00),
    (8, 'unknown', CURRENT_DATE - 100, NULL, 750.00),
    (9, 'basic', CURRENT_DATE - 100, NULL, 3000.00),
    (10, 'premium', CURRENT_DATE - 200, NULL, 4000.00);

INSERT INTO "withdrawals" ("id", "timeDepositId", "amount", "date") VALUES
    (1, 9, 100.00, CURRENT_DATE - 50),
    (2, 9, 250.00, CURRENT_DATE - 20),
    (3, 10, 500.00, CURRENT_DATE - 10);

SELECT setval('"timeDeposits_id_seq"', (SELECT MAX("id") FROM "timeDeposits"), true);
SELECT setval('"withdrawals_id_seq"', (SELECT MAX("id") FROM "withdrawals"), true);
