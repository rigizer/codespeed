package com.d208.codespeed.ui.archive.fragment

import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveStartBinding
import com.d208.codespeed.ui.archive.CsArchiveStartSideEffects
import com.d208.codespeed.ui.archive.CsArchiveViewModel
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "CsArchiveFragment_코드스피드"
@AndroidEntryPoint
class CsArchiveStartFragment : BaseFragment<FragmentCsArchiveStartBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive_start
    override val viewModel: CsArchiveViewModel by navGraphViewModels(R.id.csArchiveGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.csArchiveStartSideEffects.observe(viewLifecycleOwner){
            when(it){
                is CsArchiveStartSideEffects.CardViewClickEvent -> {
                    viewModel.setSelectedCardView(it.cardView)
                    viewModel.setSelectedCategory(it.category)
                }
                is CsArchiveStartSideEffects.NavigateCsArchiveFragment -> {
                    navigate(CsArchiveStartFragmentDirections.actionCsArchiveStartFragmentToCsArchiveFragment(it.category, changeToCategoryIndex(it.category)))
                }
            }
        }

        viewModel.selectedCardView.observe(viewLifecycleOwner) {
            setSelectedCardView(it)
        }

        viewModel.selectedCategory.observe(viewLifecycleOwner) {
            if (it != null) {
                binding.btnArchiveStart.isEnabled = true
            }
        }
    }

    private fun changeToCategoryIndex(category: String): Int {
        return when(category) {
            "네트워크" -> 1
            "운영체제" -> 2
            "데이터베이스" -> 3
            "자료구조" -> 4
            "프로그래밍언어" -> 5
            "디자인패턴" -> 6
            else -> -1
        }
    }

    private fun setSelectedCardView(it: CardView) {
        binding.apply {
            cvArchiveStartNetwork.isSelected = cvArchiveStartNetwork == it
            cvArchiveStartOs.isSelected = cvArchiveStartOs == it
            cvArchiveStartDb.isSelected = cvArchiveStartDb == it
            cvArchiveStartDataStruct.isSelected = cvArchiveStartDataStruct == it
            cvArchiveStartDesignPattern.isSelected = cvArchiveStartDesignPattern == it
            cvArchiveStartProgramming.isSelected = cvArchiveStartProgramming == it
        }
    }

    override fun initAfterBinding() {
        initToolbar()

        binding.apply {
            btnArchiveStart.setOnClickListener {
                Log.d(TAG, "initAfterBinding: ${viewModel.selectedCategory.value}")
            }
        }
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("기술 면접 모아보기", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }
}