package com.akcijehr.app.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "favorites")
data class FavoriteEntity(
    @PrimaryKey
    val dealId: Int,
    val name: String,
    val storeName: String,
    val categoryName: String,
    val emoji: String,
    val newPrice: Double,
    val oldPrice: Double,
    val validUntil: String,
    val note: String = ""
)
