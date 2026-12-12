/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.controller;

import com.spektrsoyuz.configadapter.config.ConfigManager;
import com.spektrsoyuz.configadapter.locale.Messages;
import com.spektrsoyuz.economy.Constants;
import com.spektrsoyuz.economy.EconomyPlugin;
import com.spektrsoyuz.economy.model.config.PrimaryConfig;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;

import java.util.Locale;

/**
 * Controller class for config files.
 *
 * @since 1.0.0
 */
@RequiredArgsConstructor
public final class ConfigController {

    private final EconomyPlugin plugin;

    @Getter
    private PrimaryConfig primaryConfig;

    @Getter
    private Messages messages;

    // Initializes the controller
    public void init() {
        this.primaryConfig = ConfigManager.create(this.plugin, Constants.CONFIG_PRIMARY, PrimaryConfig.class, config -> {
            config.saveDefaults();
            config.load();
        });

        this.messages = new Messages(this.plugin);
        this.messages.addPlaceholder(Placeholder.parsed("prefix", this.primaryConfig.prefix()));
        this.messages.addLocale(Locale.US);
        this.messages.addLocale(Locale.GERMANY);
    }

}
