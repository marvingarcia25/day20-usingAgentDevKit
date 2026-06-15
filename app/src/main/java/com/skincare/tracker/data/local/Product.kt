package com.skincare.tracker.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

/** A skincare product the user owns or has used as part of their routine. */
@Entity(tableName = "products")
data class Product(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val brand: String? = null,
    val category: ProductCategory,
    val ingredients: List<String> = emptyList(),
    val notes: String? = null,
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)
