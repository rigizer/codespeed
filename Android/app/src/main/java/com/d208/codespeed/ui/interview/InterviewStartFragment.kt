package com.d208.codespeed.ui.interview

import android.content.Intent
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewStartBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.splash.SplashViewModel
import com.d208.codespeed.util.PermissionUtil
import com.gun0912.tedpermission.PermissionListener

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
            PermissionUtil.getCameraAndMicPermission(object : PermissionListener {
                override fun onPermissionGranted() {
                    navigate(InterviewStartFragmentDirections.actionInterviewStartFragmentToInterviewFragment())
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