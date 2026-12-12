/*
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.controller;

import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.account.AccountMapper;
import com.spektrsoyuz.economy.model.config.PrimaryConfig;
import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.jdbi.v3.core.Jdbi;
import org.jdbi.v3.sqlobject.SqlObjectPlugin;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Controller class for managing the database connection pool.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class DataController {

    private final EconomyPlugin plugin;

    private HikariDataSource dataSource;

    @Getter
    private Jdbi jdbi;

    @Getter
    private ExecutorService executor;

    // Initializes the controller
    public void init() {
        final AtomicInteger threadCounter = new AtomicInteger(1);

        this.executor = Executors.newFixedThreadPool(4, runnable -> {
            final Thread thread = new Thread(runnable, "economy-db-" + threadCounter.getAndIncrement());
            thread.setDaemon(true);

            return thread;
        });

        final PrimaryConfig.DatabaseConfig databaseConfig = this.plugin.getConfigController().getPrimaryConfig().database();
        final HikariConfig hikariConfig = this.getHikariConfig(databaseConfig);

        try {
            this.dataSource = new HikariDataSource(hikariConfig);

            this.jdbi = Jdbi.create(this.dataSource);
            this.jdbi.installPlugin(new SqlObjectPlugin());
            this.jdbi.registerRowMapper(new AccountMapper(this.plugin));
        } catch (final Exception e) {
            // Failed to initialize database connection
            this.plugin.getComponentLogger().error("Error initializing database connection", e);
            this.plugin.getServer().getPluginManager().disablePlugin(this.plugin);
        }
    }

    // Creates the HikariCP connection pool configuration
    private @NotNull HikariConfig getHikariConfig(final PrimaryConfig.DatabaseConfig databaseConfig) {
        final HikariConfig hikariConfig = new HikariConfig();
        final var mariadb = databaseConfig.mariadb();

        final String url = String.format(
                "jdbc:mysql://%s:%s/%s",
                mariadb.host(),
                mariadb.port(),
                mariadb.database()
        );

        hikariConfig.setJdbcUrl(url);
        hikariConfig.setUsername(mariadb.username());
        hikariConfig.setPassword(mariadb.password());

        // Performance optimizations for MySQL / MariaDB
        hikariConfig.addDataSourceProperty("cachePrepStmts", "true");
        hikariConfig.addDataSourceProperty("prepStmtCacheSize", "250");
        hikariConfig.addDataSourceProperty("prepStmtCacheSqlLimit", "2048");
        hikariConfig.addDataSourceProperty("useServerPrepStmts", "true");

        return hikariConfig;
    }

    // Shuts down the async executor and closes the connection pool
    public void close() {
        if (this.executor != null && !(this.executor.isShutdown())) {
            this.executor.shutdown();

            try {
                if (!(this.executor.awaitTermination(5, TimeUnit.SECONDS))) {
                    this.executor.shutdownNow();
                }
            } catch (final InterruptedException e) {
                this.executor.shutdownNow();
                Thread.currentThread().interrupt();
            }
        }

        if (this.dataSource != null && !this.dataSource.isClosed()) {
            this.dataSource.close();
        }
    }

}