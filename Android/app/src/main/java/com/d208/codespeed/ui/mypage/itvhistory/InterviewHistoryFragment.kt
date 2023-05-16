package com.d208.codespeed.ui.mypage.itvhistory

import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewHistoryBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InterviewHistoryFragment : BaseFragment<FragmentInterviewHistoryBinding, InterviewHistoryViewModel>() {
    override val layoutResourceId = R.layout.fragment_interview_history
    override val viewModel: InterviewHistoryViewModel by viewModels()

    private lateinit var data: List<InterviewHistoryModel>
    private lateinit var interviewHistoryListAdapter: InterviewHistoryListAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        viewModel.getInterviewHistory(0, 99)
    }

    override fun initDataBinding() {
        viewModel.interviewHistoryModels.observe(viewLifecycleOwner){
            when(it) {
                is UiState.Success -> {
                    binding.apply {
                        if (it.data.isEmpty()) {
                            clInterviewHistoryNoContent.visibility = View.VISIBLE
                            rvInterviewHistory.visibility = View.GONE
                        } else {
                            clInterviewHistoryNoContent.visibility = View.GONE
                            rvInterviewHistory.visibility = View.VISIBLE

                            data = it.data
                            initAdapter()
                        }
                    }
                }
                else -> {}
            }
        }
        viewModel.interviewHistorySideEffects.observe(viewLifecycleOwner){
            when(it) {
                is InterviewHistorySideEffects.NavigateInterviewHistoryAnswerFragment -> navigate(InterviewHistoryFragmentDirections.actionInterviewHistoryFragmentToInterviewHistoryAnswerFragment(it.interviewResultModel))
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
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