package com.d208.codespeed.ui.question.add_question

import android.util.Log
import android.view.View
import android.widget.AdapterView
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentAddQuestionBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.question.ChipClickState
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "코스_AddQuestionFragment"

@AndroidEntryPoint
class AddQuestionFragment: BaseFragment<FragmentAddQuestionBinding, AddQuestionViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_add_question

    override val viewModel: AddQuestionViewModel by viewModels()

    private val args: AddQuestionFragmentArgs by navArgs()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        viewModel.getList()
        viewModel.setQuestionLen(0)
    }

    override fun initDataBinding() {
        viewModel.apply {
            addQuestionSideEffects.observe(viewLifecycleOwner){
                when(it){
                    is AddQuestionSideEffects.Write -> {
                        addQuestion(
                            categoryIdx.value!!,
                            binding.teFragmentAddQuestionExpectation.text.toString()
                        )
                    }
                    is AddQuestionSideEffects.NavigateQuestionDetailFragment -> {
                        navigate(
                            AddQuestionFragmentDirections.actionAddQuestionFragmentToQuestionDetailFragment(
                                questionId = viewModel.questionId.value!!,
                                chipClickMap = args.chipClickMap
                            )
                        )
                    }
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        selectCategoryIdx()
        chkContent()
    }

    // 카테고리 선택 값 확인
    private fun selectCategoryIdx(){
        binding.spinnerFragmentAddQuestion.onItemSelectedListener = object : AdapterView.OnItemSelectedListener{
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                viewModel.setCategoryIdx(position+1)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }
    }

    // 예상질문 edittext가 비어있지 않다면 버튼 활성화
    private fun chkContent(){
        viewModel.questionLen.observe(viewLifecycleOwner){
            val length = it.successOrNull()
            binding.btnFragmentAddQuestionComplete.isEnabled = length != null &&
                    binding.teFragmentAddQuestionExpectation.text.toString().trim().length > 0
        }
    }

    // toolbar 초기화
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar(
            resources.getString(R.string.title_fragment_question_bord),
            isBlack = true,
            isBackAvailable = true
        ){
            popBackStack()
        }
    }
}