package com.d208.codespeed.ui.quiz

import android.content.Context
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizFinishBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.quiz.sideeffects.QuizFinishSideEffects
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "QuizFinishFragment_코드스피드"
@AndroidEntryPoint
class QuizFinishFragment : BaseFragment<FragmentQuizFinishBinding, QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz_finish
    override val viewModel: QuizViewModel by navGraphViewModels(R.id.quizGraph) {
        defaultViewModelProviderFactory
    }

    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun initStartView() {
        with(binding) {
            vm = viewModel
            onclickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.quizFinishSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuizFinishSideEffects.NavigateHomeFragment -> navigate(QuizFinishFragmentDirections.actionQuizFinishFragmentToHomeFragment())
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner){
            when(it){
                2 -> showErrorDialog(dialog = ErrorDialog(mainActivity) { viewModel.getQuizResultData()}, viewLifecycleOwner)
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        viewModel.getQuizResultData()
    }

    private fun initToolbar() {
        val toolbar: Toolbar = binding.tbQuizFinish.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(
            resources.getString(R.string.title_quiz_finish),
            isBlack = false,
            isBackAvailable = true
        ) {
            popBackStack()
        }
    }
}