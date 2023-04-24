package com.d208.codespeed.ui.mypage.appinfo

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentDeveloperBinding
import com.d208.codespeed.ui.base.BaseFragment

class DeveloperFragment : BaseFragment<FragmentDeveloperBinding, AppInfoViewModel>() {
    override val layoutResourceId = R.layout.fragment_developer
    override val viewModel: AppInfoViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("개발자 정보", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }
}