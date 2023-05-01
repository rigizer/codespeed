package com.d208.codespeed.ui.base

import android.app.Activity
import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.os.Bundle
import android.util.Log
import android.view.ViewGroup
import android.view.Window
import com.d208.codespeed.databinding.ErrorDialogBinding
import com.d208.codespeed.ui.activities.MainActivity
import kotlin.system.exitProcess

class ErrorDialog(
    context: Context,
    private var onCustomListener: (() -> Unit)? = null,
) : Dialog(context) {

    private val binding: ErrorDialogBinding = ErrorDialogBinding.inflate(layoutInflater)
    private val mainActivity: MainActivity

    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(binding.root)
        window?.run {
            setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), 50))
            attributes.width = ViewGroup.LayoutParams.MATCH_PARENT
            attributes.height = ViewGroup.LayoutParams.WRAP_CONTENT
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        } ?: exitProcess(0)
        mainActivity = context as MainActivity
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.run {
            btnDialogCustom.setOnClickListener {
                onCustomListener?.invoke()
                dismiss()
            }
            btnDialogCancel.setOnClickListener {
                dismiss()
                mainActivity.finish()
            }
        }
    }

    override fun show() {
        if (!this.isShowing) super.show()
    }
}
