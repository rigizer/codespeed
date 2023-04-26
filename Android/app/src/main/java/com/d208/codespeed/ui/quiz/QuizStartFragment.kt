package com.d208.codespeed.ui.quiz

import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuizStartBinding
import com.d208.codespeed.ui.base.BaseFragment

class QuizStartFragment : BaseFragment<FragmentQuizStartBinding,QuizViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_quiz_start
    override val viewModel: QuizViewModel by viewModels()

    override fun initStartView() {
//        TODO("Not yet implemented")
    }

    override fun initDataBinding() {
//        TODO("Not yet implemented")
    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.tbQuizStart.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접", isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }
}