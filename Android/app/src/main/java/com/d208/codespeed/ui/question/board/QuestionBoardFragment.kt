package com.d208.codespeed.ui.question.board

import android.annotation.SuppressLint
import android.content.res.ColorStateList
import android.util.Log
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentQuestionBoardBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.question.ChipClickState
import com.d208.codespeed.ui.question.board.bottomsheet.SortBottomDialogFragment
import com.google.android.material.chip.Chip
import dagger.hilt.android.AndroidEntryPoint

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
            setChipClickStateMap(args.chipClickMap)
            setListOrder(0)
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
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToAddQuestionFragment(
                            chipClickMap = ChipClickState(viewModel.chipsClickState.value?.successOrNull()!!)
                        )
                    )
                }
                is QuestionBoardSideEffects.ListItemClick -> {
                    navigate(
                        QuestionBoardFragmentDirections.actionQuestionBoardFragmentToQuestionDetailFragment(
                            questionId = it.contentUiModel.id!!,
                            chipClickMap = ChipClickState(viewModel.chipsClickState.value?.successOrNull()!!)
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
                getQuestionList(listOrder.value!!, categoryId.value!!)
            }
        }
        initChipColor()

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