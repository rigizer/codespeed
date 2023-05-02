package com.d208.codespeed.ui.mypage

import androidx.appcompat.widget.Toolbar
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMyPageBinding
import com.d208.codespeed.ui.base.BaseFragment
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
                        userProfileImg = null,
                        userNickname = "NAME"
                    ))
                }
                is MyPageSideEffects.NavigateLoginFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToLoginFragment())
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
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