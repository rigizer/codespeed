package com.d208.codespeed.ui.question.answer

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemFragmentQuestionAnswerBinding

class QuestionAnsAdapter
    : ListAdapter<AnswerContentUiModel, QuestionAnsAdapter.QuestionAnsHolder>(QuestionAnsDiffUtil) {

        inner class QuestionAnsHolder(
            private val binding: ItemFragmentQuestionAnswerBinding
        ): RecyclerView.ViewHolder(binding.root){
            fun bind(data: AnswerContentUiModel){
                with(binding){
                    answerItem = data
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
        holder.bind(getItem(position))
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