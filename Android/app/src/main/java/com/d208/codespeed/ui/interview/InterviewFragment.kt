package com.d208.codespeed.ui.interview

import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.interview.facedetect.CameraManager
import kotlin.math.roundToInt

private const val TAG = "InterviewFragment_코드스피드"
class InterviewFragment : BaseFragment<FragmentInterviewBinding, InterviewViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_interview
    override val viewModel: InterviewViewModel by viewModels()

    private lateinit var cameraManager: CameraManager
    private lateinit var timer: CountDownTimer
    private val smileProbResult = arrayListOf<Float>()
    private val attitudeResult = arrayListOf<Int>()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
    }

    override fun initAfterBinding() {
        initToolbar()
        setObserver()

        binding.btnInterview.setOnClickListener {
            if (viewModel.isAnswerMode.value == true) {
                val questionRes = if (smileProbResult.isNotEmpty()) {
                    (smileProbResult.average() * 100).roundToInt()
                } else {
                    0
                }
                attitudeResult.add(questionRes)
                smileProbResult.clear()

                cameraManager.stopCamera()
                timer.cancel()
                viewModel.setInterviewMode(false)

                if (viewModel.questionNum == 2) {
                    val res = attitudeResult.toIntArray()
                    navigate(InterviewFragmentDirections.actionInterviewFragmentToInterviewFinishFragment(res))
                } else {
                    viewModel.setQuestionNum()
                }
            } else {
                viewModel.setInterviewMode(true)
            }
        }
    }

    private fun setObserver() {
        viewModel.isAnswerMode.observe(viewLifecycleOwner) {
            if (it) {
                setAnswerMode()
            } else {
                setQuestionMode()
            }
        }
    }

    private fun setAnswerMode() {
        binding.apply {
            val questionNum = viewModel.questionNum.plus(1)

            tvInterviewProgressCur.text = questionNum.toString()
            tvInterviewQuestion.text = viewModel.questions[viewModel.questionNum]
            viewInterviewBlack.visibility = View.GONE
            flInterviewProgressAnswer.visibility = View.VISIBLE
            llInterviewCameraAnswer.visibility = View.VISIBLE
            btnInterview.text = getString(R.string.content_interview_answer_finish)

            llInterviewProgressQuestion.visibility = View.GONE
            clInterviewCameraQuestion.visibility = View.GONE
        }

        initCamera()
        startTimer()
    }

    private fun setQuestionMode() {
        binding.apply {
            val questionNum = viewModel.questionNum.plus(1)

            lpiInterview.progress = questionNum
            tvInterviewProgressCur.text = questionNum.toString()
            tvInterviewQuestion.text = viewModel.questions[viewModel.questionNum]
            llInterviewProgressQuestion.visibility = View.VISIBLE
            clInterviewCameraQuestion.visibility = View.VISIBLE
            btnInterview.text = getString(R.string.content_interview_answer_start)

            flInterviewProgressAnswer.visibility = View.GONE
            llInterviewCameraAnswer.visibility = View.GONE
        }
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
            this,
            binding.previewInterview,
            this
        )

        cameraManager.startCamera()
    }

    private fun startTimer() {
        binding.apply {
            cpiInterviewCounter.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.emerald_400))

            timer = object : CountDownTimer(60000, 1000) {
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

    fun onImageAnalyzed(smileProb: Float) {
        smileProbResult.add(smileProb)
    }
}