package com.d208.codespeed.ui.mypage.appinfo

import android.content.Intent
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentOpenSourceBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.google.android.gms.oss.licenses.OssLicensesMenuActivity

class OpenSourceFragment : BaseFragment<FragmentOpenSourceBinding, AppInfoMainViewModel>() {
    override val layoutResourceId = R.layout.fragment_open_source
    override val viewModel: AppInfoMainViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        startActivity(Intent(requireContext(), OssLicensesMenuActivity::class.java))
    }
}