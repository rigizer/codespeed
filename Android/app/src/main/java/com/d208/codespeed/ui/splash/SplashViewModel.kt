package com.d208.codespeed.ui.splash

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.auth.GetJwtByKakaoAPI
import com.d208.codespeed.ui.base.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "코스_SplashViewModel"
@HiltViewModel
class SplashViewModel @Inject constructor(
    private val getJwtByKakaoAPI: GetJwtByKakaoAPI
): BaseViewModel() {

    // MutableLiveData는 여러번 사용될 때 (데이터)
    private val _splashScreenGone: MutableLiveData<Boolean> = MutableLiveData(false)
    val splashScreenGone: LiveData<Boolean> get() = _splashScreenGone

    // SingleLiveEvent는 한번만 사용될 때 (화면전환, 이벤트 등..)
    private val _navigationEvent = SingleLiveEvent<SplashSideEffects>()
    val navigationEvent: LiveData<SplashSideEffects> get() = _navigationEvent

    /**
     * 앱의 상태를 체크 (토큰 유효성 검사)
     * 현재는 예시 코드임!!!!
     * */
    fun checkAppState() {
        baseViewModelScope.launch {
            // 성공과 실패 여부를 파악
            getJwtByKakaoAPI("TEST")
                .onSuccess {
                    // 데이터 통신 성공, 데이터바인딩을 하거나 이벤트(화면전환, 다이얼로그 표시 등)을 표시
                    _navigationEvent.postValue(SplashSideEffects.NavigateHomeFragment)
                }
                .onError { e ->
                    // 해당 오류가 어떤 오류인지 분류 -> 커스텀 예외에 걸린다면 해당 로직에 맞게 처리 가능
                    when(e){
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함",)
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
            Log.d(TAG, "checkAppState: delay...")
            delay(2000)
            _navigationEvent.postValue(SplashSideEffects.NavigateHomeFragment)
        }
    }
}