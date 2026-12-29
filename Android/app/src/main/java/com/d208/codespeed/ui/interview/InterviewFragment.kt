package com.d208.codespeed.ui.interview

import android.content.Context
import android.content.Intent
import android.content.res.Configuration
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.*
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.util.Log
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.interview.facedetect.CameraManager
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import kotlin.math.roundToInt


private const val TAG = "InterviewFragment_코드스피드"

@AndroidEntryPoint
class InterviewFragment : BaseFragment<FragmentInterviewBinding, InterviewViewModel>(),
    AudioManager.OnAudioFocusChangeListener {
    override val layoutResourceId: Int
        get() = R.layout.fragment_interview

    override val viewModel by navGraphViewModels<InterviewViewModel>(R.id.interviewGraph) {
        defaultViewModelProviderFactory
    }

    private var cameraManager: CameraManager? = null
    private var timer: CountDownTimer? = null
    private val smileProbResult = arrayListOf<Float>()
    private val attitudeResult = arrayListOf<Int>()

    private lateinit var mainActivity: MainActivity

    private var mediaPlayer: MediaPlayer? = null
    private var audioFocusRequest: AudioFocusRequest? = null

    // 구글 STT SpeechRecognizer
    private var speechRecognizer: SpeechRecognizer? = null
    private lateinit var recognitionListener: RecognitionListener
    private lateinit var speechIntent: Intent
    private var speechSb = StringBuilder()
    private var isAnswerMode = false

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onStart() {
        super.onStart()
        if(isAnswerMode) initSpeech()
    }

    override fun onStop() {
        super.onStop()
        releaseSpeech()
        releaseVoice()
    }

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        cameraManager?.updateRotation()
    }

    override fun onDestroy() {
        super.onDestroy()

        if (timer != null) {
            timer!!.cancel()
        }


        if (cameraManager != null) {
            cameraManager!!.stopCamera()
        }
    }

    override fun initStartView() {
        with(binding) {
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        setObserver()
        setListener()
    }

    override fun initAfterBinding() {
        initToolbar()

        binding.btnInterview.setOnClickListener {

            if (viewModel.isAnswerMode.value == true) {
                val questionRes = if (smileProbResult.isNotEmpty()) {
                    (smileProbResult.average() * 100).roundToInt()
                } else {
                    0
                }
                attitudeResult.add(questionRes)
                smileProbResult.clear()

                if (timer != null) {
                    timer!!.cancel()
                }
                if (cameraManager != null) {
                    cameraManager!!.stopCamera()
                }

                viewModel.addAnswerData(InterviewAnswerUiModel(viewModel.questionsId[viewModel.questionNum],speechSb.toString(),questionRes))

                CoroutineScope(Dispatchers.Main).launch {
                    delay(1000)
                    viewModel.setInterviewMode(false)
                }


                if (viewModel.questionNum == 2) {
                    val res = attitudeResult.toIntArray()
                    navigate(
                        InterviewFragmentDirections.actionInterviewFragmentToInterviewFinishFragment(
                            res
                        )
                    )
                } else {
                    viewModel.setQuestionNum()
                }
            } else {
                viewModel.setInterviewMode(true)
            }
        }
    }

    private fun setObserver() {
        viewModel.isAnswerMode.observe(viewLifecycleOwner) {
            if (it) {
                setAnswerMode()
                isAnswerMode = true
            } else {
                setQuestionMode()
                isAnswerMode = false
            }
        }

        viewModel.voice.observe(viewLifecycleOwner) {
            if (it is UiState.Success) {
                viewLifecycleOwner.lifecycleScope.launch {
                    delay(300)
                    // 백그라운드에서는 재생과 오디오 포커스 요청이 제한됨
                    if (lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) {
                        startVoice(it.data.voiceUrl)
                    }
                }
            }
        }

        viewModel.errorFunction.observe(viewLifecycleOwner) {
            when (it) {
                // tts 음성 파일 재요청
                1 -> showErrorDialog(
                    dialog = ErrorDialog(mainActivity) { viewModel.getVoice() },
                    viewLifecycleOwner
                )
            }
        }
    }

    private fun setAnswerMode() {
        releaseVoice()
        initSpeech()
        speechSb.setLength(0)

        binding.apply {
            val questionNum = viewModel.questionNum.plus(1)
            tvInterviewProgressCur.text = questionNum.toString()
            tvInterviewQuestion.text = viewModel.questions[viewModel.questionNum]
            viewInterviewBlack.visibility = View.GONE
            flInterviewProgressAnswer.visibility = View.VISIBLE
            llInterviewCameraAnswer.visibility = View.VISIBLE
            btnInterview.text = getString(R.string.content_interview_answer_finish)

            llInterviewProgressQuestion.visibility = View.GONE
            clInterviewCameraQuestion.visibility = View.GONE
        }

        initCamera()
        startTimer()
    }

    private fun setQuestionMode() {
        CoroutineScope(Dispatchers.Main).launch {
            withContext(Dispatchers.Main) {
                Log.d(TAG, "setQuestionMode: $speechRecognizer")
                releaseSpeech()
                speechSb.setLength(0) // STT 문자열 초기화
                binding.apply {
                    val questionNum = viewModel.questionNum.plus(1)
                    lpiInterview.progress = questionNum
                    tvInterviewProgressCur.text = questionNum.toString()
                    tvInterviewQuestion.text = viewModel.questions[viewModel.questionNum]
                    llInterviewProgressQuestion.visibility = View.VISIBLE
                    clInterviewCameraQuestion.visibility = View.VISIBLE
                    btnInterview.text = getString(R.string.content_interview_answer_start)

                    flInterviewProgressAnswer.visibility = View.GONE
                    llInterviewCameraAnswer.visibility = View.GONE
                }
            }

            withContext(Dispatchers.Main) {
                viewModel.getVoice()
            }
        }
    }


    private fun initToolbar() {
        val toolbar: Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접", isBlack = false, isBackAvailable = true) {
            popBackStack()
        }
    }

    private fun initCamera() {
        cameraManager = CameraManager(
            requireContext(),
            this,
            binding.previewInterview,
            this
        ).also {
            it.startCamera()
        }
    }

    private fun startTimer() {
        binding.apply {
            cpiInterviewCounter.setIndicatorColor(
                ContextCompat.getColor(
                    requireContext(),
                    R.color.emerald_400
                )
            )

            timer = object : CountDownTimer(60000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / 1000
                    cpiInterviewCounter.progress = secondsUntilFinished.toInt()
                    btnInterviewCounter.text = secondsUntilFinished.toString()

                    if (secondsUntilFinished <= 10) {
                        cpiInterviewCounter.setIndicatorColor(
                            ContextCompat.getColor(
                                requireContext(),
                                R.color.sunset
                            )
                        )
                    }
                }

                override fun onFinish() {
                    if (cameraManager != null) {
                        cameraManager!!.stopCamera()
                    }
                    viewInterviewBlack.visibility = View.VISIBLE
                    releaseSpeech()
                    toastMessage("답변 시간이 종료되었습니다.\n계속해서 다음 문제를 진행해주세요.")
                }
            }.start()
        }
    }

    fun onImageAnalyzed(smileProb: Float) {
        smileProbResult.add(smileProb)
    }

    // 서버에서 받은 Clova Voice 재생
    private fun startVoice(voiceUrl: String) {
        try {
            mediaPlayer = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                reset()
                setDataSource(voiceUrl)
                prepareAsync()
                setOnPreparedListener {
                    it.start()
                }
                setOnCompletionListener {
                    releaseVoice()
                }
            }
        } catch (e: Exception) {
            Log.d(TAG, "재생 오류 발생: ${e.message}")
        }

        // 오디오 포커스 요청
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        val focusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setAcceptsDelayedFocusGain(true)
            .setOnAudioFocusChangeListener(this)
            .build()

        audioFocusRequest = focusRequest
        getAudioManager().requestAudioFocus(focusRequest)
    }

    private fun getAudioManager() = requireContext().getSystemService(AudioManager::class.java)

    // MediaPlayer와 오디오 포커스 해지
    private fun releaseVoice() {
        audioFocusRequest?.let { getAudioManager().abandonAudioFocusRequest(it) }
        audioFocusRequest = null
        if (mediaPlayer != null) {
            mediaPlayer!!.release()
            mediaPlayer = null
        }
    }

    // AudioFocus 따른 Listener
    override fun onAudioFocusChange(focusChange: Int) {
        when (focusChange) {
            AudioManager.AUDIOFOCUS_GAIN -> {
                // 오디오 포커스 재획득 시
                mediaPlayer?.start()
            }
            AudioManager.AUDIOFOCUS_LOSS -> {
                // 오디오 포커스 상실 시
                mediaPlayer?.stop()
                releaseVoice()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT -> {
                // 오디오 포커스 일시적 상실 시
                mediaPlayer?.pause()
            }
            AudioManager.AUDIOFOCUS_LOSS_TRANSIENT_CAN_DUCK -> {
                // 오디오 포커스 일시적 상실 (볼륨 낮춤) 시
                mediaPlayer?.setVolume(0.2f, 0.2f)
            }
        }
    }

    // 음성인식 초기화 (SpeechRecognizer)
    private fun initSpeech() {
        releaseSpeech()
        // 음성 인식 서비스가 없는 기기에서는 연결과 해제 모두 실패하므로 만들지 않음
        if (!SpeechRecognizer.isRecognitionAvailable(requireContext())) {
            toastMessage(getString(R.string.content_error_recognition_unavailable))
            return
        }

        speechIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        speechIntent.putExtra(
            RecognizerIntent.EXTRA_CALLING_PACKAGE, requireContext().packageName
        )
        speechIntent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ko-KR")

        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(requireContext())
        speechRecognizer?.setRecognitionListener(recognitionListener)
        speechRecognizer?.startListening(speechIntent)
    }

    private fun releaseSpeech() {
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    // 음성 인식 리스너 등록
    private fun setListener() {
        recognitionListener = object : RecognitionListener {

            override fun onReadyForSpeech(params: Bundle?) {
//                Log.d(TAG, "음성 인식을 시작합니다.")
            }

            override fun onBeginningOfSpeech() {

            }

            override fun onRmsChanged(rmsdB: Float) {

            }

            override fun onBufferReceived(buffer: ByteArray?) {

            }

            override fun onEndOfSpeech() {

            }

            override fun onError(error: Int) {
                var message = ""
                when (error) {
                    SpeechRecognizer.ERROR_AUDIO -> message =
                        resources.getString(R.string.content_error_audio)
                    SpeechRecognizer.ERROR_CLIENT -> Log.d(
                        TAG, "ERROR_CLIENT: ${resources.getString(R.string.content_error_client)}"
                    )
                    SpeechRecognizer.ERROR_INSUFFICIENT_PERMISSIONS -> message =
                        resources.getString(R.string.content_error_insufficient_permissions)
                    SpeechRecognizer.ERROR_NETWORK -> message =
                        resources.getString(R.string.content_error_network)
                    SpeechRecognizer.ERROR_NETWORK_TIMEOUT -> message =
                        resources.getString(R.string.content_error_network_time_out)
                    SpeechRecognizer.ERROR_NO_MATCH -> Log.d(
                        TAG,
                        "ERROR_NO_MATCH: ${resources.getString(R.string.content_error_no_match)}"
                    )
                    SpeechRecognizer.ERROR_SERVER -> Log.d(
                        TAG, "ERROR_SERVER: ${resources.getString(R.string.content_error_server)}"
                    )
                    SpeechRecognizer.ERROR_SPEECH_TIMEOUT -> message =
                        resources.getString(R.string.content_error_speech_time_out)
                    else -> message = resources.getString(R.string.content_error_other)
                }
                if (message.isNotEmpty()) toastMessage(message)
                speechRecognizer?.startListening(speechIntent)
            }

            override fun onResults(results: Bundle?) {
                var matches: ArrayList<String> =
                    results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) as ArrayList<String>

                speechSb.append("${matches[0]} ")
                speechRecognizer?.startListening(speechIntent)
            }

            override fun onPartialResults(partialResults: Bundle?) {

            }

            override fun onEvent(eventType: Int, params: Bundle?) {

            }

        }
    }
}

