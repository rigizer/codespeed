package com.d208.codespeed.ui.archive.fragment

import android.util.Log
import android.view.View
import android.view.animation.AlphaAnimation
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.fragment.navArgs
import androidx.navigation.navGraphViewModels
import androidx.viewpager2.widget.ViewPager2
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentCsArchiveBinding
import com.d208.codespeed.ui.archive.CsArchiveSideEffects
import com.d208.codespeed.ui.archive.CsArchiveViewModel
import com.d208.codespeed.ui.archive.adapter.CsArchiveViewPagerAdapter
import com.d208.codespeed.ui.archive.model.ContentModel
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.SwipeDialogFragment
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers.Main
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "CsArchiveFragment_코스"
@AndroidEntryPoint
class CsArchiveFragment : BaseFragment<FragmentCsArchiveBinding, CsArchiveViewModel>() {
    override val layoutResourceId = R.layout.fragment_cs_archive
    override val viewModel: CsArchiveViewModel by navGraphViewModels(R.id.csArchiveGraph) {
        defaultViewModelProviderFactory
    }
    val args: CsArchiveFragmentArgs by navArgs()

    private lateinit var csArchiveViewPagerAdapter: CsArchiveViewPagerAdapter
    private val mSwipeDialog: SwipeDialogFragment by lazy { SwipeDialogFragment() }

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }

        viewModel.getCsArchive(args.categoryIdx, 0, 99)
    }

    override fun initDataBinding() {
        viewModel.apply {
            csArchive.observe(viewLifecycleOwner) {
                when(it) {
                    is UiState.Success -> {
                        initMaxVal(it.data.totalElements)
                        initViewPager(it.data.content)
                        showSwipeDialog()
                    }
                    else -> {}
                }
            }

            csArchiveSideEffects.observe(viewLifecycleOwner) {
                when(it) {
                    CsArchiveSideEffects.NavigateCsArchiveFinishFragment -> {
                        navigate(CsArchiveFragmentDirections.actionCsArchiveFragmentToCsArchiveFinishFragment())
                    }
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun showSwipeDialog() {
        CoroutineScope(Main).launch {
            if (!mSwipeDialog.isAdded) mSwipeDialog.show(childFragmentManager, mSwipeDialog.tag)
            delay(2000)
            if (mSwipeDialog.isAdded) mSwipeDialog.dismiss()
        }
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar(args.category, isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initMaxVal(maxVal: Int) {
        binding.apply {
            lpiCsArchive.max = maxVal
        }
    }

    private fun initViewPager(content: List<ContentModel>) {
        csArchiveViewPagerAdapter = CsArchiveViewPagerAdapter(requireContext(), content)

        binding.apply {
            vpCsArchive.adapter = csArchiveViewPagerAdapter
            vpCsArchive.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
                override fun onPageSelected(position: Int) {
                    super.onPageSelected(position)
                    lpiCsArchive.progress = position + 1
                    tvCsArchiveProgressCur.text = "${position + 1}"
                    
                    if (position == content.size - 1) {
                        btnCsArchiveFinish.apply {
                            if (visibility == View.GONE) {
                                visibility = View.VISIBLE
                                animation = AlphaAnimation(0f, 1f).apply {
                                    duration = 300
                                }
                            }
                        }
                    } else {
                        btnCsArchiveFinish.apply {
                            if (visibility == View.VISIBLE) {
                                visibility = View.GONE
                            }
                        }
                    }
                }
            })
        }
    }
}