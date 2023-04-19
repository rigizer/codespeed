package com.d208.codespeed.ui.interview

import android.graphics.Color
import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.interview.facedetect.CameraManager

private const val TAG = "InterviewFragment_코드스피드"
class InterviewFragment : BaseFragment<FragmentInterviewBinding, InterviewViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_interview
    override val viewModel: InterviewViewModel by viewModels()

    private lateinit var cameraManager: CameraManager
    private lateinit var timer: CountDownTimer

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
        initCamera()
        startTimer()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접", isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initCamera() {
        cameraManager = CameraManager(
            requireContext(),
            binding.previewInterview,
            this
        )

        cameraManager.startCamera()
    }

    private fun startTimer() {
        binding.apply {
            timer = object : CountDownTimer(15000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / 1000
                    cpiInterviewCounter.progress = secondsUntilFinished.toInt()
                    btnInterviewCounter.text = secondsUntilFinished.toString()

                    if (secondsUntilFinished <= 10) {
                        cpiInterviewCounter.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.sunset))
                    }
                }
                override fun onFinish() {
                    cameraManager.stopCamera()
                    viewInterviewBlack.visibility = View.VISIBLE
                    toastMessage("답변 시간이 종료되었습니다.\n계속해서 다음 문제를 진행해주세요.")
                }
            }.start()
        }
    }

    override fun onStop() {
        super.onStop()
        timer.cancel()
    }
}