package com.example.engine

import android.content.Context
import com.example.data.model.KeystoreInfo
import java.io.File
import java.security.KeyFactory
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PrivateKey
import java.security.spec.PKCS8EncodedKeySpec
import java.util.Base64

class KeystoreManager(private val context: Context) {

    private val keystoreDir: File
        get() = File(context.filesDir, "keystores").apply { if (!exists()) mkdirs() }

    private val releasePrivateKeyFile: File get() = File(keystoreDir, "mrvn_release_private.der")
    private val releasePublicKeyFile: File get() = File(keystoreDir, "mrvn_release_public.der")
    private val debugPrivateKeyFile: File get() = File(keystoreDir, "mrvn_debug_private.der")
    private val debugPublicKeyFile: File get() = File(keystoreDir, "mrvn_debug_public.der")
    private val metaFile: File get() = File(keystoreDir, "keystore_meta.txt")

    fun ensureKeystores(): KeystoreInfo {
        if (!releasePrivateKeyFile.exists() || !releasePublicKeyFile.exists() || !debugPrivateKeyFile.exists()) {
            return regenerateKeystores()
        }
        val pubBytes = releasePublicKeyFile.readBytes()
        val sha256 = fingerprint(pubBytes, "SHA-256")
        val sha1 = fingerprint(pubBytes, "SHA-1")
        val createdAt = releasePrivateKeyFile.lastModified()
        return KeystoreInfo(
            debugAlias = "mrvn_debug_key",
            releaseAlias = "mrvn_release_key",
            algorithm = "RSA 2048-bit (SHA256withRSA)",
            sha256Fingerprint = sha256,
            sha1Fingerprint = sha1,
            subjectDn = "CN=Marvin Codillo, O=MRVN AI Studio, C=PH",
            createdAt = createdAt,
            keystorePath = keystoreDir.absolutePath
        )
    }

    fun regenerateKeystores(): KeystoreInfo {
        val generator = KeyPairGenerator.getInstance("RSA")
        generator.initialize(2048)

        val releasePair = generator.generateKeyPair()
        releasePrivateKeyFile.writeBytes(releasePair.private.encoded)
        releasePublicKeyFile.writeBytes(releasePair.public.encoded)

        val debugPair = generator.generateKeyPair()
        debugPrivateKeyFile.writeBytes(debugPair.private.encoded)
        debugPublicKeyFile.writeBytes(debugPair.public.encoded)

        val sha256 = fingerprint(releasePair.public.encoded, "SHA-256")
        val sha1 = fingerprint(releasePair.public.encoded, "SHA-1")
        val pemNotice = """
            |MRVN APK BUILDER PRO - AUTO-GENERATED KEYSTORE
            |Subject: CN=Marvin Codillo, O=MRVN AI Studio, C=PH
            |Debug Alias: mrvn_debug_key
            |Release Alias: mrvn_release_key
            |Algorithm: RSA 2048-bit / SHA256withRSA
            |SHA-256: $sha256
            |SHA-1: $sha1
            |---BEGIN RELEASE PUBLIC KEY---
            |${Base64.getEncoder().encodeToString(releasePair.public.encoded)}
            |---END RELEASE PUBLIC KEY---
        """.trimMargin()
        metaFile.writeText(pemNotice)

        return KeystoreInfo(
            debugAlias = "mrvn_debug_key",
            releaseAlias = "mrvn_release_key",
            algorithm = "RSA 2048-bit (SHA256withRSA)",
            sha256Fingerprint = sha256,
            sha1Fingerprint = sha1,
            subjectDn = "CN=Marvin Codillo, O=MRVN AI Studio, C=PH",
            createdAt = System.currentTimeMillis(),
            keystorePath = keystoreDir.absolutePath
        )
    }

    fun loadReleasePrivateKey(): PrivateKey {
        ensureKeystores()
        val bytes = releasePrivateKeyFile.readBytes()
        return KeyFactory.getInstance("RSA").generatePrivate(PKCS8EncodedKeySpec(bytes))
    }

    fun loadReleasePublicKeyEncoded(): ByteArray {
        ensureKeystores()
        return releasePublicKeyFile.readBytes()
    }

    private fun fingerprint(bytes: ByteArray, algorithm: String): String {
        val digest = MessageDigest.getInstance(algorithm).digest(bytes)
        return digest.joinToString(":") { "%02X".format(it) }
    }
}
