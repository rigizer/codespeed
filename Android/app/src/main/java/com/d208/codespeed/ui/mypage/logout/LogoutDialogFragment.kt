package com.d208.codespeed.ui.mypage.logout

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.DialogFragmentLogoutBinding
import com.d208.codespeed.ui.base.BaseDialogFragment
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.kakao.sdk.user.UserApiClient
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "코스_LogoutDiaiogFragment"

@AndroidEntryPoint
class LogoutDialogFragment
    : BaseDialogFragment<DialogFragmentLogoutBinding>(R.layout.dialog_fragment_logout) {
    override val layoutResourceId: Int
        get() = R.layout.dialog_fragment_logout

    private val viewModel: LogoutViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.logoutSideEffect.observe(viewLifecycleOwner){
            when(it) {
                is LogoutSideEffects.Logout -> {
                    kakaoLogout()
                    this.dismiss()
                }
                is LogoutSideEffects.Cancel -> {
                    btnClickListener.onClicked(false)
                    this.dismiss()
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    // 카카오 로그아웃
    private fun kakaoLogout(){
        UserApiClient.instance.logout { error ->
            if (error != null){
                btnClickListener.onClicked(false)
                Log.e(TAG, "로그아웃 실패")
            } else{
                viewModel.clearJwtToken()
                btnClickListener.onClicked(true)
                Log.d(TAG, "로그아웃 성공")
            }
        }
    }

    // 구글 로그아웃
    private fun gogleLogout(){
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        val client = GoogleSignIn.getClient(requireActivity(), gso)
        client.signOut().addOnCompleteListener {
            viewModel.clearJwtToken()
            btnClickListener.onClicked(true)
            Log.d(TAG, "로그아웃 성공")
        }.addOnFailureListener {
            btnClickListener.onClicked(false)
            Log.e(TAG, "로그아웃 실패")
        }
    }

    private lateinit var btnClickListener: BtnClickListener
    fun setBtnClickListener(listener: BtnClickListener){
        btnClickListener = listener
    }
}