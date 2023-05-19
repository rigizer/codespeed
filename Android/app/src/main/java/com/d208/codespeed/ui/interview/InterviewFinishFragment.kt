package com.d208.codespeed.ui.interview

import android.content.Context
import android.graphics.Typeface
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.navArgs
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewFinishBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.github.mikephil.charting.components.XAxis.XAxisPosition
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "InterviewFinish_코드스피드"

@AndroidEntryPoint
class InterviewFinishFragment : BaseFragment<FragmentInterviewFinishBinding, InterviewViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_interview_finish
    override val viewModel: InterviewViewModel by navGraphViewModels(R.id.interviewGraph) {
        defaultViewModelProviderFactory
    }
    val args: InterviewFinishFragmentArgs by navArgs()

    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.interviewSideEffects.observe(viewLifecycleOwner){
            when(it){
                is InterviewSideEffects.NavigateFirstDetailFragment -> navigate(InterviewFinishFragmentDirections.actionInterviewFinishFragmentToInterviewDetailFragment())
                is InterviewSideEffects.NavigateSecondDetailFragment -> navigate(InterviewFinishFragmentDirections.actionInterviewFinishFragmentToInterviewDetailFragment())
                is InterviewSideEffects.NavigateThirdDetailFragment -> navigate(InterviewFinishFragmentDirections.actionInterviewFinishFragmentToInterviewDetailFragment())
                is InterviewSideEffects.NavigateHomerFragment -> navigate(InterviewFinishFragmentDirections.actionInterviewFinishFragmentToHomeFragment())
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner){
            when(it){
                3 -> showErrorDialog(dialog = ErrorDialog(mainActivity) { viewModel.getInterviewResultData()}, viewLifecycleOwner)
            }
        }
    }

    override fun initAfterBinding() {
        initBarChart()
        initToolbar()
        prepareChartData(createChartData(args.attitudeResultList.reversedArray()))
        viewModel.getInterviewResultData()
    }

    private fun initToolbar() {
        val toolbar: Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("면접 결과", isBlack = false, isBackAvailable = true) {
            popBackStack()
        }
    }

    private fun initBarChart() {
        val chart = binding.hbcInterviewFinishScore

        chart.apply {
            setExtraOffsets(0f, 0f, 40f, 0f)
            setTouchEnabled(false)
            setFitBars(false)
            animateY(1000)
            setDrawBarShadow(true)

            xAxis.apply {
                setDrawAxisLine(false)
                setDrawGridLines(false)
                granularity = 1f
                position = XAxisPosition.BOTTOM

                val labels = arrayOf("1번", "2번", "3번")
                labels.reverse()
                xAxis.valueFormatter = IndexAxisValueFormatter(labels)

                textSize = 12f
                typeface = Typeface.DEFAULT_BOLD
                gridLineWidth = 25f
                gridColor = ContextCompat.getColor(requireContext(), R.color.grey_300)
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
            color = ContextCompat.getColor(requireContext(), R.color.emerald_400)
            setDrawIcons(false)
            setDrawValues(true)
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return value.toInt().toString() + "점"
                }
            }
            barShadowColor = ContextCompat.getColor(requireContext(), R.color.grey_200)
        }

        val data = BarData(dataSet)
        data.barWidth = 0.65f
        data.setValueTextSize(12f)
        data.setValueTypeface(Typeface.DEFAULT_BOLD)
        return data
    }

    private fun prepareChartData(barData: BarData) {
        binding.hbcInterviewFinishScore.apply {
            data = barData
            invalidate()
        }
    }
}