package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "build_records")
data class BuildRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val projectId: Long,
    val appName: String,
    val packageName: String,
    val versionName: String,
    val versionCode: Int,
    val appType: String,
    val signedApkPath: String,
    val unsignedApkPath: String,
    val studioZipPath: String,
    val apkSizeBytes: Long,
    val buildDurationMs: Long,
    val sha256Checksum: String,
    val isSigned: Boolean = true,
    val builtAt: Long = System.currentTimeMillis()
)
