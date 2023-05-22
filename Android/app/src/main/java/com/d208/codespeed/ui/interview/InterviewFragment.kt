package com.d208.codespeed.ui.interview

import android.content.Context
import android.content.Context.AUDIO_SERVICE
import android.content.Intent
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
import androidx.annotation.RequiresApi
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.navigation.navGraphViewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.base.ErrorDialog
import com.d208.codespeed.ui.base.UiState
import com.d208.codespeed.ui.interview.facedetect.CameraManager
import com.naver.speech.clientapi.SpeechRecognitionResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.*
import java.lang.ref.WeakReference
import kotlin.math.roundToInt


private const val TAG = "InterviewFragment_코드스피드"

@RequiresApi(Build.VERSION_CODES.O)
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

    private var recognitionHandler: RecognitionHandler? = null
    private var naverRecognizer: NaverRecognizer? = null

    private var mResult: String? = null
    private var writer: AudioWriterPCM? = null

    private lateinit var mainActivity: MainActivity

    private var mediaPlayer: MediaPlayer? = null
    private lateinit var audioManager: AudioManager
    private lateinit var audioFocusRequest: AudioFocusRequest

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
        // NOTE : initialize() must be called on start time.
//        naverRecognizer!!.getSpeechRecognizer()!!.initialize()
        if(isAnswerMode) initSpeech()
    }

    override fun onStop() {
        super.onStop()
        // NOTE : release() must be called on stop time.
//        CoroutineScope(Dispatchers.Main).launch {
//            if (naverRecognizer?.getSpeechRecognizer()?.isRunning!!) {
//                withContext(Dispatchers.Main) {
//                    speechStop()
//                    delay(500)
//                }
//
//                withContext(Dispatchers.Main) {
//                    naverRecognizer?.getSpeechRecognizer()?.release()
//                }
//
//            } else {
//                naverRecognizer?.getSpeechRecognizer()?.release()
//            }
//        }
        speechRecognizer?.destroy()
        releaseVoice()
    }

    override fun onDestroyView() {
        super.onDestroyView()

        if (timer != null) {
            timer!!.cancel()
        }


        if (cameraManager != null) {
            cameraManager!!.stopCamera()
        }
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

    override fun onDetach() {
        super.onDetach()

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

//        recognitionHandler = RecognitionHandler(this)
//
//        naverRecognizer = NaverRecognizer(
//            requireContext(), recognitionHandler, resources.getString(R.string.NAVER_CLIENT_ID)
//        )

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
                CoroutineScope(Dispatchers.Main).launch {
                    delay(300)
                    startVoice(it.data.voiceUrl)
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
//        speechStart()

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
                speechRecognizer?.destroy()
//                speechStop()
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
                    speechRecognizer?.destroy()
//                    speechStop()
                    toastMessage("답변 시간이 종료되었습니다.\n계속해서 다음 문제를 진행해주세요.")
                }
            }.start()
        }
    }

    fun onImageAnalyzed(smileProb: Float) {
        smileProbResult.add(smileProb)
    }

    private fun speechStart() {
        if (!naverRecognizer?.getSpeechRecognizer()?.isRunning!!) {
            // Start button is pushed when SpeechRecognizer's state is inactive.
            // Run SpeechRecongizer by calling recognize().
            mResult = ""
            naverRecognizer?.recognize()
        }
    }

    private fun speechStop() {
        CoroutineScope(Dispatchers.Main).launch {
            if (naverRecognizer?.getSpeechRecognizer()?.isRunning!!) {
                naverRecognizer?.getSpeechRecognizer()?.stop()
            }
        }
    }

    private fun handleMessage(msg: Message) {
        when (msg.what) {
            R.id.clientReady -> { // 스피치 시작 세팅
                writer = AudioWriterPCM(
                    Environment.getExternalStorageDirectory().absolutePath + "/NaverSpeechTest"
                )
                writer!!.open("Test")
            }
            R.id.audioRecording -> writer!!.write((msg.obj as ShortArray))
            R.id.partialResult -> {
                mResult = msg.obj.toString()
            }
            R.id.finalResult -> {
                val speechRecognitionResult = msg.obj as SpeechRecognitionResult
                val results = speechRecognitionResult.results
                val strBuf = StringBuilder()
                for (result in results) {
                    strBuf.append(result)
                    strBuf.append("\n")
                }
                mResult = strBuf.toString()
            }
            R.id.recognitionError -> {
                if (writer != null) {
                    writer!!.close()
                }
                mResult = "Error code : " + msg.obj.toString()
            }
            R.id.clientInactive -> {
                if (writer != null) {
                    writer!!.close()
                } else {
                    Log.d(TAG, "speechRecognizer: 음성인식이 비활성화 되었습니다.")
                }
            }
            else -> {}
        }
    }

    internal class RecognitionHandler(fragment: InterviewFragment) :
        Handler(Looper.getMainLooper()) {
        private val mFragment: WeakReference<InterviewFragment> = WeakReference(fragment)

        override fun handleMessage(msg: Message) {
            val fragment = mFragment.get()
            fragment?.handleMessage(msg)
        }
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
            }
        } catch (e: Exception) {
            Log.d(TAG, "재생 오류 발생: ${e.message}")
        }

        audioManager = requireContext().getSystemService(AUDIO_SERVICE) as AudioManager

        // 오디오 포커스 요청
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_MEDIA)
            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
            .build()

        audioFocusRequest = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN)
            .setAudioAttributes(audioAttributes)
            .setAcceptsDelayedFocusGain(true)
            .setOnAudioFocusChangeListener(this)
            .build()

        audioManager.requestAudioFocus(audioFocusRequest)
    }

    // MediaPlayer 해지
    private fun releaseVoice() {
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
                Log.d(TAG, "onResults: $speechSb")
            }

            override fun onPartialResults(partialResults: Bundle?) {

            }

            override fun onEvent(eventType: Int, params: Bundle?) {

            }

        }
    }
}

