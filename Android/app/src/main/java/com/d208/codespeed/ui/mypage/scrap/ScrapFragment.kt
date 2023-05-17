package com.d208.codespeed.ui.mypage.scrap

import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentScrapBinding
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "코스_ScrapFragment"

@AndroidEntryPoint
class ScrapFragment: BaseFragment<FragmentScrapBinding, ScrapViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_scrap

    override val viewModel: ScrapViewModel by viewModels()

    private lateinit var scrapAdapter: ScrapAdapter

    override fun initStartView() {
        scrapAdapter = ScrapAdapter(viewModel)
        initToolbar()
    }

    override fun initDataBinding() {
        viewModel.scrapSideEffect.observe(viewLifecycleOwner){
            when(it){
                is ScrapSideEffects.ListItemClick -> {
                    navigate(
                        ScrapFragmentDirections.actionScrapFragmentToQuestionDetailFragment(
                            questionId = it.contentUiModel.id!!,
                            boardData = viewModel.getBoardData()
                        )
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        pagingAdapterSubmitList()
        binding.rvFragmentScrap.adapter = scrapAdapter
    }

    // 페이징 어댑터에 데이터 보내기
    private fun pagingAdapterSubmitList(){
        viewModel.getScrapContent().observe(viewLifecycleOwner){
            CoroutineScope(Dispatchers.IO).launch {
                scrapAdapter.submitData(it)
            }

            CoroutineScope(Dispatchers.Main).launch{
                delay(100)
                moveRvPosition()
            }
        }
    }

    // 리사이클러뷰 최상단 이동
    private fun moveRvPosition(){
        val smoothScroller: RecyclerView.SmoothScroller by lazy { object :
            LinearSmoothScroller(requireContext()){
            override fun getVerticalSnapPreference() = SNAP_TO_START
        }
        }
        smoothScroller.targetPosition = 0
        binding.rvFragmentScrap.layoutManager?.startSmoothScroll(smoothScroller)
    }

    // toolbar 초기화
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar(
            resources.getString(R.string.title_my_page_scrap_history),
            isBlack = true,
            isBackAvailable = true
        ){
            popBackStack()
        }
    }
}