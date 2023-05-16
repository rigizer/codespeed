package com.d208.codespeed.ui.mypage.delete_account

import android.annotation.SuppressLint
import android.util.Log
import android.widget.Toast
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.DialogFragmentDeleteAccountBinding
import com.d208.codespeed.ui.base.BaseDialogFragment
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.kakao.sdk.user.UserApiClient
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "코스_DeleteAccountDialogFragment"

@AndroidEntryPoint
class DeleteAccountDialogFragment
    : BaseDialogFragment<DialogFragmentDeleteAccountBinding>(R.layout.dialog_fragment_delete_account) {
    override val layoutResourceId: Int
        get() = R.layout.dialog_fragment_delete_account

    private val viewModel: DeleteAccountViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.deleteAccountSideEffect.observe(viewLifecycleOwner){
            when(it) {
                is DeleteAccountSideEffects.DeleteAccount -> {
                    viewModel.deleteAccount(btnClickListener)
                    this.dismiss()
                }
                is DeleteAccountSideEffects.Cancel -> {
                    this.dismiss()
                }
                is DeleteAccountSideEffects.DeleteKakaoAccount -> {
                    kakaoWithdraw()
                }
                is DeleteAccountSideEffects.DeleteGoogleAccount -> {
                    googleWithdraw()
                }
                is DeleteAccountSideEffects.FailDeleteAccount -> {
                    Toast.makeText(
                        requireContext(),
                        resources.getText(R.string.title_delete_account_fail),
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    // 카카오 회원탈퇴
    @SuppressLint("LongLogTag")
    private fun kakaoWithdraw(){
        UserApiClient.instance.unlink { error ->
            if (error != null){
                Log.e(TAG, "탈퇴 실패")
            } else{
                Log.d(TAG, "탈퇴 성공")
            }
        }
    }

    // 구글 회원탈퇴
    @SuppressLint("LongLogTag")
    private fun googleWithdraw(){
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN).build()
        val client = GoogleSignIn.getClient(requireActivity(), gso)
        client.revokeAccess().addOnCompleteListener {
            Log.d(TAG, "탈퇴 성공")
        }
    }

    private lateinit var btnClickListener: DeleteAccountBtnClickListener
    fun setBtnClickListener(listener: DeleteAccountBtnClickListener){
        btnClickListener = listener
    }
}