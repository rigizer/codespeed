package com.d208.codespeed.ui.mypage

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMypageBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.mypage.logout.BtnClickListener
import com.d208.codespeed.ui.mypage.logout.LogoutDialogFragment

private const val TAG = "코스_MypageFragment"

class MypageFragment: BaseFragment<FragmentMypageBinding, MypageViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_mypage

    override val viewModel: MypageViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.mypageSideEffects.observe(viewLifecycleOwner){
            when(it){
                is MypageSideEffects.Logout -> {
                    makeLogoutDialog()
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    // 로그아웃 dialog 생성
    private fun makeLogoutDialog(){
        val dialog = LogoutDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setBtnClickListener(object : BtnClickListener{
            override fun onClicked(logoutClick: Boolean) {
                if (logoutClick){
                    navigate(
                        MypageFragmentDirections.actionMypageFragmentToLoginFragment()
                    )
                }
            }
        })
    }
}