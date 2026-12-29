package com.d208.codespeed.ui.mypage.appinfo

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.BuildConfig
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentAppInfoMainBinding
import com.d208.codespeed.ui.base.BaseFragment

class AppInfoMainFragment : BaseFragment<FragmentAppInfoMainBinding, AppInfoMainViewModel>() {
    override val layoutResourceId = R.layout.fragment_app_info_main
    override val viewModel: AppInfoMainViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
            ivAppInfoVersion.text = getString(R.string.title_app_info_version_content, BuildConfig.VERSION_NAME)
        }
    }

    override fun initDataBinding() {
        viewModel.appInfoMainSideEffects.observe(viewLifecycleOwner) {
            when(it) {
                AppInfoMainSideEffects.NavigateUseTermFragment -> {
                    navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToUseTermFragment())
                }
                AppInfoMainSideEffects.NavigatePrivacyTermFragment -> {
                    navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToPrivacyTermFragment())
                }
                AppInfoMainSideEffects.NavigateOpenSourceFragment -> {
                    navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToOpenSourceFragment())
                }
                AppInfoMainSideEffects.NavigateDeveloperFragment -> {
                    navigate(AppInfoMainFragmentDirections.actionAppInfoMainFragmentToDeveloperFragment())
                }
            }
        }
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
}