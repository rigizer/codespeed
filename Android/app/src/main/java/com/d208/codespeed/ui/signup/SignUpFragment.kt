package com.d208.codespeed.ui.signup

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.provider.MediaStore.Images
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentSignupBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.successOrNull
import com.d208.codespeed.util.gallery.FileSize
import com.d208.codespeed.util.gallery.OpenSettingPermission

private const val TAG = "코스_SignUpFragment"

class SignUpFragment: BaseFragment<FragmentSignupBinding, SignUpViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_signup

    override val viewModel: SignUpViewModel by viewModels()

    private lateinit var openSettingPermission: OpenSettingPermission
    private lateinit var reqPermission: ActivityResultLauncher<String>

    override fun initStartView() {
        openSettingPermission = OpenSettingPermission(
            this@SignUpFragment,
            resources.getString(
                R.string.title_chk_storage_permission
            )
        )
        reqPermission = requestPermission()

        with(binding){
            vm = viewModel
            onClickListener = viewModel
        }
    }

    override fun initDataBinding() {
        viewModel.signUpSideEffects.observe(viewLifecycleOwner){
            when(it){
                is SignUpSideEffects.ChangeProfileImg -> {
                    makeDialog()
                }
                is SignUpSideEffects.ChkNickname -> {
                    hideKeyboard()
                }
                is SignUpSideEffects.SignUp -> {
                    navigate(SignUpFragmentDirections.actionSignUpFragmentToHomeFragment())
                }
            }
        }
    }

    override fun initAfterBinding() {
        changeSignupBtnState()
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

    // editText의 값이 비어있지 않으면 버튼 활성화
    private fun changeSignupBtnState(){
        with(binding){
            teFragmentSignupNickname.addTextChangedListener {
                val possible = viewModel.nicknameState.value?.successOrNull()
                if (possible == 2){ // 유효성 검사 완료 상태라면
                    btnFragmentSignupComplete.apply {
                        isClickable = true
                        backgroundTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.emerald_400
                            )
                        )
                    }
                } else{
                    btnFragmentSignupComplete.apply {
                        isClickable = false
                        backgroundTintList = ColorStateList.valueOf(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.grey_300
                            )
                        )
                    }
                }
            }
        }
    }
}