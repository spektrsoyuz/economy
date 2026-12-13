/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.config;

import com.spektrsoyuz.configadapter.config.Config;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;
import org.spongepowered.configurate.objectmapping.ConfigSerializable;
import org.spongepowered.configurate.objectmapping.meta.Comment;

/**
 * Config class for the primary config.
 *
 * @since 1.0.0
 */
@Getter
@Setter
@Accessors(fluent = true)
@ConfigSerializable
public class PrimaryConfig extends Config {

    @Comment("Enable debug mode")
    private boolean debug = false;

    @Comment("Command prefix for localized messages")
    private String prefix = "<color:#f6bd60>Economy</color> <white>»</white>";

    @Comment("Database configuration")
    private DatabaseConfig database = new DatabaseConfig();

    @Comment("Plugin configuration")
    private OptionsConfig options = new OptionsConfig();

    @Comment("Currency configuration")
    private CurrencyConfig currency = new CurrencyConfig();

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class DatabaseConfig {

        @Comment("Provider: sqlite (default), mariadb")
        private String provider = "sqlite";

        @Comment("SQLite filename (only used if provider = \"sqlite\")")
        private String filename = "basics.db";

        @Comment("MariaDB settings (only used if provider = \"mariadb\")")
        private MariaDB mariadb = new MariaDB();

        @Getter
        @Setter
        @Accessors(fluent = true)
        @ConfigSerializable
        public static class MariaDB {

            private String host = "127.0.0.1";

            private int port = 3306;

            private String database = "basics";

            private String username = "username";

            private String password = "";

            private String jdbcUrlParameters = "?allowPublicKeyRetrieval=true&useSSL=false&serverTimezone=UTC";

        }

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class OptionsConfig {

        @Comment("Enable account expiration")
        private boolean accountExpiration = true;

        @Comment("Account expiration duration in days")
        private int accountExpirationDuration = 30;

        @Comment("Enable transaction expiration")
        private boolean transactionExpiration = true;

        @Comment("Transaction expiration duration in days")
        private int transactionExpirationDuration = 30;

    }

    @Getter
    @Setter
    @Accessors(fluent = true)
    @ConfigSerializable
    public static class CurrencyConfig {

        private String name = "crowns";

        private String namePlural = "crowns";

        private String nameSingular = "crown";

        private double startingBalance = 0.0;

        private String symbol = "";

    }

}
