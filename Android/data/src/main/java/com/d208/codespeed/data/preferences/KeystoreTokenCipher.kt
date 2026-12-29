package com.d208.codespeed.data.preferences

import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.annotation.RequiresApi
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Android Keystore에 보관한 AES 키로 토큰을 암호화/복호화 (AES-GCM)
 * Keystore의 AES 키는 API 23부터 지원됨
 * */
@RequiresApi(Build.VERSION_CODES.M)
internal class KeystoreTokenCipher {

    /**
     * @param name - 저장 항목 이름. 다른 항목의 암호문과 바꿔치기할 수 없도록 인증 데이터로 사용
     * @return "IV:암호문" 형태의 Base64 문자열
     * */
    fun encrypt(name: String, plainText: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getKey() ?: createKey())
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))
        val encrypted = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))

        return encode(cipher.iv) + SEPARATOR + encode(encrypted)
    }

    /**
     * 키가 없거나 값이 손상되면 예외 발생
     * */
    fun decrypt(name: String, encryptedText: String): String {
        val key = getKey() ?: throw IllegalStateException("토큰 암호화 키가 없습니다.")
        val parts = encryptedText.split(SEPARATOR)
        require(parts.size == 2) { "토큰 저장 형식이 올바르지 않습니다." }

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_LENGTH_BIT, decode(parts[0])))
        cipher.updateAAD(name.toByteArray(Charsets.UTF_8))

        return String(cipher.doFinal(decode(parts[1])), Charsets.UTF_8)
    }

    // 키 삭제. 다음 암호화 시 새로 생성됨
    fun deleteKey() {
        loadKeyStore().deleteEntry(KEY_ALIAS)
    }

    private fun loadKeyStore(): KeyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }

    private fun getKey(): SecretKey? = loadKeyStore().getKey(KEY_ALIAS, null) as? SecretKey

    private fun createKey(): SecretKey {
        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(KEY_SIZE_BIT)
            .build()

        return KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
            .apply { init(spec) }
            .generateKey()
    }

    private fun encode(bytes: ByteArray): String = Base64.encodeToString(bytes, Base64.NO_WRAP)

    private fun decode(text: String): ByteArray = Base64.decode(text, Base64.NO_WRAP)

    companion object {
        private const val KEYSTORE = "AndroidKeyStore"
        private const val KEY_ALIAS = "codespeed_auth_token"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val KEY_SIZE_BIT = 256
        private const val TAG_LENGTH_BIT = 128
        private const val SEPARATOR = ":"
    }
}
