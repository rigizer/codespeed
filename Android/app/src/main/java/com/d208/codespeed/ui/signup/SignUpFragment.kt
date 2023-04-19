package com.d208.codespeed.ui.signup

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.net.Uri
import android.provider.MediaStore.Images
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentSignupUpdateBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.util.gallery.FileSize
import com.d208.codespeed.util.gallery.GalleryPermission

private const val TAG = "코스_SignUpFragment"

class SignUpFragment: BaseFragment<FragmentSignupUpdateBinding, SignUpViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_signup_update

    override val viewModel: SignUpViewModel by viewModels()

    private lateinit var galleryPermission: GalleryPermission

    companion object{
        var agreePermission = false
    }

    override fun initStartView() {
        galleryPermission = GalleryPermission(this@SignUpFragment)

        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        galleryPermission.requestPermission().launch(
            Manifest.permission.READ_EXTERNAL_STORAGE
        )

        viewModel.signUpSideEffects.observe(viewLifecycleOwner){
            when(it){
                is SignUpSideEffects.ChangeProfileImg -> {
                    makeDialog()
                }
                is SignUpSideEffects.ChkNickname -> {
                    hideKeyboard()
                    navigate(SignUpFragmentDirections.actionSignUpFragmentToHomeFragment())
                }
                is SignUpSideEffects.SignUp -> {
                }
                is SignUpSideEffects.NavigateHomeFragment -> {
                    navigate(SignUpFragmentDirections.actionSignUpFragmentToHomeFragment())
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
                    chkPermissionGallery()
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

    // 갤러리 권한확인
    private fun chkPermissionGallery(){
        if (!agreePermission){
            galleryPermission.disagreePermission()
        } else{
            openGallery()
        }
    }
}