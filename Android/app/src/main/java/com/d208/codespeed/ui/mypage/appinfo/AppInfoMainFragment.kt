package com.d208.codespeed.ui.mypage.appinfo

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentAppInfoMainBinding
import com.d208.codespeed.ui.base.BaseFragment

class AppInfoMainFragment : BaseFragment<FragmentAppInfoMainBinding, AppInfoViewModel>() {
    override val layoutResourceId = R.layout.fragment_app_info_main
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
        toolbar.initToolbar("앱 정보", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }

    fun moveToUseTermFragment() {
        navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToUseTermFragment())
    }

    fun moveToPrivacyTermFragment() {
        navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToPrivacyTermFragment())
    }

    fun moveToOpenSourceFragment() {
        navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToOpenSourceFragment())
    }

    fun moveToDeveloperFragment() {
        navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToDeveloperFragment())
    }
}