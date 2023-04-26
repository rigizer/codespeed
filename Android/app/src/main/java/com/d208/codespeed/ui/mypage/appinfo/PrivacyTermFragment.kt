package com.d208.codespeed.ui.mypage.appinfo

import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentPrivacyTermBinding
import com.d208.codespeed.ui.base.BaseFragment

class PrivacyTermFragment : BaseFragment<FragmentPrivacyTermBinding, AppInfoMainViewModel>() {
    override val layoutResourceId = R.layout.fragment_privacy_term
    override val viewModel: AppInfoMainViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initWebView()
    }

    private fun initWebView() {
        binding.apply {
            wvPrivacyTerm.apply {
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                settings.javaScriptEnabled = true

                loadUrl("http://develop.code-speed.com/")
            }
        }
    }
}