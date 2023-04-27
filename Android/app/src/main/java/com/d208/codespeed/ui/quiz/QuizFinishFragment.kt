package com.d208.codespeed.ui.quiz

import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizFinishBinding
import com.d208.codespeed.ui.base.BaseFragment


class QuizFinishFragment : BaseFragment<FragmentQuizFinishBinding, QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz_finish
    override val viewModel: QuizViewModel by navGraphViewModels(R.id.quizGraph) {
        defaultViewModelProviderFactory
    }

    override fun initStartView() {
//        TODO("Not yet implemented")
    }

    override fun initDataBinding() {
//        TODO("Not yet implemented")
    }

    override fun initAfterBinding() {
//        TODO("Not yet implemented")
    }
}