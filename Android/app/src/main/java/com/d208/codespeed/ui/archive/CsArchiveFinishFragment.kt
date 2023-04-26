package com.d208.codespeed.ui.archive

import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveFinishBinding
import com.d208.codespeed.ui.base.BaseFragment

class CsArchiveFinishFragment  : BaseFragment<FragmentCsArchiveFinishBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive_finish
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