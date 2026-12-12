/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.data;

import com.spektrsoyuz.economy.model.transaction.Transaction;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

/**
 * Data access object (DAO) for a {@link Transaction}.
 *
 * @since 1.0.0
 */
public interface TransactionDAO {

    // Creates the transactions log table if it does not already exist
    @SqlUpdate("""
            CREATE TABLE IF NOT EXISTS economy_transactions (
                id INT NOT NULL AUTO_INCREMENT PRIMARY KEY,
                timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                account_id VARCHAR(36) NOT NULL,
                account_name TEXT NOT NULL,
                currency_type TEXT NOT NULL,
                amount DECIMAL(10,2) NOT NULL,
                transactor TEXT NOT NULL
            )""")
    void createTransactionsTable();

    // Saves a transaction record to the database
    @SqlUpdate("""
            INSERT INTO economy_transactions (account_id, account_name, currency_type, amount, transactor)
            VALUES (:accountId, :accountName, :currencyType, :amount, :transactor)
            """)
    void saveTransaction(@Bind("accountId") final String accountId,
                         @Bind("accountName") final String accountName,
                         @Bind("currencyType") final String currencyType,
                         @Bind("amount") final double amount,
                         @Bind("transactor") final String transactor);

    // Expires transaction records from the database
    @SqlUpdate("DELETE FROM economy_transactions WHERE timestamp < DATE_SUB(NOW(), INTERVAL :days DAY)")
    void expireTransactions(@Bind("days") final int days);

}
