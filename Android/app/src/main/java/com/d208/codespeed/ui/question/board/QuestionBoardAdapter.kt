package com.d208.codespeed.ui.question.board

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemFragmentQuestionBoardBinding

class QuestionBoardAdapter(
    private val viewModel: QuestionBoardViewModel
): ListAdapter<QuestionItemContent, QuestionBoardAdapter.QuestionBoardHolder>(QuestionBoardDiffUtil) {

    inner class QuestionBoardHolder(
        private val binding: ItemFragmentQuestionBoardBinding
    ): RecyclerView.ViewHolder(binding.root){
        fun bind(data: QuestionItemContent){
            with(binding){
                onClickListener = viewModel
                questionItem = data

                changeRecommendImg(
                    ivItemFragmentQuestionBoardRecommend,
                    data.recommendState
                )
            }
            viewModel.setQuestionId(adapterPosition)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionBoardHolder {
        return QuestionBoardHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_fragment_question_board,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: QuestionBoardHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // 좋아요 이미지 변경
    private fun changeRecommendImg(iv: ImageView, recommendState: Boolean){
        iv.isPressed = !recommendState

        iv.setOnClickListener {
            iv.isPressed = !recommendState
        }
    }

    object QuestionBoardDiffUtil: DiffUtil.ItemCallback<QuestionItemContent>(){
        override fun areItemsTheSame(
            oldItem: QuestionItemContent,
            newItem: QuestionItemContent
        ): Boolean {
            return oldItem.nickname == newItem.nickname
        }

        override fun areContentsTheSame(
            oldItem: QuestionItemContent,
            newItem: QuestionItemContent
        ): Boolean {
            return oldItem == newItem
        }
    }
}