package com.d208.codespeed.ui.archive.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.databinding.ViewpagerCsArchiveContentItemBinding
import com.d208.codespeed.ui.archive.model.ContentModel

class CsArchiveViewPagerAdapter(val context: Context, val data: List<ContentModel>): RecyclerView.Adapter<CsArchiveViewPagerAdapter.CsArchiveViewPagerViewHolder>() {
    inner class CsArchiveViewPagerViewHolder(val binding: ViewpagerCsArchiveContentItemBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(data: ContentModel) {
            binding.apply {
                tvCsArchiveContentQuestion.text = data.title
                tvCsArchiveContentAnswer.text = data.content
            }
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): CsArchiveViewPagerViewHolder {
        return CsArchiveViewPagerViewHolder(ViewpagerCsArchiveContentItemBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: CsArchiveViewPagerViewHolder, position: Int) {
        holder.apply {
            bind(data[position])
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }
}