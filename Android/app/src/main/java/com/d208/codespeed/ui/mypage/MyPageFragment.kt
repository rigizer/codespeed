package com.d208.codespeed.ui.mypage

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMyPageBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.mypage.logout.BtnClickListener
import com.d208.codespeed.ui.mypage.logout.LogoutDialogFragment
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "MyPageFragment_코드스피드"

@AndroidEntryPoint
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
                is MyPageSideEffects.Logout -> {
                    makeLogoutDialog()
                }
                is MyPageSideEffects.NavigateAppInfoMainFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToAppInfoGraph())
                }
                is MyPageSideEffects.NavigateInterviewHistoryFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToInterviewHistoryFragment())
                }
                is MyPageSideEffects.NavigateUpdateUserFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToUpdateUserFragment(
                        userProfileImg = viewModel.myPageUserInfo.value?.successOrNull()?.profileImage,
                        userNickname = viewModel.myPageUserInfo.value?.successOrNull()!!.nickname
                    ))
                }
                is MyPageSideEffects.NavigateLoginFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToLoginFragment())
                }
            }
        }

        viewModel.myPageUserInfo.observe(viewLifecycleOwner) {
            when(it) {
                is UiState.Success -> {
                    binding.lpiMyPageExp.apply {
                        max = it.data.maxExp
                        progress = it.data.exp
                    }
                }
                else -> {
                    binding.lpiMyPageExp.apply {
                        max = 0
                        progress = 0
                    }
                }
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner) {
            when(it) {
                1 -> showErrorDialog(dialog = ErrorDialog(requireContext()) {viewModel.getMyPageUserInfoData()}, viewLifecycleOwner)
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        viewModel.getMyPageUserInfoData()
    }

    // 로그아웃 dialog 생성
    private fun makeLogoutDialog(){
        val dialog = LogoutDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setBtnClickListener(object : BtnClickListener {
            override fun onClicked(logoutClick: Boolean) {
                if (logoutClick){
                    viewModel.navigateLoginFragment()
                }
            }
        })
    }

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.initToolbar("마이페이지", isBlack = true, isBackAvailable = true){
            popBackStack()
        }
    }
}