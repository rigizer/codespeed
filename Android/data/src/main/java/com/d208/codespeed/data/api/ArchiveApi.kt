package com.d208.codespeed.data.api

import com.d208.codespeed.data.remote.dto.BaseResponse
import com.d208.codespeed.data.remote.dto.archive.ArchiveResponseDto
import retrofit2.http.GET
import retrofit2.http.Path

interface ArchiveApi {
    @GET("interview/{category}/{page}/{rowPerPage}")
    suspend fun getCsArchive(@Path("category") category: Int, @Path("page") page: Int, @Path("rowPerPage") rowPerPage: Int): BaseResponse<ArchiveResponseDto>
}