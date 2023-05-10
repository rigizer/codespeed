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
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.interviewHistorySideEffects.observe(viewLifecycleOwner){
            when(it) {
                is InterviewHistorySideEffects.NavigateInterviewHistoryAnswerFragment -> navigate(InterviewHistoryFragmentDirections.actionInterviewHistoryFragmentToInterviewHistoryAnswerFragment(it.interviewResult))
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()

        data.clear()
        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, true), InterviewResult(2, false), InterviewResult(3, true))))
        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, true), InterviewResult(2, false), InterviewResult(3, true))))
        data.add(InterviewHistoryDto(arrayListOf(31, 24, 30), arrayListOf(InterviewResult(1, true), InterviewResult(2, false), InterviewResult(3, true))))

        initAdapter()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("모의 면접 내역", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initAdapter() {
        interviewHistoryListAdapter = InterviewHistoryListAdapter(requireContext(), data, viewModel)
        binding.rvInterviewHistory.adapter = interviewHistoryListAdapter
    }
}