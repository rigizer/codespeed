package com.d208.codespeed.util

import android.Manifest
import android.os.Build
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
import com.d208.codespeed.R
import com.gun0912.tedpermission.PermissionListener
import com.gun0912.tedpermission.normal.TedPermission

object PermissionUtil {
    fun getCameraAndMicPermission(listener: PermissionListener) {
        TedPermission.create()
            .setPermissionListener(listener)
            .setDeniedMessage("카메라, 마이크 권한을 허용해주세요")
            .setPermissions(
                Manifest.permission.CAMERA,
                Manifest.permission.RECORD_AUDIO
            )
            .check()
    }

    fun getGalleryPermission(listener: PermissionListener){
        var permission = Manifest.permission.READ_EXTERNAL_STORAGE
        if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU){
            permission = Manifest.permission.READ_MEDIA_IMAGES
        }

        TedPermission.create()
            .setPermissionListener(listener)
            .setDeniedMessage(R.string.title_chk_storage_permission)
            .setPermissions(permission)
            .check()
    }

    fun getNotificationPermission(listener: PermissionListener){
        if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) {
            TedPermission.create()
                .setPermissionListener(listener)
                .setPermissions(Manifest.permission.POST_NOTIFICATIONS)
                .check()
        }
    }
}