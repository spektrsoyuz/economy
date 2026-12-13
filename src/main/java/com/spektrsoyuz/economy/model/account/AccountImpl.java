package com.spektrsoyuz.economy.model.account;

import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.transaction.Transaction;
import com.spektrsoyuz.economy.model.transaction.Transactor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;
import org.jetbrains.annotations.NotNull;

import java.math.BigDecimal;
import java.util.Map;
import java.util.UUID;
import java.util.function.Consumer;

/**
 * Model implementation for an {@link Account}.
 *
 * @since 1.0.0
 */
@Getter
public final class AccountImpl implements Account {

    @Getter(onMethod = @__(@Override))
    private final UUID id;

    @Getter(onMethod = @__(@Override))
    private final AccountType type;

    @Getter(onMethod = @__(@Override))
    private final Map<String, BigDecimal> balances;

    @Getter(onMethod = @__(@Override))
    @Setter(onMethod = @__(@Override))
    private String name;

    @Getter(onMethod = @__(@Override))
    @Setter(onMethod = @__(@Override))
    private boolean frozen;
    @Getter(onMethod = @__(@Override))
    @Setter(onMethod = @__(@Override))
    private boolean autoDeposit;

    @Getter(onMethod = @__(@Override))
    @Setter(onMethod = @__(@Override))
    private boolean autoWithdraw;

    private final Consumer<Account> accountConsumer;
    private final Consumer<Transaction> transactionConsumer;

    // Constructor
    @Builder
    public AccountImpl(
            final EconomyPlugin plugin,
            final UUID id,
            final AccountType type,
            final String name,
            final Map<String, BigDecimal> balances,
            final Boolean frozen,
            final Boolean autoDeposit,
            final Boolean autoWithdraw
    ) {
        this.id = id;
        this.type = type;
        this.name = name;
        this.balances = balances;
        this.frozen = frozen != null && frozen;
        this.autoDeposit = autoDeposit != null && autoDeposit;
        this.autoWithdraw = autoWithdraw != null && autoWithdraw;

        this.accountConsumer = plugin.getAccountRepository()::saveAccount; // plugin.getAccountQueueTask()::queue;
        this.transactionConsumer = plugin.getTransactionRepository()::saveTransaction; // plugin.getTransactionQueueTask()::queue;
    }

    // Returns the display name of the account
    public @NotNull String getDisplayName() {
        if (this.name.equals("tax")) {
            return "Server (tax)";
        }

        if (this.name.startsWith("town-")) {
            return this.name
                    .replaceFirst("town-", "")
                    .replace("_", " ");
        }

        if (this.name.startsWith("nation-")) {
            return this.name
                    .replaceFirst("nation-", "")
                    .replace("_", " ");
        }

        return this.name;
    }

    // Adds the account to save queue
    @Override
    public void save() {
        this.accountConsumer.accept(this);
    }

    // Adds a transaction to the save queue
    @Override
    public void saveTransaction(final String currency,
                                final BigDecimal amount,
                                final Transactor transactor) {
        final Transaction transaction = new Transaction(this.id, this.name, currency, amount, transactor);

        this.transactionConsumer.accept(transaction);
    }

}
