package com.d208.codespeed.ui.mypage.appinfo

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentUseTermBinding
import com.d208.codespeed.ui.base.BaseFragment

class UseTermFragment : BaseFragment<FragmentUseTermBinding, AppInfoViewModel>() {
    override val layoutResourceId = R.layout.fragment_use_term
    override val viewModel: AppInfoViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
    }
}