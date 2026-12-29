package com.d208.codespeed.ui.home

import android.app.Dialog
import android.content.Context
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.InsetDrawable
import android.os.Bundle
import android.view.ViewGroup
import android.view.Window
import com.d208.codespeed.R
import com.d208.codespeed.databinding.PermissionDialogBinding
import kotlin.system.exitProcess

private const val INSET = 40

class PermissionDialog(
    context: Context
) : Dialog(context) {

    private val binding: PermissionDialogBinding = PermissionDialogBinding.inflate(layoutInflater)

    init {
        requestWindowFeature(Window.FEATURE_NO_TITLE)
        setContentView(binding.root)
        window?.run {
            setBackgroundDrawable(InsetDrawable(ColorDrawable(Color.TRANSPARENT), INSET))
            // 큰 화면에서는 다이얼로그가 지나치게 넓어지지 않도록 제한
            val maxWidth = context.resources.getDimensionPixelSize(R.dimen.max_dialog_width) + INSET * 2
            attributes.width = context.resources.displayMetrics.widthPixels.coerceAtMost(maxWidth)
            attributes.height = ViewGroup.LayoutParams.WRAP_CONTENT
            setCanceledOnTouchOutside(false)
            setCancelable(false)
        } ?: exitProcess(0)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding.run {
            btnPermissionDialogCustom.setOnClickListener {
                dismiss()
            }
        }
    }

    override fun show() {
        if (!this.isShowing) super.show()
    }
}