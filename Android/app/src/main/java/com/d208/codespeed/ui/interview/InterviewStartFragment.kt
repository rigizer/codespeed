package com.d208.codespeed.ui.interview

import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewStartBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.util.PermissionUtil
import com.gun0912.tedpermission.PermissionListener
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class InterviewStartFragment : BaseFragment<FragmentInterviewStartBinding, InterviewViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_interview_start
    override val viewModel by navGraphViewModels<InterviewViewModel>(R.id.interviewGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
    }

    override fun initDataBinding() {
        viewModel.interviewQuestions.observe(viewLifecycleOwner) { result ->
            when(result) {
                is UiState.Success -> {
                    viewModel.questions.clear()
                    viewModel.questionsId.clear()
                    result.data.map {
                        viewModel.questions.add(it.title)
                        viewModel.questionsId.add(it.questionId)
                    }
                    navigate(InterviewStartFragmentDirections.actionInterviewStartFragmentToInterviewFragment())
                }
                else -> {}
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        viewModel.setInterviewMode(false)
        viewModel.resetQuestionNum()
        binding.btnInterviewStart.setOnClickListener {
            PermissionUtil.getCameraAndMicPermission(object : PermissionListener {
                override fun onPermissionGranted() {
                    viewModel.getInterviewQuestions()
                }

                override fun onPermissionDenied(deniedPermissions: MutableList<String>?) {
                }
            })
        }
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접", isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }
}