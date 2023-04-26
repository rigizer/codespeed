package com.d208.codespeed.ui.archive

import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveBinding
import com.d208.codespeed.ui.base.BaseFragment

class CsArchiveFragment : BaseFragment<FragmentCsArchiveBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive
    override val viewModel: CsArchiveViewModel by navGraphViewModels(R.id.csArchiveGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
    }
}