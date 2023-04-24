package com.d208.codespeed.ui.mypage.appinfo

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentOpenSourceBinding
import com.d208.codespeed.ui.base.BaseFragment

class OpenSourceFragment : BaseFragment<FragmentOpenSourceBinding, AppInfoViewModel>() {
    override val layoutResourceId = R.layout.fragment_open_source
    override val viewModel: AppInfoViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
    }
}