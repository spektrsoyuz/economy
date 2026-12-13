package com.spektrsoyuz.economy.controller;

import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.account.Account;
import com.spektrsoyuz.economy.model.account.AccountImpl;
import com.spektrsoyuz.economy.model.account.AccountType;
import lombok.RequiredArgsConstructor;
import org.bukkit.entity.Player;

import java.math.BigDecimal;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Controller class for economy accounts.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class AccountController {

    private final EconomyPlugin plugin;

    private final Map<UUID, Account> accounts = new ConcurrentHashMap<>();
    private final Map<UUID, Long> soundCooldowns = new HashMap<>();

    // Initializes the controller
    public void init() {
        this.plugin.getComponentLogger().info("Loading accounts into cache");

        // Load accounts
        this.loadAccounts().join();
        this.plugin.getComponentLogger().info("Loaded {} accounts into cache", this.accounts.size());
    }

    // Returns an account by its UUID
    public Optional<Account> getAccount(final UUID id) {
        return Optional.ofNullable(this.accounts.get(id));
    }

    // Returns an account by a Player
    public Optional<Account> getAccount(final Player player) {
        return this.getAccount(player.getUniqueId());
    }

    // Returns an account by its name
    public Optional<Account> getAccount(final String name) {
        for (final Account account : this.accounts.values()) {
            if (account.getName().equals(name)) {
                // Return the account if found
                return Optional.of(account);
            }
        }

        return Optional.empty();
    }

    // Returns a player account by its UUID
    public Optional<Account> getPlayerAccount(final UUID id) {
        final var playerAccounts = this.accounts.entrySet().stream()
                .filter(entry -> entry.getValue().getType() == AccountType.PLAYER)
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

        return Optional.ofNullable(playerAccounts.get(id));
    }

    // Returns a player account by a Player
    public Optional<Account> getPlayerAccount(final Player player) {
        return this.getPlayerAccount(player.getUniqueId());
    }

    // Creates a new account
    public Account createAccount(final UUID id,
                                 final AccountType type,
                                 final String name,
                                 final boolean player) {
        final Account account = AccountImpl.builder()
                .plugin(this.plugin)
                .id(id)
                .type(type)
                .name(name)
                .balances(Map.of("default", BigDecimal.ZERO))
                .build();

        // Save the account
        this.accounts.put(id, account);
        account.save();

        return account;
    }

    // Deletes an account
    public boolean deleteAccount(final UUID id) {
        this.accounts.remove(id);

        this.plugin.getAccountRepository().deleteAccount(id);
        return true;
    }

    // Loads all accounts from the database
    private CompletableFuture<Void> loadAccounts() {
        return this.plugin.getAccountRepository().queryAllAccounts().thenAccept(accounts -> {
            for (final Account account : accounts) {
                this.accounts.put(account.getId(), account);
            }
        });
    }

    // Renames an account
    public boolean renameAccount(final UUID id,
                                 final String name) {
        final Account account = this.accounts.get(id);

        if (account != null) {
            if (account.isFrozen()) {
                // Account is frozen, cannot rename
                return false;
            }

            // Save the account
            account.setName(name);
            account.save();
            return true;
        }
        return false;
    }

}
