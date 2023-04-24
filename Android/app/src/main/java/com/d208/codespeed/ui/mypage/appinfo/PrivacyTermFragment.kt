package com.d208.codespeed.ui.mypage.appinfo

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentPrivacyTermBinding
import com.d208.codespeed.ui.base.BaseFragment

class PrivacyTermFragment : BaseFragment<FragmentPrivacyTermBinding, AppInfoViewModel>() {
    override val layoutResourceId = R.layout.fragment_privacy_term
    override val viewModel: AppInfoViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
    }
}