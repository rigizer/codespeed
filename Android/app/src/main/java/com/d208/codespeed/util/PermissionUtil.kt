package com.d208.codespeed.util

import android.Manifest
import android.os.Build.VERSION
import android.os.Build.VERSION_CODES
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

    fun getNotificationPermission(listener: PermissionListener){
        if (VERSION.SDK_INT >= VERSION_CODES.TIRAMISU) {
            TedPermission.create()
                .setPermissionListener(listener)
                .setPermissions(Manifest.permission.POST_NOTIFICATIONS)
                .check()
        }
    }
}