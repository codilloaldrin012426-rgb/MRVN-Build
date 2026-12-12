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
    val githubRunId: Long,
    val githubRunUrl: String,
    val artifactName: String,
    val apkPath: String,
    val studioZipPath: String,
    val apkSizeBytes: Long,
    val sha256Checksum: String,
    val hasClassesDex: Boolean,
    val hasAndroidManifest: Boolean,
    val hasResourcesArsc: Boolean,
    val builtAt: Long = System.currentTimeMillis()
)
