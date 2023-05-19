package com.d208.codespeed.ui.mypage.itvhistory

import android.content.Context
import android.graphics.Typeface
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.ItemInterviewHistoryListBinding
import com.d208.codespeed.util.extension.toDate
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter

class InterviewHistoryListAdapter(val context: Context, val data: List<InterviewHistoryModel>, val viewModel: InterviewHistoryViewModel): RecyclerView.Adapter<InterviewHistoryListAdapter.InterviewHistoryViewHolder>() {
    inner class InterviewHistoryViewHolder(val binding: ItemInterviewHistoryListBinding): RecyclerView.ViewHolder(binding.root) {
        fun bind(interviewHistoryData: InterviewHistoryModel, position: Int) {
            binding.apply {
                onClickListener = viewModel
                vm = viewModel
                interviewResultList = interviewHistoryData.resultList

                setGraph(binding)

                hbcInterviewHistoryScore.apply {
                    data = createChartData(interviewHistoryData.scoreList.toIntArray().reversedArray())
                    invalidate()
                }

                tvInterviewHistoryDate.text = (interviewHistoryData.createdAt * 1000).toDate()

                cirInterviewHistory1.setAttrs(interviewHistoryData.resultList[0].result)
                cirInterviewHistory2.setAttrs(interviewHistoryData.resultList[1].result)
                cirInterviewHistory3.setAttrs(interviewHistoryData.resultList[2].result)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): InterviewHistoryViewHolder {
        return InterviewHistoryViewHolder(ItemInterviewHistoryListBinding.inflate(LayoutInflater.from(parent.context), parent, false))
    }

    override fun onBindViewHolder(holder: InterviewHistoryViewHolder, position: Int) {
        holder.apply {
            bind(data[position], position)
        }
    }

    override fun getItemCount(): Int {
        return data.size
    }

    private fun setGraph(binding: ItemInterviewHistoryListBinding) {
        binding.hbcInterviewHistoryScore.apply {
            setTouchEnabled(false)
            setFitBars(false)
            setDrawBarShadow(true)

            xAxis.apply {
                setDrawAxisLine(false)
                setDrawGridLines(false)
                granularity = 1f
                position = XAxis.XAxisPosition.BOTTOM

                val labels = arrayOf("1번", "2번", "3번")
                labels.reverse()
                xAxis.valueFormatter = IndexAxisValueFormatter(labels)

                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gridLineWidth = 25f
                gridColor = ContextCompat.getColor(context, R.color.grey_300)
            }

            axisLeft.apply {
                setDrawAxisLine(false)
                setDrawGridLines(false)
                axisMinimum = 0f
                axisMaximum = 100f
                setDrawLabels(false)
            }

            axisRight.isEnabled = false
            legend.isEnabled = false
            description.isEnabled = false
        }
    }

    private fun createChartData(attitudeResultList: IntArray): BarData {
        val values: ArrayList<BarEntry> = ArrayList()

        for (i in 0 until 3) {
            val x = i.toFloat()
            val y = attitudeResultList[i].toFloat()
            values.add(BarEntry(x, y))
        }

        val dataSet = BarDataSet(values, "score")
        dataSet.apply {
            color = ContextCompat.getColor(context, R.color.emerald_400)
            setDrawIcons(false)
            setDrawValues(true)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString() + "점"
                }
            }
            barShadowColor = ContextCompat.getColor(context, R.color.grey_200)
        }

        val data = BarData(dataSet)
        data.barWidth = 0.65f
        data.setValueTextSize(12f)
        data.setValueTypeface(Typeface.DEFAULT_BOLD)
        return data
    }
}