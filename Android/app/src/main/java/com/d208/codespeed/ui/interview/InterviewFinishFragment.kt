package com.d208.codespeed.ui.interview

import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewFinishBinding
import com.d208.codespeed.ui.base.BaseFragment

class InterviewFinishFragment : BaseFragment<FragmentInterviewFinishBinding, InterviewViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_interview_finish
    override val viewModel: InterviewViewModel by navGraphViewModels(R.id.interviewGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
    }
}