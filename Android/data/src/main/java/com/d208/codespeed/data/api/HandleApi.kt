package com.d208.codespeed.data.api

import android.util.Log
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.token.JwtResponseModel

internal inline fun <T> handleApi(transform: () -> JwtResponseModel?) =
    try {
        NetworkResult.Success(transform.invoke())
    } catch (e: Exception) {
        Log.d("코스", "handleApi: ${e}")
        when (e) {
            is InternalServerErrorException -> NetworkResult.Error(InternalServerErrorException(e.cause, 500, e.message))
            is ServerNotFoundException -> NetworkResult.Error(ServerNotFoundException(e.cause, 404, e.message))
            else -> NetworkResult.Error(e)
        }
    }
