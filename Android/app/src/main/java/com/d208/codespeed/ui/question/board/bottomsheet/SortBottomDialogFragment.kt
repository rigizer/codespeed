package com.d208.codespeed.ui.question.board.bottomsheet

import com.d208.codespeed.R
import com.d208.codespeed.databinding.BottomsheetQuestionBoardSortBinding
import com.d208.codespeed.ui.base.BaseBottomSheetDialogFragment
import com.d208.codespeed.ui.question.board.SheetItemClickListener

private const val TAG = "코스_SortBottomDialogFragment"

class SortBottomDialogFragment
    : BaseBottomSheetDialogFragment<BottomsheetQuestionBoardSortBinding>() {
    override val layoutResourceId: Int
        get() = R.layout.bottomsheet_question_board_sort

    private val viewModel = SortBottomsheetViewModel()

    override fun initStartView() {
        with(binding){
            onClickListener = viewModel
        }
        requireView().setBackgroundResource(R.drawable.bg_rect_radius20_white)
    }

    override fun initDataBinding() {
        viewModel.bottomSheetSideEffect.observe(viewLifecycleOwner){
            when(it){
                is SortBottomsheetSideEffects.RecommendSort -> {
                    sheetItemClickListener.onClicked(0)
                    dismiss()
                }
                is SortBottomsheetSideEffects.DateSort -> {
                    sheetItemClickListener.onClicked(1)
                    dismiss()
                }
                is SortBottomsheetSideEffects.CommentSort -> {
                    sheetItemClickListener.onClicked(2)
                    dismiss()
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    override fun getTheme(): Int {
        return R.style.BottomSheetDialogStyle
    }

    private lateinit var sheetItemClickListener: SheetItemClickListener
    fun setSheetItemClickListener(listener: SheetItemClickListener){
        sheetItemClickListener = listener
    }
}