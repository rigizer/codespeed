package com.d208.codespeed.ui.home

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentHomeBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.splash.SplashFragmentDirections
import com.d208.codespeed.ui.splash.SplashSideEffects
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "HomeFragment_코스"
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>(){
    override val layoutResourceId: Int
        get() = R.layout.fragment_home

    override val viewModel: HomeViewModel by viewModels()
    private lateinit var homeAdapter : HomeAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
        viewModel.getList()
        homeAdapter = HomeAdapter(viewModel)
    }

    // 뷰모델
    override fun initDataBinding() {
        viewModel.homeSideEffects.observe(viewLifecycleOwner){
            when(it){
                is HomeSideEffects.ShowToast -> {
                    toastMessage(it.content)
                }
                is HomeSideEffects.NavigateInterViewFragment -> {
                    Log.d(TAG, "initDataBinding: navigate interview")
                    navigate(HomeFragmentDirections.actionHomeFragmentToInterviewFragment())
                }
            }
        }
    }

    override fun initAfterBinding() {
        binding.rvHome.adapter = homeAdapter
    }
}