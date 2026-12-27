package com.shadowguarda.velox.core.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "cached_media")
data class CachedMediaEntity(
    @PrimaryKey val id: String,
    val payloadJson: String,
    val updatedAt: Long
)

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey val mediaId: String,
    val payloadJson: String,
    val addedAt: Long
)

@Entity(tableName = "watch_history")
data class WatchHistoryEntity(
    @PrimaryKey val mediaId: String,
    val episodeId: String?,
    val episodeLabel: String,
    val positionMs: Long,
    val durationMs: Long,
    val payloadJson: String,
    val updatedAt: Long
)
