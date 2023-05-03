package com.d208.codespeed.util.fcm

import android.content.Context
import com.d208.codespeed.ui.login.LoginViewModel
import com.google.firebase.messaging.FirebaseMessaging

class FcmToken(
    private val viewModel: LoginViewModel
) {
    // fcm토큰 받아오기
    fun getFCMToken(){
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            if (!task.isSuccessful){
                return@addOnCompleteListener
            }

            val token = task.result
            viewModel.setFcmToken(token)
        }
    }
}