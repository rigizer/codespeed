package com.d208.codespeed.ui.question.detail

import android.util.Log
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionDetailBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull

private const val TAG = "코스_QuestionDetailFragment"

class QuestionDetailFragment: BaseFragment<FragmentQuestionDetailBinding, QuestionDetailViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_detail

    override val viewModel: QuestionDetailViewModel by viewModels()

    private val args: QuestionDetailFragmentArgs by navArgs()

    override fun initStartView() {
        with(binding){
            onClickListener = viewModel
            questionItem = args.commentItem
        }
        initToolbar()
        viewModel.setQuestionId(args.questionId)
        viewModel.getCommentItem()
    }

    override fun initDataBinding() {
        viewModel.questionDetailSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuestionDetailSideEffects.BookMarkClick -> {
                    changeBookMarkImg(!args.commentItem!!.recommendState)
                }
                is QuestionDetailSideEffects.RecommendClick -> {
                    changeRecommendImg(args.commentItem!!.recommendState)
                }
                is QuestionDetailSideEffects.CommentClick -> {
                    navigate(
                        QuestionDetailFragmentDirections.actionQuestionDetailFragmentToQuestionAnswerFragment()
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        if(args.commentItem != null){ // Api 호출해서 commentItem에 띄워야함
            changeBookMarkImg(args.commentItem!!.recommendState)

            with(binding){
                ivFragmentQuestionDetailRecommend.isPressed = !args.commentItem!!.recommendState
            }

            viewModel.questionCommentItem.observe(viewLifecycleOwner){
                setViewVisible(it.successOrNull())
            }
        } else{
            setViewVisible(null)
        }
    }

    // 답변 레이아웃 visibility 변경
    private fun setViewVisible(commentItem: QuestionCommentItem?){
        binding.apply {
            questionCommentItem = commentItem

            if (commentItem != null){
                clFragmentQuestionDetailBestAnaswer.visibility = View.VISIBLE
                clFragmentQuestionDetailNoanaswer.visibility = View.GONE
            } else{
                clFragmentQuestionDetailBestAnaswer.visibility = View.GONE
                clFragmentQuestionDetailNoanaswer.visibility = View.VISIBLE
            }
        }

    }

    // 북마크 이미지 변경
    private fun changeBookMarkImg(recommendState: Boolean){
        with(binding){
            if (!recommendState){
                ivFragmentQuestionDetailBookmark.setImageResource(R.drawable.ic_bookmark_click)
            } else{
                ivFragmentQuestionDetailBookmark.setImageResource(R.drawable.ic_bookmark_no_click)
            }
        }
    }

    // 좋아요 이미지 변경
    private fun changeRecommendImg(recommendState: Boolean){
        with(binding){
            ivFragmentQuestionDetailRecommend.setOnClickListener {
                ivFragmentQuestionDetailRecommend.isPressed = !recommendState
            }
        }
    }

    // toolbar 초기화
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar(
            resources.getString(R.string.title_fragment_question_bord),
            isBlack = false,
            isBackAvailable = false
        ){
            popBackStack()
        }
    }
}