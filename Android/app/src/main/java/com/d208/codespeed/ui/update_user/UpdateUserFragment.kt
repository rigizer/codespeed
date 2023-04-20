package com.d208.codespeed.ui.update_user

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore.Images
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentUpdateUserBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.util.gallery.FileSize
import com.d208.codespeed.util.gallery.OpenSettingPermission

private const val TAG = "코스_UpdateUserFragment"

class UpdateUserFragment: BaseFragment<FragmentUpdateUserBinding, UpdateUserViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_update_user

    override val viewModel: UpdateUserViewModel by viewModels()

    private lateinit var openSettingPermission: OpenSettingPermission
    private lateinit var reqPermission: ActivityResultLauncher<String>

    override fun initStartView() {
        openSettingPermission = OpenSettingPermission(
            this@UpdateUserFragment,
            resources.getString(
                R.string.title_chk_storage_permission
            )
        )
        reqPermission = requestPermission()

        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.updateUserSideEffect.observe(viewLifecycleOwner){
            when(it){
                is UpdateUserSideEffects.ChangeProfileImg -> {
                    makeDialog()
                }
                is UpdateUserSideEffects.ChkNickname -> {
                    hideKeyboard()
                }
                is UpdateUserSideEffects.UpdateAccount -> {
                }
                is UpdateUserSideEffects.NavigateMypageFragment -> {
                }
            }
        }
    }

    override fun initAfterBinding() {
    }

    // 프로필 다이얼로그 만들기
    private fun makeDialog(){
        val menuItems: Array<String> = arrayOf(
            resources.getString(
                R.string.category_profile_change
            ),
            resources.getString(
                R.string.category_profile_init
            )
        )

        val dialog = AlertDialog.Builder(
            binding.root.context,
            R.style.ListDialog
        )
        dialog.apply {
            setItems(
                menuItems
            ) { dialogInterface, dialogPos ->
                if (dialogPos == 0) {  // 프로필 수정
                    reqPermission.launch(
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )
                } else {  // 기본으로 변경
                    viewModel.setProfileImg(null)
                }
            }
            show()
        }
    }

    // 갤러리 불러오기
    private fun openGallery(){
        val intent = Intent(Intent.ACTION_PICK)
        intent.setDataAndType(Images.Media.EXTERNAL_CONTENT_URI, "image/*")
        result.launch(intent)
    }

    // 이미지 uri 받아오기
    private val result = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ){
        if (it.resultCode == Activity.RESULT_OK){
            val uri = it.data!!.data
            if (uri != null){
                setImg(uri)
            }
        }
    }

    // 이미지뷰에 이미지 띄우기
    private fun setImg(uri: Uri){
        val fileSize = FileSize(this)
        if (!fileSize.getFileSize(uri)){
            toastMessage(
                resources.getString(
                    R.string.title_fail_upload_img
                )
            )
        } else{
            viewModel.setProfileImg(uri)
        }
    }

    // 미디어 접근권한
    private fun requestPermission(): ActivityResultLauncher<String> {
        return registerForActivityResult(ActivityResultContracts.RequestPermission()){
            if (it){
                openGallery()
            } else{
                openSettingPermission.disagreePermission()
            }
        }
    }
}