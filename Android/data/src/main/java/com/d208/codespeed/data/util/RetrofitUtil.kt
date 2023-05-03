package com.d208.codespeed.data.util

import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

/**
 * File을 MultpartBody.Part로 변경
 * @param partName - 서버에서 지정한 멀티파트의 이름입니다.
 * @param file - 멀티파트로 변환하고 싶은 파일입니다.
 * */
fun getMultipartData(partName : String, file : File?): MultipartBody.Part? {
    return file?.let {
        val mediaType = "image/*".toMediaTypeOrNull()
        val requestFile = file.asRequestBody(mediaType)
        MultipartBody.Part.createFormData(partName, file.name, requestFile)
    }
}