package com.d208.codespeed.ui.login

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentLoginBinding
import com.d208.codespeed.ui.base.BaseFragment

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
                    viewModel.kakaoLogin()
                }
                is LoginSideEffects.SignInGoogle -> {
                    viewModel.googleLogin()
                }
            }
        }
    }

    override fun initAfterBinding() {
    }
}