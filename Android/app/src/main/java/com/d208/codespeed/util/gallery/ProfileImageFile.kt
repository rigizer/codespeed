package com.d208.codespeed.util.gallery

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream

/**
 * 사진 선택기에서 고른 이미지를 업로드할 수 있도록 앱 캐시에 복사
 * (선택기가 주는 Uri는 파일 경로로 바꿀 수 없으므로 스트림으로 읽음)
 * */
object ProfileImageFile {
    // 서버의 업로드 제한 (10MB)
    private const val MAX_SIZE = 10_485_760L
    private const val DIRECTORY = "profile_image"
    private const val DEFAULT_NAME = "profile.jpg"

    /**
     * @return 복사한 파일, 업로드 제한보다 크면 null
     * @throws IOException 이미지를 읽을 수 없는 경우
     * */
    suspend fun copyFrom(context: Context, uri: Uri): File? = withContext(Dispatchers.IO) {
        // 이름이 같은 다른 이미지가 Glide 캐시와 겹치지 않도록 매번 새 폴더에 저장
        val root = File(context.cacheDir, DIRECTORY).apply { deleteRecursively() }
        val directory = File(root, System.nanoTime().toString())
        if (!directory.mkdirs()) throw IOException("이미지를 저장할 폴더를 만들 수 없습니다.")

        val file = File(directory, getFileName(context, uri))
        try {
            val input = context.contentResolver.openInputStream(uri)
                ?: throw IOException("이미지를 열 수 없습니다.")
            val isCopied = input.use { source ->
                file.outputStream().use { target -> source.copyWithin(target, MAX_SIZE) }
            }
            if (isCopied) file else null.also { root.deleteRecursively() }
        } catch (e: SecurityException) {
            throw IOException("이미지를 읽을 권한이 없습니다.", e)
        }
    }

    private fun getFileName(context: Context, uri: Uri): String {
        val name = context.contentResolver
            .query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor -> if (cursor.moveToFirst()) cursor.getString(0) else null }

        // 다른 앱이 준 이름이므로 경로로 해석될 수 있는 문자는 제거
        return name?.substringAfterLast('/')?.takeUnless { it.isBlank() || it == "." || it == ".." }
            ?: DEFAULT_NAME
    }
}

/**
 * @return limit 이하를 모두 복사했으면 true, limit을 넘으면 중단하고 false
 * */
internal fun InputStream.copyWithin(target: OutputStream, limit: Long): Boolean {
    val buffer = ByteArray(DEFAULT_BUFFER_SIZE)
    var total = 0L
    while (true) {
        val count = read(buffer)
        if (count < 0) return true
        total += count
        if (total > limit) return false
        target.write(buffer, 0, count)
    }
}
