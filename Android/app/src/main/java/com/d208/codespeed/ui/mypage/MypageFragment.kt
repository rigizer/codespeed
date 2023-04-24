package com.d208.codespeed.ui.mypage

import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMypageBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.mypage.delete_account.DeleteAccountDialogFragment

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
                is MypageSideEffects.DeleteAccount -> {
                    DeleteAccountDialogFragment().show(childFragmentManager, null)
                }
            }
        }
    }

    override fun initAfterBinding() {
    }
}