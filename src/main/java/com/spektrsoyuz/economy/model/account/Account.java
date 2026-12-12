/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.account;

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

    // Returns the name
    @NotNull
    String getName();

    // Returns the balances
    @NotNull
    Map<String, BigDecimal> getBalances();

    // Returns whether the account is frozen
    boolean isFrozen();

    // Returns whether auto deposit is enabled
    boolean isAutoDeposit();

    // Returns whether auto withdraw is enabled
    boolean isAutoWithdraw();

}
