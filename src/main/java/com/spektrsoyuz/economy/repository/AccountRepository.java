/*
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.repository;

import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.account.Account;
import com.spektrsoyuz.economy.model.config.PrimaryConfig;
import com.spektrsoyuz.economy.model.data.AccountDAO;
import lombok.RequiredArgsConstructor;
import org.jetbrains.annotations.NotNull;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;

/**
 * Repository for persisting and querying {@link Account} records.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class AccountRepository {

    private final EconomyPlugin plugin;

    // Initializes the repository
    public void init() {
        final PrimaryConfig.OptionsConfig optionsConfig = this.plugin.getConfigController().getPrimaryConfig().options();

        this.plugin.getDataController().getJdbi().useExtension(AccountDAO.class, dao -> {
            dao.createAccountsTable();

            if (optionsConfig.accountExpiration()) {
                // Expire accounts
                dao.expireAccounts(optionsConfig.accountExpirationDuration());
            }
        });
    }

    // Asynchronously saves an account to the database
    public void saveAccount(final @NotNull Account account) {
        CompletableFuture.runAsync(() -> {
            final String balancesJson = this.plugin.getGson().toJson(account.getBalances());

            this.plugin.getDataController().getJdbi().useExtension(AccountDAO.class, dao ->
                    dao.saveAccount(
                            account.getId().toString(),
                            account.getType().toString(),
                            account.getName(),
                            balancesJson,
                            account.isFrozen(),
                            account.isAutoDeposit(),
                            account.isAutoWithdraw()
                    )
            );
        }, this.plugin.getDataController().getExecutor()).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error saving account '{}'", account.getId(), ex);
            return null;
        });
    }

    // Asynchronously deletes an account by its UUID
    public void deleteAccount(final @NotNull UUID id) {
        CompletableFuture.runAsync(() -> this.plugin.getDataController().getJdbi().useExtension(AccountDAO.class, dao ->
                dao.deleteAccount(id.toString())
        ), this.plugin.getDataController().getExecutor()).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error deleting account '{}'", id, ex);
            return null;
        });
    }

    // Asynchronously retrieves an account by its UUID
    public @NotNull CompletableFuture<Optional<Account>> queryAccount(final @NotNull UUID id) {
        return CompletableFuture.supplyAsync(() ->
                this.plugin.getDataController().getJdbi().withExtension(AccountDAO.class, dao ->
                        dao.getAccountById(id.toString())
                ), this.plugin.getDataController().getExecutor()
        ).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error querying account by UUID: {}", id, ex);
            return Optional.empty();
        });
    }

    // Asynchronously retrieves an account by its name
    public @NotNull CompletableFuture<Optional<Account>> queryAccount(final @NotNull String name) {
        return CompletableFuture.supplyAsync(() ->
                this.plugin.getDataController().getJdbi().withExtension(AccountDAO.class, dao ->
                        dao.getAccountByName(name)
                ), this.plugin.getDataController().getExecutor()
        ).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error querying account by name: {}", name, ex);
            return Optional.empty();
        });
    }

    // Asynchronously retrieves all accounts from the database
    public @NotNull CompletableFuture<List<Account>> queryAllAccounts() {
        return CompletableFuture.supplyAsync(() ->
                        this.plugin.getDataController().getJdbi().withExtension(AccountDAO.class, AccountDAO::getAllAccounts),
                this.plugin.getDataController().getExecutor()
        ).exceptionally(ex -> {
            this.plugin.getComponentLogger().error("Error querying all accounts", ex);
            return List.of();
        });
    }

}