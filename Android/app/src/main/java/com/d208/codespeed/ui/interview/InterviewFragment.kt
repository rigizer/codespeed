package com.d208.codespeed.ui.interview

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.base.BaseFragment

class InterviewFragment : BaseFragment<FragmentInterviewBinding,InterviewViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_interview

    override val viewModel: InterviewViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
//        TODO("Not yet implemented")
    }

    override fun initAfterBinding() {
//        TODO("Not yet implemented")
    }
}