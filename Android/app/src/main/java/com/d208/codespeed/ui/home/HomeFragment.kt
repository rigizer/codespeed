package com.d208.codespeed.ui.home

import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentHomeBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.splash.SplashFragmentDirections
import dagger.hilt.android.AndroidEntryPoint


class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>(){
    override val layoutResourceId: Int
        get() = R.layout.fragment_home

    override val viewModel: HomeViewModel by viewModels()
    private lateinit var homeAdapter : HomeAdapter

    override fun initStartView() {
        with(binding){
            vm = viewModel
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
            }
        }
    }

    override fun initAfterBinding() {
        binding.rvHome.adapter = homeAdapter

        // TODO : 민하 확인용, 지우기!!
        binding.button.setOnClickListener {
            navigate(HomeFragmentDirections.actionHomeFragmentToInterviewStartFragment())
        }
    }
}