package com.d208.codespeed.ui.mypage

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.appcompat.widget.Toolbar
import androidx.core.app.NotificationManagerCompat
import androidx.fragment.app.viewModels
import com.d208.codespeed.BuildConfig
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentMyPageBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.ui.mypage.delete_account.DeleteAccountBtnClickListener
import com.d208.codespeed.ui.mypage.delete_account.DeleteAccountDialogFragment
import com.d208.codespeed.ui.mypage.logout.LogoutBtnClickListener
import com.d208.codespeed.ui.mypage.logout.LogoutDialogFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MyPageFragment : BaseFragment<FragmentMyPageBinding, MyPageViewModel>() {
    override val layoutResourceId: Int = R.layout.fragment_my_page
    override val viewModel: MyPageViewModel by viewModels()

    override fun initStartView() {
        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }

        viewModel.getMyPageUserInfoData()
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
                is MyPageSideEffects.NavigateScrapFragment -> {
                    navigate(MyPageFragmentDirections.actionMyPageFragmentToScrapFragment())
                }
                is MyPageSideEffects.DeleteAccount -> {
                    makeDeleteAccountDialog()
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

        binding.smMyPageAlarm.setOnClickListener {
            goToNotificationSettings()
        }
    }

    override fun onResume() {
        super.onResume()
        binding.smMyPageAlarm.isChecked = NotificationManagerCompat.from(requireContext()).areNotificationsEnabled()
    }

    private fun goToNotificationSettings() {
        val intent = Intent()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            intent.action = Settings.ACTION_APP_NOTIFICATION_SETTINGS
            intent.putExtra(Settings.EXTRA_APP_PACKAGE, BuildConfig.APPLICATION_ID)
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            intent.action = "android.settings.APP_NOTIFICATION_SETTINGS"
            intent.putExtra("app_package", BuildConfig.APPLICATION_ID)
            intent.putExtra("app_uid", requireContext().applicationInfo.uid)
        } else {
            intent.action = Settings.ACTION_APPLICATION_DETAILS_SETTINGS
            intent.addCategory(Intent.CATEGORY_DEFAULT)
            intent.data = Uri.parse("package:" + BuildConfig.APPLICATION_ID)
        }
        startActivity(intent)
    }

    // 로그아웃 dialog 생성
    private fun makeLogoutDialog(){
        val dialog = LogoutDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setBtnClickListener(object : LogoutBtnClickListener {
            override fun onClicked(logoutClick: Boolean) {
                if (logoutClick){
                    viewModel.navigateLoginFragment()
                }
            }
        })
    }

    // 회원탈퇴 dialog 생성
    private fun makeDeleteAccountDialog(){
        val dialog = DeleteAccountDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setBtnClickListener(object : DeleteAccountBtnClickListener{
            override fun onClicked(delAccountClick: Boolean) {
                if (delAccountClick){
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