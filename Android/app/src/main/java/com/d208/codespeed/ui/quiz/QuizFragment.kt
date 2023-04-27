package com.d208.codespeed.ui.quiz

import android.os.CountDownTimer
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.quiz.sideeffects.QuizSideEffects


class QuizFragment : BaseFragment<FragmentQuizBinding,QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz
    override val viewModel: QuizViewModel by navGraphViewModels(R.id.quizGraph) {
        defaultViewModelProviderFactory
    }

    private var timer: CountDownTimer? = null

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
        viewModel.quizSideEffects.observe(viewLifecycleOwner){
            when(it){
                is QuizSideEffects.NavigateQuizFinishFragment -> navigate(QuizFragmentDirections.actionQuizFragmentToQuizFinishFragment())
                is QuizSideEffects.ClickYesButton -> {
                    viewModel.choiceAnswer(1)
                    timer?.cancel()
                }
                is QuizSideEffects.ClickNoButton -> {
                    viewModel.choiceAnswer(2)
                    timer?.cancel()
                }
                is QuizSideEffects.ClickNextButton -> {
                    viewModel.nextQuiz()
                    initTimer()
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        viewModel.getQuizListData()
        initTimer()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.tbQuiz.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(resources.getString(R.string.title_quiz), isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }

    // 퀴즈 타이머 초기화화
   private fun initTimer() {
        binding.apply {
            timer = object : CountDownTimer(60000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / 1000
                    viewModel.setTimerCount(secondsUntilFinished)
                }

                override fun onFinish() { // 시간이 다 끝나면 정답을 선택하지 않고 해설로 이동
                    viewModel.choiceAnswer(0)
                }
            }.start()
        }
    }
}