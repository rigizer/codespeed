package com.d208.codespeed.ui.login

import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.GetCredentialException
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentLoginBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.util.GoogleAuthUtil
import com.d208.codespeed.util.fcm.FcmToken
import com.kakao.sdk.auth.model.OAuthToken
import com.kakao.sdk.common.model.ClientError
import com.kakao.sdk.common.model.ClientErrorCause
import com.kakao.sdk.user.UserApiClient
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

private const val TAG = "코스_LoginFragment"

@AndroidEntryPoint
class LoginFragment: BaseFragment<FragmentLoginBinding, LoginViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_login

    override val viewModel: LoginViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.loginSideEffects.observe(viewLifecycleOwner){
            when(it){
                is LoginSideEffects.SignInKaKao -> {
                    kakaoLogin()
                }
                is LoginSideEffects.SignInGoogle -> {
                    googleLogin()
                }
                is LoginSideEffects.NavigateHomeFragment -> {
                    navigate(LoginFragmentDirections.actionLoginFragmentToHomeFragment())
                }
                is LoginSideEffects.FailSignIn -> {
                    toastMessage(resources.getString(R.string.title_login_fail))
                }
            }
        }
    }

    override fun initAfterBinding() {
        FcmToken(viewModel).getFCMToken()
        onBackPressed()
    }

    // 카카오 로그인
    private fun kakaoLogin(){
        val callback: (OAuthToken?, Throwable?) -> Unit = { token, error ->
            if (error != null){
                Log.e(TAG, "카카오 로그인 실패", error)
            } else if (token != null){
                Log.i(TAG, "카카오 로그인 성공")
                viewModel.getJwtByKakao(token.accessToken, viewModel.fcmToken)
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
                    Log.i(TAG, "카카오톡으로 로그인 성공")
                    viewModel.getJwtByKakao(token.accessToken, viewModel.fcmToken)
                }
            }
        } else{
            UserApiClient.instance.loginWithKakaoAccount(requireContext(), callback = callback)
        }
    }

    // 구글 로그인
    private fun googleLogin(){
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val idToken = GoogleAuthUtil.getIdToken(requireActivity())
                viewModel.getJwtByGoogle(idToken, viewModel.fcmToken)
            } catch (e: GetCredentialCancellationException){
                Log.i(TAG, "구글 로그인 취소")
            } catch (e: GetCredentialException){
                Log.e(TAG, "구글 로그인 실패 ${e.type}")
                toastMessage(resources.getString(R.string.title_again))
            }
        }
    }

    // 뒤로가기 시 앱 종료
    private fun onBackPressed(){
        requireActivity().onBackPressedDispatcher.addCallback(
            viewLifecycleOwner, object : OnBackPressedCallback(true){
                override fun handleOnBackPressed() {
                    requireActivity().finish()
                }
            })
    }
}