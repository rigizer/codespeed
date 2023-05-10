package com.d208.codespeed.ui.question.board

import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemFragmentQuestionBoardBinding

private const val TAG = "코스_QuestionBoardAdapter"

class QuestionBoardAdapter(
    private val viewModel: QuestionBoardViewModel
): ListAdapter<QuestionContentUiModel, QuestionBoardAdapter.QuestionBoardHolder>(QuestionBoardDiffUtil) {

    inner class QuestionBoardHolder(
        private val binding: ItemFragmentQuestionBoardBinding
    ): RecyclerView.ViewHolder(binding.root){
        fun bind(data: QuestionContentUiModel){
            with(binding){
                onClickListener = viewModel
                questionItem = data
                position = adapterPosition

                changeRecommendImg(
                    ivItemFragmentQuestionBoardRecommend,
                    data.isLike!!
                )

                clickRecommend(
                    ivItemFragmentQuestionBoardRecommend,
                    tvItemFragmentQuestionBoardRecommend,
                    data,
                    adapterPosition
                )
            }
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

    // 추천해요 클릭시 상태 변경
    private fun clickRecommend(iv: ImageView, tv: TextView, data: QuestionContentUiModel, position: Int){
        iv.setOnClickListener {
            viewModel.setQuestionRecommend(data.id!!)
            data.isLike = !data.isLike!!
            changeRecommendImg(
                iv,
                data.isLike!!
            )
            setRecommendCntText(
                tv,
                data,
                position
            )
        }
    }

    // 추천해요 숫자 변경
    private fun setRecommendCntText(tv: TextView, data: QuestionContentUiModel, position: Int){
        if (!data.isLike!!){
            data.likeCnt = data.likeCnt!!-1
        } else{
            data.likeCnt = data.likeCnt!!+1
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

    object QuestionBoardDiffUtil: DiffUtil.ItemCallback<QuestionContentUiModel>(){
        override fun areItemsTheSame(
            oldItem: QuestionContentUiModel,
            newItem: QuestionContentUiModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: QuestionContentUiModel,
            newItem: QuestionContentUiModel
        ): Boolean {
            return oldItem == newItem
        }
    }
}