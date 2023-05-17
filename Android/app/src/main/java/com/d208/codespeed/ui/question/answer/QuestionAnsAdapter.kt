package com.d208.codespeed.ui.question.answer

import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemFragmentQuestionAnswerBinding

class QuestionAnsAdapter(
    private val viewModel: QuestionAnswerViewModel
) : PagingDataAdapter<AnswerContentUiModel, QuestionAnsAdapter.QuestionAnsHolder>(QuestionAnsDiffUtil) {

    inner class QuestionAnsHolder(
        private val binding: ItemFragmentQuestionAnswerBinding
    ): RecyclerView.ViewHolder(binding.root){
        fun bind(data: AnswerContentUiModel){
            with(binding){
                answerItem = data

                changeRecommendImg(
                    ivItemFragmentQuestionAnswerRecommend,
                    data.isLike
                )

                clickRecommend(
                    ivItemFragmentQuestionAnswerRecommend,
                    tvItemFragmentQuestionAnswerRecommend,
                    data
                )
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): QuestionAnsHolder {
        return QuestionAnsHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_fragment_question_answer,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: QuestionAnsHolder, position: Int) {
        val currentItem = getItem(position)
        if (currentItem != null){
            holder.bind(currentItem)
        }
    }

    // 추천해요 클릭시 상태 변경
    private fun clickRecommend(iv: ImageView, tv: TextView, data: AnswerContentUiModel){
        iv.setOnClickListener {
            viewModel.setAnswerRecommend(data.id)
            data.isLike = !data.isLike
            changeRecommendImg(
                iv,
                data.isLike
            )
            setRecommendCntText(
                tv,
                data
            )
        }
    }

    // 추천해요 숫자 변경
    private fun setRecommendCntText(tv: TextView, data: AnswerContentUiModel){
        if (!data.isLike){
            data.likeCnt = data.likeCnt-1
        } else{
            data.likeCnt = data.likeCnt+1
        }
        tv.text = (data.likeCnt).toString()
    }

    // 추천해요 이미지 변경
    private fun changeRecommendImg(iv: ImageView, recommendState: Boolean){
        if (!recommendState){
            iv.setImageResource(R.drawable.ic_recommend_no_click)
        } else{
            iv.setImageResource(R.drawable.ic_recommend_click)
        }
    }

    object QuestionAnsDiffUtil: DiffUtil.ItemCallback<AnswerContentUiModel>(){
        override fun areItemsTheSame(
            oldItem: AnswerContentUiModel,
            newItem: AnswerContentUiModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: AnswerContentUiModel,
            newItem: AnswerContentUiModel
        ): Boolean {
            return oldItem == newItem
        }
    }
}