package com.d208.codespeed.ui.interview

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewDetailBinding
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InterviewDetailFragment: BaseFragment<FragmentInterviewDetailBinding,InterviewViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_interview_detail
    override val viewModel: InterviewViewModel by navGraphViewModels(R.id.interviewGraph){
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
        with(binding){
            vm = viewModel
//            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {

    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar: Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("면접 결과 상세", isBlack = false, isBackAvailable = true) {
            popBackStack()
        }
    }
}