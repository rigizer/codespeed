package com.d208.codespeed.ui.mypage

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMyPageBinding
import com.d208.codespeed.ui.base.BaseFragment

private const val TAG = "MyPageFragment_코드스피드"
class MyPageFragment : BaseFragment<FragmentMyPageBinding, MyPageViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_my_page
    override val viewModel: MyPageViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.myPageSideEffects.observe(viewLifecycleOwner) {
            when(it) {
                is MyPageSideEffects.NavigateAppInfoMainFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToAppInfoGraph())
                }
                is MyPageSideEffects.NavigateInterviewHistoryFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToInterviewHistoryFragment())
                }
                is MyPageSideEffects.NavigateUpdateUserFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToUpdateUserFragment(
                        userProfileImg = null,
                        userNickname = "NAME"
                    ))
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("마이페이지", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }
}