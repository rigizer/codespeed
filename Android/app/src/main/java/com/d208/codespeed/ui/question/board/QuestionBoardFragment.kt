package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.LinearSmoothScroller
import androidx.recyclerview.widget.RecyclerView
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionBoardBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.question.BoardData
import com.d208.codespeed.ui.question.board.bottomsheet.SortBottomDialogFragment
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "코스_QuestionBoardFragment"

@AndroidEntryPoint
class QuestionBoardFragment: BaseFragment<FragmentQuestionBoardBinding, QuestionBoardViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_board

    override val viewModel: QuestionBoardViewModel by viewModels()

    private val args: QuestionBoardFragmentArgs by navArgs()

    private lateinit var questionBoardAdapter: QuestionBoardAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }

        viewModel.apply {
            setChipClickStateMap(args.boardData.chipsClickState)

            if(viewModel.listOrder.value == null){
                setListOrder(args.boardData.listOrderNum)
            }
        }

        questionBoardAdapter = QuestionBoardAdapter(viewModel)
        initToolbar()
    }

    @SuppressLint("LongLogTag")
    override fun initDataBinding() {
        viewModel.questionSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuestionBoardSideEffects.NetworkChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_network),
                        binding.chipFragmentQuestionListNetwork
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.OperatingSystemChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_operating_system),
                        binding.chipFragmentQuestionListOperatingSystem
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DatabaseChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_database),
                        binding.chipFragmentQuestionListDatabase
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DataStructureChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_data_structure),
                        binding.chipFragmentQuestionListDataStructure
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.LanguageChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_language),
                        binding.chipFragmentQuestionListLanguage
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DesignPatternChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_design_pattern),
                        binding.chipFragmentQuestionListDesignPattern
                    )
                    viewModel.apply {
                        pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.SortClick -> {
                    showBottomSheet()
                }
                is QuestionBoardSideEffects.WriteFabClick -> {
                    navigate(
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToAddQuestionFragment(
                            boardData = BoardData(
                                viewModel.chipsClickState.value?.successOrNull()!!,
                                viewModel.listOrder.value!!
                            )
                        )
                    )
                }
                is QuestionBoardSideEffects.ListItemClick -> {
                    navigate(
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToQuestionDetailFragment(
                            questionId = it.contentUiModel.id!!,
                            boardData = BoardData(
                                viewModel.chipsClickState.value?.successOrNull()!!,
                                viewModel.listOrder.value!!
                            )
                        )
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        viewModel.apply {
            chipsClickState.observe(viewLifecycleOwner){
                viewModel.categoryIdToString()
                pagingAdapterSubmitList(listOrder.value!!, categoryId.value!!)
            }
        }
        initChipColor()

        binding.rvFragmentQuestionBoard.adapter = questionBoardAdapter
    }

    // 페이징 어댑터에 데이터 보내기
    private fun pagingAdapterSubmitList(order:Int, categoryId: String){
        viewModel.apply {
            getQuestionContent(order, categoryId).observe(viewLifecycleOwner){
                CoroutineScope(Dispatchers.IO).launch {
                    questionBoardAdapter.submitData(it)
                }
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
        binding.rvFragmentQuestionBoard.layoutManager?.startSmoothScroll(smoothScroller)
    }

    // chip 변경사항
    private fun changeChip(key: String, chip: Chip){
        viewModel.changeChipsState(key)
        viewModel.categoryIdToString()
        changeChipColor(key, chip)
    }

    // chip 상태에 따라 배경 색 바꾸기
    private fun changeChipColor(key: String, chip: Chip){
        if (!viewModel.chipsClickState.value!!.successOrNull()!![key]!!){
            with(chip) {
                chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.emerald_200)
                )
                setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(),R.color.emerald_600)))
            }
        } else{
            with(chip) {
                chipBackgroundColor = ColorStateList.valueOf(
                    ContextCompat.getColor(requireContext(), R.color.emerald_400)
                )
                setTextColor(ColorStateList.valueOf(ContextCompat.getColor(requireContext(),R.color.white)))
            }
        }
    }

    // chip 색깔 초기화
    private fun initChipColor(){
        val chipList = listOf(
            binding.chipFragmentQuestionListNetwork,
            binding.chipFragmentQuestionListOperatingSystem,
            binding.chipFragmentQuestionListDatabase,
            binding.chipFragmentQuestionListDataStructure,
            binding.chipFragmentQuestionListLanguage,
            binding.chipFragmentQuestionListDesignPattern
        )

        var idx = 0
        viewModel.chipsClickState.value?.successOrNull()?.forEach { data ->
            changeChipColor(data.key, chipList[idx++])
        }
    }

    // 정렬 바텀시트 설정
    private fun showBottomSheet(){
        val dialog = SortBottomDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setSheetItemClickListener(object : SheetItemClickListener{
            override fun onClicked(itemPosition: Int) {
                viewModel.setListOrder(itemPosition)
                viewModel.listOrder.observe(viewLifecycleOwner){
                    pagingAdapterSubmitList(it!!, viewModel.categoryId.value!!)
                }
            }
        })
    }

    // toolbar 초기화
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar(
            resources.getString(R.string.title_fragment_question_bord),
            isBlack = true,
            isBackAvailable = true
        ){
            popBackStack()
        }
    }
}