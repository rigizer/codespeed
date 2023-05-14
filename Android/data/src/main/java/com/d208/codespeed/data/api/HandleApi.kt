package com.d208.codespeed.data.api

import android.util.Log
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.NetworkResult
import com.d208.codespeed.domain.model.token.JwtResponseModel

internal inline fun <T> handleApi(transform: () -> T) =
    try {
        NetworkResult.Success(transform.invoke())
    } catch (e: Exception) {
        when (e) {
            is InternalServerErrorException -> NetworkResult.Error(InternalServerErrorException(e.cause, 500, e.message))
            is ServerNotFoundException -> NetworkResult.Error(ServerNotFoundException(e.cause, 404, e.message))
            else -> NetworkResult.Error(e)
        }
    }
