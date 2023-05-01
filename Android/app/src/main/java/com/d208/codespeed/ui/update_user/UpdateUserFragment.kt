package com.d208.codespeed.ui.update_user

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.net.Uri
import android.provider.MediaStore.Images
import android.util.Log
import android.view.View
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.fragment.app.viewModels
import androidx.loader.content.CursorLoader
import androidx.navigation.fragment.navArgs
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentUpdateUserBinding
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.util.gallery.FileSize
import com.d208.codespeed.util.gallery.OpenSettingPermission
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.io.File

private const val TAG = "코스_UpdateUserFragment"

@AndroidEntryPoint
class UpdateUserFragment: BaseFragment<FragmentUpdateUserBinding, UpdateUserViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_update_user

    override val viewModel: UpdateUserViewModel by viewModels()

    private val args: UpdateUserFragmentArgs by navArgs()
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
            onClickListener = viewModel
        }
        viewModel.apply {
            setNickname(args.userNickname)
            setOriginalProfileImg(args.userProfileImg)
            setProfileImg(File(""))
            setNicknameState(false)
            setBasicProfileState(false)
        }
    }

    override fun initDataBinding() {
        viewModel.updateUserSideEffect.observe(viewLifecycleOwner){
            when(it){
                is UpdateUserSideEffects.ChangeProfileImg -> {
                    makeDialog()
                }
                is UpdateUserSideEffects.ChkNickname -> {
                    clickChkNickname(it.nickname)
                    hideKeyboard()
                }
                is UpdateUserSideEffects.UpdateAccount -> {
                    clickUpdateAccount()
                }
                is UpdateUserSideEffects.NavigateMypageFragment -> {
                    if (!it.result){
                        toastMessage(resources.getString(R.string.title_again))
                    } else{
                        navigate(
                            UpdateUserFragmentDirections.actionUpdateUserFragmentToMyPageFragment()
                        )
                    }
                }
            }
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        editTextWatcher()
        completeBtnInactivation()
    }

    // 닉네임 중복체크 버튼 클릭 시
    private fun clickChkNickname(nickname: String){
        viewModel.setNickname(nickname)
        CoroutineScope(Dispatchers.Main).launch {
            withContext(Dispatchers.IO) {
                viewModel.chkExistNickname(nickname)
            }
            delay(150)
            binding.tvFragmentUpdateUserNicknameChk.visibility = View.VISIBLE
        }
    }

    // 완료 버튼 클릭 시
    private fun clickUpdateAccount(){
        viewModel.apply {
            var profile = profileImg.value
            if (profile == File("")){
                profile = null
            }
            changeUserInfo(
                nickname.value,
                profile,
                basicProfileState.value!!
            )
        }
    }

    // 닉네임 edittext변경 시 state변경 -> 버튼 비활성화
    private fun editTextWatcher(){
        binding.apply {
            teFragmentUpdateUserNickname.addTextChangedListener {
                viewModel.setNicknameState(true)
                changeBtnState()

                tvFragmentUpdateUserNicknameChk.visibility = View.INVISIBLE
            }
        }
    }

    // 이미지 절대경로 가져오기
    private fun getPath(uri: Uri): String{
        val data = arrayOf(Images.Media.DATA)
        val cursorLoader = CursorLoader(requireContext(), uri, data, null, null, null)
        val cursor = cursorLoader.loadInBackground()!!
        val idx = cursor.getColumnIndexOrThrow(Images.Media.DATA)
        cursor.moveToFirst()

        return cursor.getString(idx)
    }

    // 닉네임 중복체크 완료한 상태라면 버튼 활성화
    private fun changeBtnState(){
        viewModel.nicknameState.observe(viewLifecycleOwner){
            if (it != null){
                if(!it){
                    completeBtnActive()
                } else{
                    completeBtnInactivation()
                }
            } else{
                completeBtnInactivation()
            }
        }
    }

    // 닉네임 상태 체크 후 버튼 활성화
    private fun chkNicknameStateAndChangeBtn(){
        viewModel.apply {
            if (!nicknameState.value!!){
                completeBtnActive()
            } else{
                if (  // 기존 닉네임과 동일하지만 프로필 이미지만 변경되었을 경우
                    binding.teFragmentUpdateUserNickname.text.toString() == nickname.value
                ){
                    binding.tvFragmentUpdateUserNicknameChk.visibility = View.VISIBLE
                    setNicknameState(false)
                    completeBtnActive()
                }
            }
        }
    }

    // 완료 버튼 활성화
    private fun completeBtnActive(){
        binding.apply{
            btnFragmentUpdateUserComplete.apply {
                isEnabled = true
                backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.emerald_400
                    )
                )
            }
        }
    }

    // 완료 버튼 비활성화
    private fun completeBtnInactivation(){
        binding.apply{
            btnFragmentUpdateUserComplete.apply {
                isEnabled = false
                backgroundTintList = ColorStateList.valueOf(
                    ContextCompat.getColor(
                        requireContext(),
                        R.color.grey_300
                    )
                )
            }
        }
    }

    // 프로필 다이얼로그 만들기
    private fun makeDialog(){
        val menuItems: Array<String> = arrayOf(
            resources.getString(
                R.string.category_profile_init
            ),
            resources.getString(
                R.string.category_profile_change
            )
        )

        val dialog = AlertDialog.Builder(
            binding.root.context,
            R.style.ListDialog
        )
        dialog.apply {
            setItems(menuItems) { dialogInterface, dialogPos ->
                if (dialogPos != 0) {  // 프로필 수정
                    reqPermission.launch(
                        Manifest.permission.READ_EXTERNAL_STORAGE
                    )

                } else {  // 기본으로 변경
                    viewModel.apply {
                        Log.d(TAG, "makeDialog: ${profileImg.value}")
                        if(
                            profileImg.value != null ||
                            profileImg.value != File("")
                        ){
                            setBasicProfileState(true)
                            setProfileImg(null)
                            setOriginalProfileImg(null)
                            chkNicknameStateAndChangeBtn()
                        }
                    }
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
                viewModel.setBasicProfileState(false)
                setImg(uri)
                chkNicknameStateAndChangeBtn()
            }
        }
    }

    // 이미지뷰에 이미지 띄우기
    private fun setImg(uri: Uri){
        val fileSize = FileSize(this)
        if (!fileSize.getFileSize(uri)){
            viewModel.setProfileImg(null)
            toastMessage(
                resources.getString(
                    R.string.title_big_img_size
                )
            )
        } else{
            viewModel.apply {
                setProfileImg(
                    File(getPath(uri))
                )
                setOriginalProfileImg(null)
            }
        }
    }

    // 미디어 접근권한
    private fun requestPermission(): ActivityResultLauncher<String> {
        return registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ){
            if (it){
                openGallery()
            } else{
                openSettingPermission.disagreePermission()
            }
        }
    }

    // toolBar 설정
    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.black))
        toolbar.initToolbar(
            resources.getString(R.string.title_update_user),
            isBlack = true,
            isBackAvailable = true
        ){
            popBackStack()
        }
    }
}