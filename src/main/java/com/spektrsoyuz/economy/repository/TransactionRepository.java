/*
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.repository;

import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.config.PrimaryConfig;
import com.spektrsoyuz.economy.model.data.TransactionDAO;
import com.spektrsoyuz.economy.model.transaction.Transaction;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

/**
 * Repository for persisting and expiring {@link Transaction} records.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class TransactionRepository {

    private final EconomyPlugin plugin;

    // Initializes the repository
    public void init() {
        final PrimaryConfig.OptionsConfig optionsConfig = this.plugin.getConfigController().getPrimaryConfig().options();

        this.plugin.getDataController().getJdbi().useExtension(TransactionDAO.class, dao -> {
            dao.createTransactionsTable();

            if (optionsConfig.transactionExpiration()) {
                // Expire transactions
                dao.expireTransactions(optionsConfig.transactionExpirationDuration());
            }
        });
    }

    // Asynchronously saves a transaction record to the database
    public void saveTransaction(final @NotNull Transaction transaction) {
        CompletableFuture.runAsync(() -> this.plugin.getDataController().getJdbi().useExtension(TransactionDAO.class, dao ->
                dao.saveTransaction(
                        transaction.accountId().toString(),
                        transaction.accountName(),
                        transaction.currency(),
                        transaction.amount().doubleValue(),
                        transaction.transactor().toString()
                )
        ), this.plugin.getDataController().getExecutor()).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error saving transaction for account '{}'", transaction.accountId(), ex);
            return null;
        });
    }

}