package com.d208.codespeed.ui.archive.fragment

import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveFinishBinding
import com.d208.codespeed.ui.archive.CsArchiveViewModel
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlin.random.Random

@AndroidEntryPoint
class CsArchiveFinishFragment  : BaseFragment<FragmentCsArchiveFinishBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive_finish
    override val viewModel: CsArchiveViewModel by navGraphViewModels(R.id.csArchiveGraph) {
        defaultViewModelProviderFactory
    }

    private val finishText = arrayListOf("오늘보다 내일이 더 멋진 당신!", "끊임없이 노력하고 성장하는 당신!", "목표를 향해 열심히 달리고 있는 당신!", "당신의 끈기와 열정을 응원합니다")

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initFinishText()

        binding.apply {
            btnCsArchiveFinishHome.setOnClickListener {
                navigate(CsArchiveFinishFragmentDirections.actionCsArchiveFinishFragmentToHomeFragment())
            }
            btnCsArchiveFinishOther.setOnClickListener {
                navigate(CsArchiveFinishFragmentDirections.actionCsArchiveFinishFragmentToCsArchiveStartFragment())
            }
        }
    }

    private fun initFinishText() {
        val random = Random.nextInt(finishText.size)
        binding.tvCsArchiveFinish2.text = finishText[random]
    }
}