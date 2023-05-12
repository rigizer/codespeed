package com.d208.codespeed.ui.question.answer

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionAnswerBinding
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@AndroidEntryPoint
class QuestionAnswerFragment : BaseFragment<FragmentQuestionAnswerBinding, QuestionAnswerViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_answer

    override val viewModel: QuestionAnswerViewModel by viewModels()

    private val args:QuestionAnswerFragmentArgs by navArgs()

    private lateinit var questionAnsAdapter: QuestionAnsAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        initToolbar()
        viewModel.getAnswerList(args.questionId)
        questionAnsAdapter = QuestionAnsAdapter(viewModel)
    }

    override fun initDataBinding() {
        viewModel.answerEventHandler.observe(viewLifecycleOwner){
            when(it){
                is QuestionAnswerSideEffects.WriteAnsFabClick -> {
                    navigate(
                        QuestionAnswerFragmentDirections
                            .actionQuestionAnswerFragmentToQuestionAddAnswerFragment(
                                args.questionId,
                                args.questionTitle
                            )
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        pagingAdapterSubmitList()
        binding.rvFragmentQuestionAnswer.adapter = questionAnsAdapter
    }

    // 페이징 어댑터에 데이터 보내기
    private fun pagingAdapterSubmitList(){
        viewModel.apply {
            answerList.observe(viewLifecycleOwner){
                getAnswerContent()?.observe(viewLifecycleOwner){
                    CoroutineScope(Dispatchers.IO).launch {
                        questionAnsAdapter.submitData(it)
                    }
                }
            }
        }
    }

    // toolbar 초기화
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar(
            resources.getString(R.string.title_question_answer),
            isBlack = true,
            isBackAvailable = true
        ){
            popBackStack()
        }
    }
}