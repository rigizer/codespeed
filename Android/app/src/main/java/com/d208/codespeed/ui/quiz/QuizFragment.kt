package com.d208.codespeed.ui.quiz

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.CountDownTimer
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import androidx.navigation.navGraphViewModels
import com.airbnb.lottie.LottieAnimationView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.quiz.sideeffects.QuizSideEffects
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

    companion object{
        const val SETTING_TIME = 60000L
        const val TIME_INTERVAL = 999L
        private const val COUNT_DOWN_TIME = 4000L
        private const val COUNT_DOWN_SIZE = 800
    }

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
                    initTimer()
                }
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner){
            when(it){
                1 -> showErrorDialog(dialog = ErrorDialog(mainActivity) { viewModel.getQuizListData()}, viewLifecycleOwner)
            }
        }

        viewModel.timerEvent.observe(viewLifecycleOwner){
            if (it) initTimer()
            else timer?.cancel()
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
        viewLifecycleOwner.lifecycleScope.launch {
            val countDownDialog = createCountDownDialog()
            try {
                countDownDialog.show()
                delay(COUNT_DOWN_TIME)
            } finally {
                // 카운트 다운 중 화면을 벗어나도 다이얼로그가 남지 않도록 함
                countDownDialog.dismiss()
            }
            viewModel.getQuizListData() // 퀴즈 정보 받기
        }
    }

    private fun createCountDownDialog(): Dialog {
        val countDownView = LottieAnimationView(requireContext()).apply {
            setAnimation(R.raw.lottie_countdown)
            playAnimation()
        }

        return Dialog(requireContext()).apply {
            requestWindowFeature(Window.FEATURE_NO_TITLE)
            setContentView(countDownView, ViewGroup.LayoutParams(COUNT_DOWN_SIZE, COUNT_DOWN_SIZE))
            setCancelable(false)
            window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        }
    }

    // 퀴즈 타이머 초기화
    private fun initTimer() {
        binding.apply {
            timer = object : CountDownTimer(SETTING_TIME, TIME_INTERVAL) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / TIME_INTERVAL
                    viewModel.setTimerCount(secondsUntilFinished)
                }

                override fun onFinish() { // 시간이 다 끝나면 정답을 선택하지 않고 해설로 이동
                    viewModel.choiceAnswer(2)
                }
            }.start()
        }
    }

}