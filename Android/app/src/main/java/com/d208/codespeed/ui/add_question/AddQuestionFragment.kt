package com.d208.codespeed.ui.add_question

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentAddQuestionBinding
import com.d208.codespeed.ui.base.BaseFragment

private const val TAG = "코스_AddQuestionFragment"

class AddQuestionFragment: BaseFragment<FragmentAddQuestionBinding, AddQuestionViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_add_question

    override val viewModel: AddQuestionViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
        viewModel.getList()
        viewModel.setQuestionLen(0)
    }

    override fun initDataBinding() {
        viewModel.addQuestionSideEffects.observe(viewLifecycleOwner){
            when(it){
                is AddQuestionSideEffects.Write -> {
                }
            }
        }
    }

    override fun initAfterBinding() {
    }
}