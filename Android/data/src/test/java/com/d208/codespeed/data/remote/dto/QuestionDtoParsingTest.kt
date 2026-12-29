package com.d208.codespeed.data.remote.dto

import com.d208.codespeed.data.remote.dto.question.AnswerContentResponseDto
import com.d208.codespeed.data.remote.dto.question.BestAnswerResponseDto
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// 백엔드 AnswerResponseDTO의 boolean isX 필드는 JSON에서 x로 내려온다.
class QuestionDtoParsingTest {
    private val gson = Gson()

    private fun answerJson(writer: Boolean, deleted: Boolean, like: Boolean) = """
        {"id":1,"memberNickname":"닉네임","profileImg":"https://example.com/a.png","questionId":2,
         "content":"답변","likeCnt":3,"writer":$writer,"deleted":$deleted,"like":$like}
    """.trimIndent()

    @Test
    fun bestAnswer_mapsBooleanFields() {
        val type = object : TypeToken<BaseResponse<BestAnswerResponseDto?>>() {}.type
        val response: BaseResponse<BestAnswerResponseDto?> = gson.fromJson(
            """{"status":200,"statusName":"OK","message":"","timestamp":1,"data":${answerJson(true, false, true)}}""",
            type
        )

        assertEquals(200, response.code)
        assertEquals(1, response.result?.id)
        assertEquals(true, response.result?.isWriter)
        assertEquals(false, response.result?.isDeleted)
        assertEquals(true, response.result?.isLike)
    }

    @Test
    fun bestAnswer_isNullWhenNoAnswer() {
        val type = object : TypeToken<BaseResponse<BestAnswerResponseDto?>>() {}.type
        val response: BaseResponse<BestAnswerResponseDto?> = gson.fromJson(
            """{"status":200,"statusName":"OK","message":"","timestamp":1,"data":null}""",
            type
        )

        assertNull(response.result)
    }

    @Test
    fun answerContent_mapsBooleanFields() {
        val answer = gson.fromJson(answerJson(false, true, false), AnswerContentResponseDto::class.java)

        assertFalse(answer.isWriter)
        assertTrue(answer.isDeleted)
        assertFalse(answer.isLike)
    }
}
