package com.d208.codespeed.ui.question.add_answer

import android.content.res.ColorStateList
import android.util.Log
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionAddAnswerBinding
import com.d208.codespeed.ui.base.BaseFragment

class QuestionAddAnsFragment: BaseFragment<FragmentQuestionAddAnswerBinding, QuestionAddAnsViewModel>(){
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_add_answer

    override val viewModel: QuestionAddAnsViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        viewModel.setAnswerLen(0)
    }

    override fun initDataBinding() {
        viewModel.addAnsSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuestionAddAnsSideEffects.WriteClick -> {
                }
            }
        }
    }

    override fun initAfterBinding() {
        changeWriteBtnState()
    }

    // editText의 값이 비어있지 않으면 버튼 활성화
    private fun changeWriteBtnState(){
        with(binding){
            teFragmentAddAnswerQuestion.addTextChangedListener {
                if (it != null && it.trim().isNotEmpty()){
                    btnFragmentAddAnswerQuestionComplete.apply {
                        isClickable = true
                        backgroundTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.emerald_400
                            )
                        )
                    }

                } else{
                    btnFragmentAddAnswerQuestionComplete.apply {
                        isClickable = false
                        backgroundTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.grey_300
                            )
                        )
                    }
                }
            }

        }
    }
}