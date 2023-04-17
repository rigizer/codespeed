package com.d208.codespeed.ui.interview

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewStartBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.splash.SplashViewModel

class InterviewStartFragment : BaseFragment<FragmentInterviewStartBinding, InterviewViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_interview_start
    override val viewModel: InterviewViewModel by viewModels()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()

        binding.btnInterviewStart.setOnClickListener {
            // TODO : 카메라, STT 권한 받고 둘 다 허용했을 때만 이동하게 하기
            navigate(InterviewStartFragmentDirections.actionInterviewStartFragmentToInterviewFragment())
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