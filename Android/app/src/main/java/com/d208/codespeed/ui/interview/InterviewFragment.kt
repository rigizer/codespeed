package com.d208.codespeed.ui.interview

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.interview.facedetect.CameraManager
import java.util.concurrent.ExecutorService

private const val TAG = "InterviewFragment_코드스피드"
class InterviewFragment : BaseFragment<FragmentInterviewBinding, InterviewViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_interview
    override val viewModel: InterviewViewModel by viewModels()

    private lateinit var cameraExecutor: ExecutorService
    private lateinit var cameraManager: CameraManager

    override fun initStartView() {
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
        initCamera()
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
            binding.viewFinder,
            this
        )

        cameraManager.startCamera()
    }

    override fun onDestroy() {
        super.onDestroy()
        cameraExecutor.shutdown()
    }
}