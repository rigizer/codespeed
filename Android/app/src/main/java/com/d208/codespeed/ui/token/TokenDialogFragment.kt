package com.d208.codespeed.ui.token

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.DialogFragmentExpirationTokenBinding
import com.d208.codespeed.ui.base.BaseDialogFragment

class TokenDialogFragment
    : BaseDialogFragment<DialogFragmentExpirationTokenBinding>(R.layout.dialog_fragment_expiration_token) {
    override val layoutResourceId: Int
        get() = R.layout.dialog_fragment_expiration_token

    private val viewModel: TokenViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.tokenSideEffects.observe(viewLifecycleOwner){
            when(it){
                TokenSideEffects.NavigateLoginFragment -> {
                    btnClickListener.onClicked(true)
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    private lateinit var btnClickListener: TokenBtnClickListener
    fun setBtnClickListener(listener: TokenBtnClickListener){
        btnClickListener = listener
    }
}