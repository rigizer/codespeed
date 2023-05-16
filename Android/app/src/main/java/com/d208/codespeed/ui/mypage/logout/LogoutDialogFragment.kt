package com.d208.codespeed.ui.mypage.logout

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.DialogFragmentLogoutBinding
import com.d208.codespeed.ui.base.BaseDialogFragment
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
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.logoutSideEffect.observe(viewLifecycleOwner){
            when(it) {
                is LogoutSideEffects.Logout -> {
                    viewModel.logout(btnClickListener)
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

    private lateinit var btnClickListener: BtnClickListener
    fun setBtnClickListener(listener: BtnClickListener){
        btnClickListener = listener
    }
}