package com.d208.codespeed.ui.archive

import android.util.Log
import androidx.cardview.widget.CardView
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.common.SingleLiveEvent
import com.d208.codespeed.data.remote.InternalServerErrorException
import com.d208.codespeed.data.remote.ServerNotFoundException
import com.d208.codespeed.domain.onError
import com.d208.codespeed.domain.onSuccess
import com.d208.codespeed.domain.usecase.archive.GetCsArchiveUseCase
import com.d208.codespeed.ui.archive.model.ArchiveModel
import com.d208.codespeed.ui.archive.model.toUIModel
import com.d208.codespeed.ui.base.BaseViewModel
import com.d208.codespeed.ui.base.UiState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val TAG = "CsArchiveVM_코스"
@HiltViewModel
class CsArchiveViewModel @Inject constructor(
    private val getArchiveUseCase: GetCsArchiveUseCase
): BaseViewModel(), CsArchiveStartEventHandler, CsArchiveEventHandler {

    private val _csArchive = MutableLiveData<UiState<ArchiveModel>>(UiState.Loading)
    val csArchive: LiveData<UiState<ArchiveModel>> get() = _csArchive

    fun getCsArchive(category: Int, page: Int, rowPerPage: Int) {
        baseViewModelScope.launch {
            _csArchive.postValue(UiState.Loading)
            showLoading()
            getArchiveUseCase(category, page, rowPerPage)
                .onSuccess {
                    _csArchive.postValue(UiState.Success(it.toUIModel()))
                    dismissLoading()
                }
                .onError { e ->
                    dismissLoading()
                    when (e) {
                        is ServerNotFoundException -> Log.e(TAG, "checkAppState: 서버 찾지 못함")
                        is InternalServerErrorException -> Log.e(TAG, "checkAppState: 서버 내부 오류")
                        else -> catchError(e)
                    }
                }
        }
    }

    private val _csArchiveStartSideEffects = SingleLiveEvent<CsArchiveStartSideEffects>()
    val csArchiveStartSideEffects: LiveData<CsArchiveStartSideEffects> get() = _csArchiveStartSideEffects

    override fun cardViewClickEvent(cardView: CardView, category: String) {
        _csArchiveStartSideEffects.postValue(CsArchiveStartSideEffects.CardViewClickEvent(cardView, category))
    }

    override fun navigateCsArchiveFragment(category: String) {
        _csArchiveStartSideEffects.postValue(CsArchiveStartSideEffects.NavigateCsArchiveFragment(category))
    }

    private val _csArchiveSideEffects = SingleLiveEvent<CsArchiveSideEffects>()
    val csArchiveSideEffects: LiveData<CsArchiveSideEffects> get() = _csArchiveSideEffects

    override fun navigateCsArchiveFinishFragment() {
        _csArchiveSideEffects.postValue(CsArchiveSideEffects.NavigateCsArchiveFinishFragment)
    }

    private var _selectedCardView = SingleLiveEvent<CardView>()
    val selectedCardView: LiveData<CardView> get() = _selectedCardView

    fun setSelectedCardView(cardView: CardView) {
        _selectedCardView.postValue(cardView)
    }

    private var _selectedCategory = SingleLiveEvent<String>()
    val selectedCategory: LiveData<String> get() = _selectedCategory

    fun setSelectedCategory(category: String) {
        _selectedCategory.postValue(category)
    }
}