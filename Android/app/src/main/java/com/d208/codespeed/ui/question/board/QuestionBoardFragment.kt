package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionBoardBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.question.board.bottomsheet.SortBottomDialogFragment
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "코스_QuestionBoardFragment"

@AndroidEntryPoint
class QuestionBoardFragment: BaseFragment<FragmentQuestionBoardBinding, QuestionBoardViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_question_board

    override val viewModel: QuestionBoardViewModel by viewModels()
    private lateinit var questionBoardAdapter: QuestionBoardAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        initToolbar()
        viewModel.getChipsClickStateMap()
        viewModel.setCategoryId("0")
        viewModel.setListOrder(0)
        questionBoardAdapter = QuestionBoardAdapter(viewModel)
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
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.OperatingSystemChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_operating_system),
                        binding.chipFragmentQuestionListOperatingSystem
                    )
                    viewModel.apply {
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DatabaseChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_database),
                        binding.chipFragmentQuestionListDatabase
                    )
                    viewModel.apply {
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DataStructureChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_data_structure),
                        binding.chipFragmentQuestionListDataStructure
                    )
                    viewModel.apply {
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.LanguageChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_language),
                        binding.chipFragmentQuestionListLanguage
                    )
                    viewModel.apply {
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.DesignPatternChipClick -> {
                    changeChip(
                        resources.getString(R.string.category_design_pattern),
                        binding.chipFragmentQuestionListDesignPattern
                    )
                    viewModel.apply {
                        getQuestionList(listOrder.value!!, categoryId.value!!)
                    }
                }
                is QuestionBoardSideEffects.SortClick -> {
                    showBottomSheet()
                }
                is QuestionBoardSideEffects.WriteFabClick -> {
                    navigate(
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToAddQuestionFragment()
                    )
                }
                is QuestionBoardSideEffects.ListItemClick -> {
                    navigate(
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToQuestionDetailFragment(
                            it.contentUiModel.id!!
                        )
                    )
                }
            }
        }
    }

    override fun initAfterBinding() {
        viewModel.apply {
            getQuestionList(listOrder.value!!, categoryId.value!!)
        }

        binding.rvFragmentQuestionBoard.adapter = questionBoardAdapter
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
            chip.chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.emerald_200)
            )
        } else{
            chip.chipBackgroundColor = ColorStateList.valueOf(
                ContextCompat.getColor(requireContext(), R.color.emerald_400)
            )
        }
    }

    private fun showBottomSheet(){
        val dialog = SortBottomDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setSheetItemClickListener(object : SheetItemClickListener{
            override fun onClicked(itemPosition: Int) {
                viewModel.setListOrder(itemPosition)
                viewModel.listOrder.observe(viewLifecycleOwner){
                    viewModel.getQuestionList(it!!, viewModel.categoryId.value!!)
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