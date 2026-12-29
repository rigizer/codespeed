package com.d208.codespeed.util

import android.app.Activity
import android.content.Context
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialUnknownException
import com.d208.codespeed.R
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenParsingException

/**
 * Credential Manager를 이용한 구글 로그인
 * */
object GoogleAuthUtil {
    /**
     * 구글 계정 선택 창을 열고 서버에 보낼 idToken을 받아옴
     * @throws androidx.credentials.exceptions.GetCredentialException 취소하거나 로그인할 수 없는 경우
     * */
    suspend fun getIdToken(activity: Activity): String {
        val clientId = activity.getString(R.string.GOOGLE_CLIENT_ID)
        if (clientId.isBlank()) throw GetCredentialUnknownException("구글 클라이언트 ID가 없습니다.")

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(GetSignInWithGoogleOption.Builder(clientId).build())
            .build()
        val credential = CredentialManager.create(activity).getCredential(activity, request).credential

        if (credential !is CustomCredential ||
            credential.type != GoogleIdTokenCredential.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
        ) {
            throw GetCredentialUnknownException("구글 계정 정보가 아닙니다.")
        }
        return try {
            GoogleIdTokenCredential.createFrom(credential.data).idToken
        } catch (e: GoogleIdTokenParsingException) {
            throw GetCredentialUnknownException("구글 계정 정보를 읽을 수 없습니다.")
        }
    }

    /**
     * 기기에 남은 구글 로그인 상태 삭제
     * @throws androidx.credentials.exceptions.ClearCredentialException 삭제할 수 없는 경우
     * */
    suspend fun clearSignInState(context: Context) {
        CredentialManager.create(context).clearCredentialState(ClearCredentialStateRequest())
    }
}
