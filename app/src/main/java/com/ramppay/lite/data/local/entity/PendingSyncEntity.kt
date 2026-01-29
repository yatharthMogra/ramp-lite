package com.ramppay.lite.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "pending_sync")
data class PendingSyncEntity(
    @PrimaryKey val id: String,
    val operation: String,
    val targetId: String,
    val payload: String,
    val createdAt: Long
)
