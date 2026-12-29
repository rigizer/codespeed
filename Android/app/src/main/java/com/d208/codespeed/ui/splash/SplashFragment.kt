package com.d208.codespeed.ui.splash

import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import androidx.fragment.app.viewModels
import com.bumptech.glide.Glide
import com.bumptech.glide.load.engine.DiskCacheStrategy
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentSplashBinding
import com.d208.codespeed.ui.base.BaseFragment
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val TAG = "코스_SplashFragment"

@AndroidEntryPoint
class SplashFragment : BaseFragment<FragmentSplashBinding, SplashViewModel>() {

    override val layoutResourceId: Int = R.layout.fragment_splash
    override val viewModel: SplashViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 12 부터 SplashScreen으로 대체
        if (SDK_INT <= Build.VERSION_CODES.S) {
            initSplashScreen()
        }
    }

    override fun initStartView() {
        Log.d("TAG", "initStartView: check app state...")
        viewModel.getToken()
    }

    override fun initDataBinding() {
        viewModel.navigationEvent.observe(viewLifecycleOwner) {
            when(it){
                // 각 이벤트에 맞게 처리
                is SplashSideEffects.StartLoginFragment -> {
                    navigate(SplashFragmentDirections.actionSplashFragmentToLoginFragment())
                }
                is SplashSideEffects.NavigateHomeFragment -> {
                    navigate(SplashFragmentDirections.actionSplashFragmentToHomeFragment())
                }
            }
        }
    }

    override fun initAfterBinding() {
        Glide.with(requireContext())
            .asGif()
            .load(R.raw.anim_splash)
            .diskCacheStrategy(DiskCacheStrategy.RESOURCE)
            .into(binding.ivSplash)

        CoroutineScope(Dispatchers.Main).launch {
            delay(2000)
            viewModel.changeFragment()
        }
    }

    /**
     * 스플래시 스크린을 막아둠 (커스텀 스플래시로 표시하기 위함)
     * */
    private fun initSplashScreen() {
        val content: View = requireActivity().findViewById(android.R.id.content)
        content.viewTreeObserver.addOnPreDrawListener(
            object : ViewTreeObserver.OnPreDrawListener {
                override fun onPreDraw(): Boolean {
                    return if (viewModel.splashScreenGone.value == false) {
                        content.viewTreeObserver.removeOnPreDrawListener(this)
                        true
                    } else false
                }
            }
        )
    }
}