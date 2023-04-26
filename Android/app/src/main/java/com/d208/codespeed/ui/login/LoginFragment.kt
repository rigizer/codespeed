package com.d208.codespeed.ui.login

import android.app.Activity
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentLoginBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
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
                    navigateFragment(false)
                }
            }
        } else{
            UserApiClient.instance.loginWithKakaoAccount(requireContext(), callback = callback)
        }
    }

    private fun googleLogin(){
        val googleClientId = resources.getString(R.string.GOOGLE_CLIENT_ID)
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .requestIdToken(googleClientId)
            .requestServerAuthCode(googleClientId, true)
            .build()

        val client = GoogleSignIn.getClient(requireActivity(), gso)
        val signInIntent = client.signInIntent
        launcher.launch(signInIntent)
    }

    private val launcher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){
        if (it.resultCode == Activity.RESULT_OK){
            val task = GoogleSignIn.getSignedInAccountFromIntent(it.data)
            handleSignInResult(task)
        }
    }

    private fun handleSignInResult(task: Task<GoogleSignInAccount>){
        try {
            val authCode = task.result.serverAuthCode
        } catch (e: ApiException){
            Log.e(TAG, "구글 로그인 실패 ${e.message}")
        }
    }

    // 회원 여부에 따른 화면 전환
    private fun navigateFragment(member: Boolean){
        if (!member){
            navigate(
                LoginFragmentDirections.actionLoginFragmentToSignupFragment()
            )
        } else{
            navigate(
                LoginFragmentDirections.actionLoginFragmentToHomeFragment()
            )
        }
    }
}