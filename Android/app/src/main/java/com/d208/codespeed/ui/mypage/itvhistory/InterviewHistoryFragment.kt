package com.d208.codespeed.ui.mypage.itvhistory

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewHistoryBinding
import com.d208.codespeed.ui.base.BaseFragment

class InterviewHistoryFragment : BaseFragment<FragmentInterviewHistoryBinding, InterviewHistoryViewModel>() {
    override val layoutResourceId = R.layout.fragment_interview_history
    override val viewModel: InterviewHistoryViewModel by viewModels()

    private var data = arrayListOf<InterviewHistoryDto>()
    private lateinit var interviewHistoryListAdapter: InterviewHistoryListAdapter

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()

        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, false), InterviewResult(1, true), InterviewResult(1, true))))
        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, true), InterviewResult(1, false), InterviewResult(1, false))))
        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, true), InterviewResult(1, false), InterviewResult(1, true))))

        interviewHistoryListAdapter = InterviewHistoryListAdapter(requireContext(), data)
        initAdapter()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("모의 면접 내역", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initAdapter() {
        binding.rvInterviewHistory.adapter = interviewHistoryListAdapter
    }
}