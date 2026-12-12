/**
 * Copyright (c) 2026 SpektrSoyuz. All rights reserved.
 */
package com.spektrsoyuz.economy.model.transaction;

/**
 * Model enum for an economy transactor.
 *
 * @since 1.0.0
 */
public enum Transactor {

    // Transaction was performed by the VaultUnlocked API
    VAULT,

    // Transaction was performed by a player
    PLAYER,

    // Transaction was performed by the server (plugin)
    SERVER

}
