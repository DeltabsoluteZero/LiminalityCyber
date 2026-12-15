package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "watchlist_items")
data class WatchlistItemEntity(
    @PrimaryKey val id: String,
    val codename: String,
    val title: String,
    val patchStatus: String,
    val severity: String,
    val cvssScore: Double?,
    val fixedVersionsText: String,
    val thingsToAvoidSummary: String,
    val isActivelyExploited: Boolean,
    val canGrantRoot: Boolean = false,
    val rootAccessReason: String = "",
    val userNote: String = "",
    val lastCheckedAt: Long = System.currentTimeMillis(),
    val addedAt: Long = System.currentTimeMillis()
)
