package com.d208.codespeed.util.gallery

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.d208.codespeed.R

class OpenSettingPermission(
    val fragment: Fragment,
    private val message: String
) {
    // 접근권한 허용안함 상태일 경우
    fun disagreePermission(){
        fragment.apply {
            Toast.makeText(
                requireActivity(),
                message,
                Toast.LENGTH_SHORT
            ).show()

            val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + requireContext().packageName))
            requireContext().startActivity(settingsIntent)
        }
    }
}