package com.example.data.database

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.io.Serializable

@Entity(tableName = "documents")
data class DocumentEntity(
    @PrimaryKey val id: String,
    val name: String,
    val timestamp: Long = System.currentTimeMillis(),
    val ocrText: String? = null,
    val imagePath: String? = null, // Path to locally stored scanned JPEG
    val isFavorite: Boolean = false,
    val isTrash: Boolean = false,
    val folderId: String? = null,
    val scanFilter: String = "Original", // Original, Magic Color, HD Scan, Black & White, Grayscale, High Contrast, Auto Enhance
    val pageCount: Int = 1
) : Serializable
