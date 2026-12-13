/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.account;

import com.spektrsoyuz.economy.EconomyPlugin;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.mapper.RowMapper;
import org.jdbi.v3.core.statement.StatementContext;

import java.math.BigDecimal;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

/**
 * Data Mapper class for an {@link Account}.
 *
 * @since 26.4
 */
@RequiredArgsConstructor
public final class AccountMapper implements RowMapper<Account> {

    private final EconomyPlugin plugin;

    // Returns an Account instance from a database result set
    @Override
    public Account map(final ResultSet rs,
                       final StatementContext ctx) throws SQLException {
        final UUID id = UUID.fromString(rs.getString("id"));
        final AccountType type = AccountType.valueOf(rs.getString("type"));
        final String name = rs.getString("name");
        final BigDecimal balance = rs.getBigDecimal("balance");
        final boolean frozen = rs.getBoolean("frozen");
        final boolean autoDeposit = rs.getBoolean("auto_deposit");
        final boolean autoWithdraw = rs.getBoolean("auto_withdraw");

        // Build the account
        return AccountImpl.builder()
                .plugin(this.plugin)
                .id(id)
                .type(type)
                .name(name)
                .balance(balance)
                .frozen(frozen)
                .autoDeposit(autoDeposit)
                .autoWithdraw(autoWithdraw)
                .build();
    }

}
