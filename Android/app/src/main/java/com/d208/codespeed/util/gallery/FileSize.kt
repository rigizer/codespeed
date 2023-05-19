package com.d208.codespeed.util.gallery

import android.net.Uri
import android.provider.MediaStore
import androidx.loader.content.CursorLoader
import com.d208.codespeed.ui.mypage.update_user.UpdateUserFragment
import java.io.File

object FileSize{

    // get img size
    fun getFileSize(imgUri: Uri): Boolean{
        val path = getPath(imgUri)
        if (path == ""){
            return false
        }

        val file = File(path)
        val fileSize = Integer.parseInt((file.length()).toString())
        if (fileSize > 10_485_760){
            return false
        }
        return true
    }

    // 이미지 절대경로 가져오기
    private fun getPath(uri: Uri): String{
        val data = arrayOf(MediaStore.Images.Media.DATA)
        val cursorLoader = CursorLoader(
            UpdateUserFragment.getInstance()!!.requireContext(),
            uri,
            data,
            null,
            null,
            null
        )
        val cursor = cursorLoader.loadInBackground()!!
        val idx = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA)
        cursor.moveToFirst()

        return cursor.getString(idx)
    }
}