package com.fruvi.garden.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "player")
data class PlayerEntity(
    @PrimaryKey val id: Int = 1,
    val name: String,
    val avatarFruit: String,
    val coins: Long,
    val xp: Long,
    val createdAt: Long,
)

@Entity(tableName = "stats")
data class StatEntity(
    @PrimaryKey val key: String,
    val value: Long,
)

@Entity(tableName = "unlocked_fruits")
data class UnlockedFruitEntity(
    @PrimaryKey val fruitId: String,
    val unlockedAt: Long,
)

/** Every reward is recorded under a unique key so it can never be granted twice. */
@Entity(tableName = "reward_ledger")
data class RewardLedgerEntity(
    @PrimaryKey val key: String,
    val coins: Int,
    val xp: Int,
    val createdAt: Long,
)

@Entity(tableName = "challenge_progress")
data class ChallengeProgressEntity(
    @PrimaryKey val level: Int,
    val bestScore: Int,
    val clearedAt: Long,
)
