package com.d208.codespeed.ui.question.detail

import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionDetailBinding
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "코스_QuestionDetailFragment"

@AndroidEntryPoint
class QuestionDetailFragment: BaseFragment<FragmentQuestionDetailBinding, QuestionDetailViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_detail

    override val viewModel: QuestionDetailViewModel by viewModels()

    private val args: QuestionDetailFragmentArgs by navArgs()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        initToolbar()
        viewModel.setQuestionId(args.questionId)
    }

    override fun initDataBinding() {
        viewModel.questionDetailSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuestionDetailSideEffects.BookMarkClick -> {
                    viewModel.setBookmark(viewModel.questionId.value!!)
                }
                is QuestionDetailSideEffects.RecommendClick -> {
                    viewModel.setRecommend(viewModel.questionId.value!!)
                }
                is QuestionDetailSideEffects.CommentClick -> {
                    navigate(
                        QuestionDetailFragmentDirections.actionQuestionDetailFragmentToQuestionAnswerFragment(
                            questionId = viewModel.questionId.value!!,
                            questionTitle = viewModel.questionContent.value?.title!!
                        )
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        viewModel.apply {
            questionId.observe(viewLifecycleOwner){
                getQuestionDetail(it)
                getBestAnswer(it)
            }

            questionContent.observe(viewLifecycleOwner){
                setBookmarkState(it.bookmark!!)
                setRecommendState(it.like!!)
                setRecommendCnt(it.likeCnt!!)
            }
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