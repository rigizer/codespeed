package com.d208.codespeed.ui.quiz

import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizStartBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.quiz.sideeffects.QuizStartSideEffects
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "QuizStartFragment_코드스피드"
@AndroidEntryPoint
class QuizStartFragment : BaseFragment<FragmentQuizStartBinding,QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz_start
    override val viewModel: QuizViewModel by navGraphViewModels(R.id.quizGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
        with(binding) {
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.quizStartSideEffects.observe(viewLifecycleOwner){
            when(it){
                is QuizStartSideEffects -> navigate(QuizStartFragmentDirections.actionQuizStartFragmentToQuizFragment())
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        viewModel.initInfo()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.tbQuizStart.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(resources.getString(R.string.title_quiz), isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }
}