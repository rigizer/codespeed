package com.d208.codespeed.ui.mypage.itvhistory

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewHistoryAnswerBinding
import com.d208.codespeed.ui.base.BaseFragment

class InterviewHistoryAnswerFragment : BaseFragment<FragmentInterviewHistoryAnswerBinding, InterviewHistoryAnswerViewModel>() {
    override val layoutResourceId = R.layout.fragment_interview_history_answer
    override val viewModel: InterviewHistoryAnswerViewModel by viewModels()
    private val args: InterviewHistoryAnswerFragmentArgs by navArgs()

    override fun initStartView() {
        with(binding){
            result = args.interviewResult.result
        }
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접 답안", isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }
}