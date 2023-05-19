package com.d208.codespeed.binding_adapters

import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Spinner
import androidx.databinding.BindingAdapter
import androidx.lifecycle.MutableLiveData
import com.d208.codespeed.R
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.base.successOrNull

object SpinnerBindingAdapters {
    @JvmStatic
    @BindingAdapter("spinnerList")
    fun Spinner.bindSpinnerList(list: UiState<List<String>>){
        if (list.successOrNull() != null){
            val arrayAdapter = ArrayAdapter(
                context,
                R.layout.item_spinner_add_question,
                R.id.tv_item_spinner_add_question,
                list.successOrNull()!!
            )
            arrayAdapter.setDropDownViewResource(
                R.layout.item_spinner_add_question
            )
            adapter = arrayAdapter
        }
    }
}