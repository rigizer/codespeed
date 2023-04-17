package com.d208.codespeed.ui.home

import android.view.LayoutInflater
import android.view.ViewGroup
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
class HomeAdapter(private val viewModel : HomeViewModel) : ListAdapter<HomeUiModel, HomeAdapter.HomeHolder>(HomeDiffUtil) {

    inner class HomeHolder(private val binding: ItemHomeListBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(data: HomeUiModel) {
            with(binding){
                home = data
                onClickListener = viewModel
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): HomeHolder {
        return HomeHolder(DataBindingUtil.inflate(LayoutInflater.from(parent.context), R.layout.item_home_list, parent, false))
    }

    override fun onBindViewHolder(holder: HomeHolder, position: Int) {
        holder.bind(getItem(position))
    }

    // DiffUtil은 더 좋은 방법있으면 알려주세오
    object HomeDiffUtil : DiffUtil.ItemCallback<HomeUiModel>() {
        override fun areItemsTheSame(oldItem: HomeUiModel, newItem: HomeUiModel): Boolean {
            return oldItem.title == newItem.title
        }

        override fun areContentsTheSame(oldItem: HomeUiModel, newItem: HomeUiModel): Boolean {
            return oldItem == newItem
        }
    }

}