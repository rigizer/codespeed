package com.d208.codespeed.ui.quiz

import android.content.Context
import android.os.CountDownTimer
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.quiz.sideeffects.QuizSideEffects
import com.forms.sti.progresslitieigb.ProgressLoadingIGB
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*

private const val TAG = "QuizFragment_코드스피드"

@AndroidEntryPoint
class QuizFragment : BaseFragment<FragmentQuizBinding, QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz
    override val viewModel: QuizViewModel by navGraphViewModels(R.id.quizGraph) {
        defaultViewModelProviderFactory
    }

    private var timer: CountDownTimer? = null

    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onDestroy() {
        super.onDestroy()
        timer?.cancel()
    }

    override fun initStartView() {
        with(binding) {
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.quizSideEffects.observe(viewLifecycleOwner) {
            when (it) {
                is QuizSideEffects.NavigateQuizFinishFragment -> navigate(QuizFragmentDirections.actionQuizFragmentToQuizFinishFragment())
                is QuizSideEffects.ClickYesButton -> {
                    viewModel.choiceAnswer(1)
                    timer?.cancel()
                }
                is QuizSideEffects.ClickNoButton -> {
                    viewModel.choiceAnswer(0)
                    timer?.cancel()
                }
                is QuizSideEffects.ClickNextButton -> {
                    viewModel.nextQuiz()
                }
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner) {
            when (it) {
                1 -> showErrorDialog(
                    dialog = ErrorDialog(mainActivity) { viewModel.getQuizListData() },
                    viewLifecycleOwner
                )
            }
        }

        viewModel.timerEvent.observe(viewLifecycleOwner) {
            if (it) {
                CoroutineScope(Dispatchers.Main).launch {
                    delay(1)
                    initTimer()
                }
            }
            else timer?.onFinish()
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        startCountDown()
    }

    private fun initToolbar() {
        val toolbar: Toolbar = binding.tbQuiz.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(
            resources.getString(R.string.title_quiz),
            isBlack = false,
            isBackAvailable = true
        ) {
            popBackStack()
        }
    }

    // 카운트 다운 애니메이션
    private fun startCountDown() {
        binding.apply {
            CoroutineScope(Dispatchers.Main).launch {
                withContext(Dispatchers.Main) {
                    ProgressLoadingIGB.startLoadingIGB(requireContext()) {
                        srcLottieJson = R.raw.lottie_countdown // Your Source JSON Lottie
                        timer = 4000               // Time of live for progress.
                        hight = 800 // Optional
                        width = 800 // Optional
                        message = " "
                    }
                }

                withContext(Dispatchers.IO) { // 퀴즈 정보 받기
                    delay(4000)
                    viewModel.getQuizListData()
                }
            }
        }
    }

    // 퀴즈 타이머 초기화
    private fun initTimer() {
        binding.apply {
            timer = object : CountDownTimer(60000L, 1000L) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / 1000L
                    Log.d(TAG, "onTick: $millisUntilFinished")

                    viewModel.setTimerCount(secondsUntilFinished)
                }

                override fun onFinish() { // 시간이 다 끝나면 정답을 선택하지 않고 해설로 이동
                    viewModel.choiceAnswer(2)
                    timer?.cancel()
                }
            }.start()
        }
    }
}