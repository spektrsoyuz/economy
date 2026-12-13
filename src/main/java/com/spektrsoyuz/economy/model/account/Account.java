/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.account;

import com.spektrsoyuz.economy.model.transaction.Transactor;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;

/**
 * Model interface for an economy account.
 *
 * @since 1.0.0
 */
public interface Account {

    // Returns the UUID
    @NotNull
    UUID getId();

    // Returns the type
    @NotNull
    AccountType getType();

    // Returns the name
    @NotNull
    String getName();

    // Sets the name
    void setName(@NotNull final String name);

    // Returns the display name
    @NotNull
    String getDisplayName();

    // Returns the balances
    @NotNull
    Map<String, BigDecimal> getBalances();

    // Returns whether the account is frozen
    boolean isFrozen();

    // Sets whether the account is frozen
    void setFrozen(final boolean frozen);

    // Returns whether auto deposit is enabled
    boolean isAutoDeposit();

    // Sets whether auto deposit is enabled
    void setAutoDeposit(final boolean autoDeposit);

    // Returns whether auto withdraw is enabled
    boolean isAutoWithdraw();

    // Sets whether auto withdraw is enabled
    void setAutoWithdraw(final boolean autoWithdraw);

    // Adds the account to save queue
    void save();

    // Adds a transaction to save queue
    void saveTransaction(final String currency,
                         final BigDecimal amount,
                         final Transactor transaction);

}
