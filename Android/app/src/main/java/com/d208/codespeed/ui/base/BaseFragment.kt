package com.d208.codespeed.ui.base

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import android.widget.Toast
import androidx.appcompat.widget.Toolbar
import androidx.databinding.DataBindingUtil
import androidx.databinding.ViewDataBinding
import androidx.fragment.app.Fragment
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.navigation.NavDirections
import androidx.navigation.fragment.DialogFragmentNavigator
import androidx.navigation.fragment.FragmentNavigator
import androidx.navigation.fragment.findNavController
import com.d208.codespeed.NavigationMainDirections
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.data.remote.TokenExpiredException
import com.d208.codespeed.ui.token.TokenBtnClickListener
import com.d208.codespeed.ui.token.TokenDialogFragment
import com.d208.codespeed.util.extension.applySystemBarInsets
import com.d208.codespeed.util.extension.matchSystemBarsTo
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.crashlytics.FirebaseCrashlytics


abstract class BaseFragment<T : ViewDataBinding, R : BaseViewModel> : Fragment() {

    private var _binding: T? = null
    val binding get() = requireNotNull(_binding)

    /**
     * setContentView로 호출할 Layout의 리소스 Id.
     * ex) R.layout.activity_main
     */
    abstract val layoutResourceId: Int

    /**
     * viewModel 로 쓰일 변수.
     */
    abstract val viewModel: R

    /**
     * 첫번째로 호출.
     * 데이터 바인딩 및 Coroutine 설정.
     * ex) lifecyelScope.launch{}, lifecycleScope.launchWhenStarted{] ..
     */
    abstract fun initStartView()

    /**
     * 두번째로 호출.
     * 데이터 바인딩 및 rxjava 설정.
     * ex) rxjava observe, databinding observe..
     */
    abstract fun initDataBinding()

    /**
     * 바인딩 후 작업
     * ex) viewmodel에서 함수실행
     */
    abstract fun initAfterBinding()

    private var isSetBackButtonValid = false

    /**
     * Loading Dialog 관련해서 사용할 변수
     */
    private val mLoadingDialog: LoadingDialogFragment by lazy { LoadingDialogFragment() }

    // 다이얼로그는 비동기로 추가되므로, 추가되기 전에 응답이 와도 닫을 수 있도록 isAdded 대신 직접 기록
    private var isLoadingDialogShown = false


    private var toast: Toast? = null

    /**
     * Google Analytics 관련 Params
     */
    protected var analytics: FirebaseAnalytics? = null

    // FirebaseCrashlytics Exception 보내기
    private fun sendException(throwable: Throwable) {
        val exception = when (throwable) {
            is ServerNotFoundException -> Exception("msg -> ${throwable.message}", throwable)
            is InternalServerErrorException -> Exception("msg -> ${throwable.message}", throwable)
            else -> Exception(throwable)
        }
        FirebaseCrashlytics.getInstance().recordException(exception)
    }

    // FirebaseAnalytics Screen 보내기
    protected fun sendAnalyticsScreen(screenName: String, screenClass: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.SCREEN_NAME, screenName)
        bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, screenClass)
        analytics?.logEvent(FirebaseAnalytics.Event.SCREEN_VIEW, bundle)
    }

    // FirebaseAnalytics Event 보내기
    protected fun sendAnalyticsEvent(itemId: String, itemName: String) {
        val bundle = Bundle()
        bundle.putString(FirebaseAnalytics.Param.ITEM_ID, itemId)
        bundle.putString(FirebaseAnalytics.Param.SCREEN_CLASS, itemName)
        analytics?.logEvent(FirebaseAnalytics.Event.SELECT_CONTENT, bundle)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        _binding = DataBindingUtil.inflate(inflater, layoutResourceId, container, false)
        binding.lifecycleOwner = viewLifecycleOwner
        initStartView()
        initDataBinding()
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarInsets()
        requireActivity().matchSystemBarsTo(view)
        initAfterBinding()

        viewModel.errorEvent.observe(viewLifecycleOwner) { e ->
            if(e is TokenExpiredException){
                sendException(e)
                makeTokenDialog()
            }
        }

        removeRestoredLoadingDialog()
        viewModel.loadingEvent.observe(viewLifecycleOwner) {
            if (it) showLoadingDialog()
            else dismissLoadingDialog()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        toast?.cancel()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // 백버튼 있는 공통 툴바
    // isBlack true인 경우 백버튼 검정색, false인 경우 백버튼 흰색
    fun Toolbar.initToolbar(
        toolbarTitle: String,
        isBlack: Boolean,
        isBackAvailable: Boolean?,
        backAction: (() -> Unit)?,
    ) {
        this.title = toolbarTitle
        if (isBackAvailable == true) {
            if (isBlack) {
                this.setNavigationIcon(com.d208.codespeed.R.drawable.ic_back_black)
            } else {
                this.setNavigationIcon(com.d208.codespeed.R.drawable.ic_back_white)
            }
        }
        this.setNavigationOnClickListener {
            if (backAction != null) {
                backAction()
            }
        }
    }

    // 로딩 다이얼로그, 즉 로딩창을 띄워줌.
    // 네트워크가 시작될 때 사용자가 무작정 기다리게 하지 않기 위해 작성.
    private fun showLoadingDialog() {
        if (isLoadingDialogShown) return
        isLoadingDialogShown = true
        mLoadingDialog.show(childFragmentManager, LoadingDialogFragment.TAG)
    }

    // 띄워 놓은 로딩 다이얼로그를 없앰.
    private fun dismissLoadingDialog() {
        if (!isLoadingDialogShown) return
        isLoadingDialogShown = false
        childFragmentManager.beginTransaction().remove(mLoadingDialog).commitAllowingStateLoss()
    }

    // 로딩 중 화면이 재생성되면 시스템이 복원한 다이얼로그는 닫을 주체가 없어 계속 남으므로 제거
    private fun removeRestoredLoadingDialog() {
        val restored = childFragmentManager.findFragmentByTag(LoadingDialogFragment.TAG) ?: return
        isLoadingDialogShown = false
        childFragmentManager.beginTransaction().remove(restored).commitAllowingStateLoss()
    }

    // Toast Message 관련 함수
    fun errorToastMessage(e: Throwable?) {
        toast?.cancel()
        toast =
            Toast.makeText(requireContext(), e?.cause?.message ?: "알 수 없는 에러가 발생했습니다.", Toast.LENGTH_SHORT).apply { show() }
    }

    // Toast Message 관련 함수
    fun toastMessage(message: String) {
        toast?.cancel()
        toast = Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).apply { show() }
    }

    // 통신 에러 다이얼로그 생성
    fun showErrorDialog(
        dialog: Dialog,
        lifecycleOwner: LifecycleOwner?,
        cancelable: Boolean = true,
        dismissHandler: (() -> Unit)? = null,
    ) {
        val targetEvent = if (cancelable) Lifecycle.Event.ON_STOP else Lifecycle.Event.ON_DESTROY
        val observer = LifecycleEventObserver { _: LifecycleOwner, event: Lifecycle.Event ->
            if (event == targetEvent && dialog.isShowing) {
                dialog.dismiss()
                dismissHandler?.invoke()
            }
        }
        dialog.show()
        lifecycleOwner?.lifecycle?.addObserver(observer)
        dialog.setOnDismissListener { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    // navigation 중복체크 관리 <- checkNavigation 대신 사용할것
    protected fun Fragment.navigate(directions: NavDirections) {
        val controller = findNavController()
        val currentDestination =
            (controller.currentDestination as? FragmentNavigator.Destination)?.className
                ?: (controller.currentDestination as? DialogFragmentNavigator.Destination)?.className
        if (currentDestination == this.javaClass.name) {
            controller.navigate(directions)
        }
    }

    // 리프레시토큰 만료시 다이얼로그
    fun makeTokenDialog(){
        val dialog = TokenDialogFragment()
        dialog.show(childFragmentManager, null)
        dialog.setBtnClickListener(object : TokenBtnClickListener{
            override fun onClicked(clickState: Boolean) {
                if(clickState){
                    navigate(NavigationMainDirections.actionFragmentToLoginFragment())
                }
            }
        })
    }

    // 뒤로가기
    fun popBackStack() {
        val controller = findNavController()
        controller.popBackStack()
    }

    protected fun hideKeyboard() {
        val ime =
            requireActivity().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        ime.hideSoftInputFromWindow(view?.windowToken, 0)
    }
}