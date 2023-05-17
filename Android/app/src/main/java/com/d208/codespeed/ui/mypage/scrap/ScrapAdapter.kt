package com.d208.codespeed.ui.mypage.scrap

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.databinding.DataBindingUtil
import androidx.paging.PagingDataAdapter
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemFragmentScrapBinding

class ScrapAdapter(
    private val viewModel: ScrapViewModel
) : PagingDataAdapter<ScrapContentUiModel, ScrapAdapter.ScrapHolder>(ScrapDiffUtil) {

    inner class  ScrapHolder(
        private val binding: ItemFragmentScrapBinding
    ): RecyclerView.ViewHolder(binding.root){
        fun bind(data: ScrapContentUiModel){
            with(binding){
                onClickListener = viewModel
                scrapItem = data
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ScrapHolder {
        return ScrapHolder(
            DataBindingUtil.inflate(
                LayoutInflater.from(parent.context),
                R.layout.item_fragment_scrap,
                parent,
                false
            )
        )
    }

    override fun onBindViewHolder(holder: ScrapHolder, position: Int) {
        val currentItem = getItem(position)
        if (currentItem != null){
            holder.bind(currentItem)
        }
    }

    object ScrapDiffUtil: DiffUtil.ItemCallback<ScrapContentUiModel>(){
        override fun areItemsTheSame(
            oldItem: ScrapContentUiModel,
            newItem: ScrapContentUiModel
        ): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(
            oldItem: ScrapContentUiModel,
            newItem: ScrapContentUiModel
        ): Boolean {
            return oldItem == newItem
        }
    }
}