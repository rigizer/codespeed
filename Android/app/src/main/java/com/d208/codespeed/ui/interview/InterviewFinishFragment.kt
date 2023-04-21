package com.d208.codespeed.ui.interview

import android.util.Log
import androidx.navigation.fragment.navArgs
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewFinishBinding
import com.d208.codespeed.ui.base.BaseFragment

private const val TAG = "InterviewFinish_코드스피드"
class InterviewFinishFragment : BaseFragment<FragmentInterviewFinishBinding, InterviewViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_interview_finish
    override val viewModel: InterviewViewModel by navGraphViewModels(R.id.interviewGraph) {
        defaultViewModelProviderFactory
    }
    val args: InterviewFinishFragmentArgs by navArgs()

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        Log.d(TAG, "initAfterBinding: ${args.attitudeResultList[0]}")
        Log.d(TAG, "initAfterBinding: ${args.attitudeResultList[1]}")
        Log.d(TAG, "initAfterBinding: ${args.attitudeResultList[2]}")
    }
}