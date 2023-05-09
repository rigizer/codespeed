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
        viewModel.setCategoryId(0)
        viewModel.setListOrder(0)
        questionBoardAdapter = QuestionBoardAdapter(viewModel)
    }

    @SuppressLint("LongLogTag")
    override fun initDataBinding() {
        viewModel.questionSideEffect.observe(viewLifecycleOwner){
            when(it){
                is QuestionBoardSideEffects.NetworkChipClick -> {
                    viewModel.setCategoryId(1)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_network),
                        binding.chipFragmentQuestionListNetwork
                    )
                }
                is QuestionBoardSideEffects.OperatingSystemChipClick -> {
                    viewModel.setCategoryId(2)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_operating_system),
                        binding.chipFragmentQuestionListOperatingSystem
                    )
                }
                is QuestionBoardSideEffects.DatabaseChipClick -> {
                    viewModel.setCategoryId(3)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_database),
                        binding.chipFragmentQuestionListDatabase
                    )
                }
                is QuestionBoardSideEffects.DataStructureChipClick -> {
                    viewModel.setCategoryId(4)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_data_structure),
                        binding.chipFragmentQuestionListDataStructure
                    )
                }
                is QuestionBoardSideEffects.LanguageChipClick -> {
                    viewModel.setCategoryId(5)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_language),
                        binding.chipFragmentQuestionListLanguage
                    )
                }
                is QuestionBoardSideEffects.DesignPatternChipClick -> {
                    viewModel.setCategoryId(6)
                    viewModel.categoryId.observe(viewLifecycleOwner){ categoryId ->
                        viewModel.getQuestionList(viewModel.listOrder.value!!, categoryId!!)
                    }
                    changeChip(
                        resources.getString(R.string.category_design_pattern),
                        binding.chipFragmentQuestionListDesignPattern
                    )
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
        viewModel.listOrder.observe(viewLifecycleOwner){
            viewModel.getQuestionList(it!!, viewModel.categoryId.value!!)
        }

        binding.rvFragmentQuestionBoard.adapter = questionBoardAdapter
    }

    // chip 변경사항
    private fun changeChip(key: String, chip: Chip){
        viewModel.changeChipsState(key)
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