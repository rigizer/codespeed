package com.d208.codespeed.ui.splash

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Build.VERSION.SDK_INT
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.ViewTreeObserver
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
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

    // 권한설정에 필요한 값들 (추후 추가할 것)
    private val permissionList = if(SDK_INT > Build.VERSION_CODES.R) {
        arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.RECORD_AUDIO,
            Manifest.permission.FOREGROUND_SERVICE
        )
    }else{
        arrayOf(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.WRITE_EXTERNAL_STORAGE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.RECORD_AUDIO,
        )
    }

    // 권한 요청
    private val permissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { isGranted ->
            val allCheck = isGranted.all { it.value }
            if (allCheck) {
                viewModel.getToken()
            } else {
                // 권한 없으면 앱 종료
                toastMessage("권한을 설정해주세요")
                requireActivity().finishAffinity()
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Android 12 부터 SplashScreen으로 대체
        if (SDK_INT <= Build.VERSION_CODES.S) {
            initSplashScreen()
        }
    }

    private fun checkPermission(){
        // R버전 아래부터는 구버전으로 권한요청
        if(SDK_INT < Build.VERSION_CODES.R){
            if(ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.WRITE_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                &&ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.READ_EXTERNAL_STORAGE) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                viewModel.getToken()
            } else{
                permissionLauncher.launch(permissionList)
            }
        }
        // 구버전으로 권한 요청
        else{
            if(ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED
                && ContextCompat.checkSelfPermission(requireActivity(), Manifest.permission.ACCESS_COARSE_LOCATION) == PackageManager.PERMISSION_GRANTED){
                viewModel.getToken()
            } else{
                permissionLauncher.launch(permissionList)
            }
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