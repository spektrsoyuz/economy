/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.data;

import com.spektrsoyuz.economy.model.account.Account;
import org.jdbi.v3.sqlobject.customizer.Bind;
import org.jdbi.v3.sqlobject.statement.SqlQuery;
import org.jdbi.v3.sqlobject.statement.SqlUpdate;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * Data access object (DAO) for a {@link Account}.
 *
 * @since 1.0.0
 */
public interface AccountDAO {

    // Creates the primary accounts table if it does not already exist
    @SqlUpdate("""
            CREATE TABLE IF NOT EXISTS economy_accounts (
                id VARCHAR(36) NOT NULL UNIQUE PRIMARY KEY,
                timestamp TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                type TEXT NOT NULL,
                name TEXT NOT NULL,
                balance DECIMAL(10,2) NOT NULL,
                frozen BOOLEAN NOT NULL,
                auto_deposit BOOLEAN NOT NULL,
                auto_withdraw BOOLEAN NOT NULL
            )""")
    void createAccountsTable();

    // Saves an account record in the database
    @SqlUpdate("""
            INSERT INTO economy_accounts (id, name, type, balance, frozen, auto_deposit, auto_withdraw)
            VALUES (:id, :name, :type, :balance, :frozen, :autoDeposit, :autoWithdraw)
            ON DUPLICATE KEY UPDATE
                name = :name,
                type = :type,
                balance = :balances,
                frozen = :frozen,
                auto_deposit = :autoDeposit,
                auto_withdraw = :autoWithdraw;
            """)
    void saveAccount(@Bind("id") final String id,
                     @Bind("name") final String name,
                     @Bind("type") final String type,
                     @Bind("balance") final BigDecimal balance,
                     @Bind("frozen") final boolean frozen,
                     @Bind("autoDeposit") final boolean autoDeposit,
                     @Bind("autoWithdraw") final boolean autoWithdraw);

    // Deletes an account record from the database
    @SqlUpdate("DELETE FROM economy_accounts WHERE id = :id")
    void deleteAccount(@Bind("id") final String id);

    // Expires account records from the database
    @SqlUpdate("DELETE FROM economy_accounts WHERE timestamp < DATE_SUB(NOW(), INTERVAL :days DAY)")
    void expireAccounts(@Bind("days") final int days);

    // Retrieves an account record from the database by its UUID
    @SqlQuery("SELECT id, type, name, balance, frozen, auto_deposit, auto_withdraw FROM economy_accounts WHERE id = :id")
    Optional<Account> getAccountById(@Bind("id") final String id);

    // Retrieves an account record from the database by its name
    @SqlQuery("SELECT id, type, name, balance, frozen, auto_deposit, auto_withdraw FROM economy_accounts WHERE name = :name")
    Optional<Account> getAccountByName(@Bind("name") final String name);

    // Retrieves all account records from the database
    @SqlQuery("SELECT id, type, name, balance, frozen, auto_deposit, auto_withdraw FROM economy_accounts")
    List<Account> getAllAccounts();

}
