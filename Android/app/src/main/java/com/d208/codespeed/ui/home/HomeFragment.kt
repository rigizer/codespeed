package com.d208.codespeed.ui.home

import android.content.Context
import androidx.activity.OnBackPressedCallback
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentHomeBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.util.PermissionUtil
import com.gun0912.tedpermission.PermissionListener
import dagger.hilt.android.AndroidEntryPoint

private const val TAG = "HomeFragment_코드스피드"

@AndroidEntryPoint
class HomeFragment : BaseFragment<FragmentHomeBinding, HomeViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_home

    override val viewModel: HomeViewModel by viewModels()
    private lateinit var homeAdapter: HomeAdapter

    private lateinit var callback: OnBackPressedCallback
    private lateinit var mainActivity: MainActivity

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
        callback = object : OnBackPressedCallback(true) { // 뒤로가기 버튼 누르면 앱 종료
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
        with(binding) {
            vm = viewModel
            onClickListener = viewModel
            homeAdapter = HomeAdapter(viewModel, rvHome)
        }
    }

    // 뷰모델
    override fun initDataBinding() {
        viewModel.homeSideEffects.observe(viewLifecycleOwner) {
            when (it) {
                is HomeSideEffects.NavigateQuestionDetailFragment -> {
                    navigate(
                        HomeFragmentDirections.actionHomeFragmentToQuestionDetailFragment(
                            boardData = viewModel.getBoardData(),
                            questionId = it.questionId
                        )
                    )
                }
                is HomeSideEffects.NavigateInterViewFragment -> {
                    navigate(HomeFragmentDirections.actionHomeFragmentToInterviewGraph())
                }
                is HomeSideEffects.NavigateMyPageMainFragment -> {
                    navigate(HomeFragmentDirections.actionHomeFragmentToMyPageFragment())
                }
                is HomeSideEffects.NavigateQuestionBoardFragment -> {
                    navigate(
                        HomeFragmentDirections.actionHomeFragmentToQuestionBoardFragment(
                            boardData = viewModel.getBoardData()
                        )
                    )
                }
                is HomeSideEffects.NavigateQuizStartFragment -> {
                    navigate(HomeFragmentDirections.actionHomeFragmentToQuizGraph())
                }
                is HomeSideEffects.NavigateCsArchiveStartFragment -> {
                    navigate(HomeFragmentDirections.actionHomeFragmentToCsArchiveGraph())
                }
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner) {
            when (it) {
                1 -> showErrorDialog(
                    dialog = ErrorDialog(mainActivity) { viewModel.getUserInfoData() },
                    viewLifecycleOwner
                )
                2 -> showErrorDialog(
                    dialog = ErrorDialog(mainActivity) { viewModel.getList() },
                    viewLifecycleOwner
                )
            }
        }
    }

    override fun initAfterBinding() {
        binding.rvHome.itemAnimator = null
        binding.rvHome.adapter = homeAdapter
        viewModel.getUserInfoData()

        if (viewModel.getIsFirstAccessData()) {
            viewModel.setIsFirstAccessData(false)
            PermissionDialog(requireContext()).show()

            PermissionUtil.getNotificationPermission(object : PermissionListener {
                override fun onPermissionGranted() {
                    toastMessage("알림 권한이 설정되었습니다.")
                }

                override fun onPermissionDenied(deniedPermissions: MutableList<String>?) {
                    toastMessage("알림 권한이 거부되었습니다.")
                }
            })
        }
    }
}