package com.d208.codespeed.ui.home

import android.content.Context
import android.util.Log
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentHomeBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment

private const val TAG = "HomeFragment_코스"
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>(){
    override val layoutResourceId: Int
        get() = R.layout.fragment_home

    override val viewModel: HomeViewModel by viewModels()
    private lateinit var homeAdapter : HomeAdapter

    private lateinit var callback: OnBackPressedCallback
    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
        callback = object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                mainActivity.finish()
            }
        }
        mainActivity.onBackPressedDispatcher.addCallback(this, callback)
    }

    override fun onDetach() {
        super.onDetach()
        callback.remove()
    }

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
                    navigate(HomeFragmentDirections.actionHomeFragmentToInterviewGraph())
                }
                is HomeSideEffects.NavigateMyPageMainFragment -> {
                    navigate(HomeFragmentDirections.actionHomeFragmentToMyPageFragment())
                }
            }
        }
    }

    override fun initAfterBinding() {
        binding.rvHome.adapter = homeAdapter
    }
}