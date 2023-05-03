package com.d208.codespeed.ui.base

import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.view.*
import androidx.fragment.app.DialogFragment
import androidx.fragment.app.FragmentManager
import com.d208.codespeed.databinding.FragmentLoadingBinding
import com.d208.codespeed.databinding.FragmentSwipeBinding

class SwipeDialogFragment : DialogFragment() {

    companion object {
        const val TAG = "SwipeDialogFragment"
    }

    private lateinit var binding: FragmentSwipeBinding

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?,
    ): View {
        binding = FragmentSwipeBinding.inflate(layoutInflater)

        dialog?.requestWindowFeature(Window.FEATURE_NO_TITLE)
        dialog?.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog?.window?.setDimAmount(0.7f)

        isCancelable = false

        return binding.root
    }

    override fun show(manager: FragmentManager, tag: String?) {
        try {
            val fragmentTransaction = manager.beginTransaction()
            fragmentTransaction.add(this, tag)
            fragmentTransaction.commitAllowingStateLoss()
        } catch (ignored: IllegalStateException) {
        }
    }
}
