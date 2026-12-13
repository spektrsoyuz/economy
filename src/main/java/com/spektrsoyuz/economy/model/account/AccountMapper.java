/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.account;

import com.google.gson.reflect.TypeToken;
import com.spektrsoyuz.economy.EconomyPlugin;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;
import org.jetbrains.annotations.NotNull;

import java.lang.reflect.Type;
import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Map;
import java.util.UUID;

/**
 * Data Mapper class for an {@link Account}.
 *
 * @since 26.4
 */
@RequiredArgsConstructor
public final class AccountMapper implements RowMapper<Account> {

    private static final Type BALANCES_MAP_TYPE = new TypeToken<Map<UUID, BigDecimal>>() {
    }.getType();

    private final EconomyPlugin plugin;

    // Returns an Account instance from a database result set
    @Override
    public Account map(final ResultSet rs,
                       final StatementContext ctx) throws SQLException {
        final UUID id = UUID.fromString(rs.getString("id"));
        final AccountType type = AccountType.valueOf(rs.getString("type"));
        final String name = rs.getString("name");
        final Map<String, BigDecimal> balances = this.deserializeBalances(rs.getString("balances"));
        final boolean frozen = rs.getBoolean("frozen");
        final boolean autoDeposit = rs.getBoolean("auto_deposit");
        final boolean autoWithdraw = rs.getBoolean("auto_withdraw");

        // Build the account
        return AccountImpl.builder()
                .id(id)
                .type(type)
                .name(name)
                .balances(balances)
                .frozen(frozen)
                .autoDeposit(autoDeposit)
                .autoWithdraw(autoWithdraw)
                .build();
    }

    // Deserializes balances from a JSON string
    private @NotNull Map<String, BigDecimal> deserializeBalances(final String json) {
        if (json == null || json.isBlank()) {
            return Map.of();
        }

        final Map<String, BigDecimal> parsed = this.plugin.getGson().fromJson(json, BALANCES_MAP_TYPE);
        return parsed != null ? parsed : Map.of();
    }

}
