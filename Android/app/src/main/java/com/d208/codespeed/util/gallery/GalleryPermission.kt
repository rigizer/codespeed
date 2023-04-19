package com.d208.codespeed.util.gallery

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.d208.codespeed.R
import com.d208.codespeed.ui.signup.SignUpFragment.Companion.agreePermission

class GalleryPermission(
    val fragment: Fragment
) {
    // 미디어 접근권한
    fun requestPermission(): ActivityResultLauncher<String> {
        return fragment.registerForActivityResult(ActivityResultContracts.RequestPermission()){
            if (it){
                agreePermission = true
            } else{
                disagreePermission()
            }
        }
    }

    // 접근권한 허용안함 상태일 경우
    fun disagreePermission(){
        fragment.apply {
            Toast.makeText(
                requireActivity(),
                resources.getString(
                    R.string.title_chk_storage_permission
                ),
                Toast.LENGTH_SHORT
            ).show()

            val settingsIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                .setData(Uri.parse("package:" + requireContext().packageName))
            requireContext().startActivity(settingsIntent)
        }
    }
}