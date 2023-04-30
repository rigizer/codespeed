package com.d208.codespeed.ui.home

import android.annotation.SuppressLint
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import android.view.ViewTreeObserver
import androidx.databinding.DataBindingUtil
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemHomeListBinding


/**
 * RecyclerView의 어댑터
 * viewModel은 인터페이스의 구현체이기 때문에 사용가능
 * */
private const val TAG = "HomeAdapter_코드스피드"
class HomeAdapter(private val viewModel : HomeViewModel, private val recyclerView: RecyclerView) : ListAdapter<BestQuestionUiModel, HomeAdapter.HomeHolder>(HomeDiffUtil) {

    private var recyclerViewHeight = 0

    init {
        // RecyclerView 높이 값 계산하기
        recyclerView.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                recyclerViewHeight = recyclerView.height
                 recyclerView.viewTreeObserver.removeOnGlobalLayoutListener(this)
            }
        })
    }

    inner class HomeHolder(private val binding: ItemHomeListBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(data: BestQuestionUiModel) {
            with(binding){
                bestQuestion = data
                onClickListener = viewModel
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeHolder {
        return HomeHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_home_list, parent, false))
    }

    override fun onBindViewHolder(holder: HomeHolder, position: Int) {
        holder.bind(getItem(position))
        holder.itemView.layoutParams.height = recyclerViewHeight / 6 // 아이템 뷰 높이 설정
    }

    // DiffUtil은 더 좋은 방법있으면 알려주세오
    object HomeDiffUtil : DiffUtil.ItemCallback<BestQuestionUiModel>() {
        override fun areItemsTheSame(oldItem: BestQuestionUiModel, newItem: BestQuestionUiModel): Boolean {
            return oldItem.categoryName == newItem.categoryName
        }

        override fun areContentsTheSame(oldItem: BestQuestionUiModel, newItem: BestQuestionUiModel): Boolean {
            return oldItem == newItem
        }
    }
}