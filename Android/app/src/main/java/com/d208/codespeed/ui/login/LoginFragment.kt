package com.d208.codespeed.ui.login

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentLoginBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient

private const val TAG = "코스_LoginFragment"

class LoginFragment: BaseFragment<FragmentLoginBinding, LoginViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_login

    override val viewModel: LoginViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.loginSideEffects.observe(viewLifecycleOwner){
            when(it){
                is LoginSideEffects.SignInKaKao -> {
                    kakaoLogin()
                }
                is LoginSideEffects.SignInGoogle -> {
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    private fun kakaoLogin(){
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null){
                Log.e(TAG, "카카오 로그인 실패", error)
            } else if (token != null){
                Log.i(TAG, "카카오 로그인 성공 ${token.accessToken}")
            }
        }

        if (UserApiClient.instance.isKakaoTalkLoginAvailable(requireContext())){
            UserApiClient.instance.loginWithKakaoTalk(requireContext()){ token, error ->
                if (error != null){
                    if (error is ClientError && error.reason == ClientErrorCause.Cancelled){
                        return@loginWithKakaoTalk
                    }
                    UserApiClient.instance.loginWithKakaoAccount(requireContext(), callback = callback)
                } else if (token != null){
                    Log.i(TAG, "카카오톡으로 로그인 성공 ${token.accessToken}")
                }
            }
        } else{
            UserApiClient.instance.loginWithKakaoAccount(requireContext(), callback = callback)
        }
    }
}