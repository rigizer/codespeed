package com.d208.codespeed.ui.mypage.appinfo

import android.webkit.WebChromeClient
import android.webkit.WebViewClient
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentOpenSourceBinding
import com.d208.codespeed.ui.base.BaseFragment

class OpenSourceFragment : BaseFragment<FragmentOpenSourceBinding, AppInfoMainViewModel>() {
    override val layoutResourceId = R.layout.fragment_open_source
    override val viewModel: AppInfoMainViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
        initWebView()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("오픈소스 정보", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initWebView() {
        binding.apply {
            wvOpenSource.apply {
                webViewClient = WebViewClient()
                webChromeClient = WebChromeClient()
                settings.javaScriptEnabled = true

                loadUrl("https://code-speed.com/info/opensource.html")
            }
        }
    }
}