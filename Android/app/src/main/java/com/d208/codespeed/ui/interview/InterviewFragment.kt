package com.d208.codespeed.ui.interview

import android.os.CountDownTimer
import android.view.View
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import android.content.Context
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.*
import android.util.Log
import androidx.fragment.app.viewModels
import com.d208.codespeed.R
import com.d208.codespeed.databinding.FragmentInterviewBinding
import com.d208.codespeed.ui.activities.MainActivity
import com.d208.codespeed.ui.base.BaseFragment
import com.d208.codespeed.ui.interview.facedetect.CameraManager
import kotlin.math.roundToInt
import com.naver.speech.clientapi.SpeechRecognitionResult
import dagger.hilt.android.AndroidEntryPoint
import java.io.*
import java.lang.ref.WeakReference


private const val TAG = "InterviewFragment_코드스피드"
@AndroidEntryPoint
class InterviewFragment : BaseFragment<FragmentInterviewBinding,InterviewViewModel>() {
    override val layoutResourceId: Int
        get() = R.layout.fragment_interview

    override val viewModel: InterviewViewModel by viewModels()

    private lateinit var cameraManager: CameraManager
    private lateinit var timer: CountDownTimer
    private val smileProbResult = arrayListOf<Float>()
    private val attitudeResult = arrayListOf<Int>()

    private var handler: RecognitionHandler? = null
    private var naverRecognizer: NaverRecognizer? = null

    private var mResult: String? = null
    private var writer: AudioWriterPCM? = null

    private lateinit var mainActivity: MainActivity

    private var mediaPlayer: MediaPlayer? = null

    override fun onAttach(context: Context) {
        super.onAttach(context)
        mainActivity = context as MainActivity
    }

    override fun onStart() {
        super.onStart()
        // NOTE : initialize() must be called on start time.
        naverRecognizer!!.getSpeechRecognizer()!!.initialize()
    }

    override fun onResume() {
        super.onResume()
        mResult = ""
        with(binding) {
            tvSttResult.text = ""
            btnStt.setText(R.string.title_start)
            btnStt.isEnabled = true
        }
    }

    override fun onStop() {
        super.onStop()
        // NOTE : release() must be called on stop time.
        naverRecognizer!!.getSpeechRecognizer()!!.release()
        timer.cancel()
    }

    override fun initStartView() {
        with(binding){
            vm = viewModel
        }
    }

    override fun initDataBinding() {
        binding.tvSttResult.text = resources.getString(R.string.KAKAO_NATIVE_KEY)
        binding.btnStt.setOnClickListener {
            speechStart()
        }
    }

    override fun initAfterBinding() {
        initToolbar()
        setObserver()
        handler = RecognitionHandler(this)
        naverRecognizer = NaverRecognizer(requireContext(), handler, resources.getString(R.string.NAVER_CLIENT_ID))

        binding.btnInterview.setOnClickListener {
            if (viewModel.isAnswerMode.value == true) {
                val questionRes = if (smileProbResult.isNotEmpty()) {
                    (smileProbResult.average() * 100).roundToInt()
                } else {
                    0
                }
                attitudeResult.add(questionRes)
                smileProbResult.clear()

                cameraManager.stopCamera()
                timer.cancel()
                viewModel.setInterviewMode(false)

                if (viewModel.questionNum == 2) {
                    val res = attitudeResult.toIntArray()
                    navigate(InterviewFragmentDirections.actionInterviewFragmentToInterviewFinishFragment(res))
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
            } else {
                setQuestionMode()
            }
        }
    }

    private fun setAnswerMode() {

        val url = "http://rigizer.iptime.org:40083/Files/USB-64GB/rec.m4a" // your URL here
        try {
            val mediaPlayer: MediaPlayer = MediaPlayer().apply {
//                setAudioStreamType(AudioManager.STREAM_MUSIC)
                reset()
                setDataSource(url)
                prepare() // might take long! (for buffering, etc)
                start()
            }
        }catch (e:Exception){
            Log.d(TAG, "initAfterBinding: ${e.message}")
        }

        binding.apply {
            val questionNum = viewModel.questionNum.plus(1)
            Log.d(TAG, "setAnswerMode: $questionNum")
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

    private fun initToolbar() {
        val toolbar : Toolbar = binding.layoutToolbar.tbToolbar
        toolbar.setTitleTextColor(ContextCompat.getColor(requireContext(), R.color.white))
        toolbar.initToolbar("모의 면접", isBlack = false, isBackAvailable = true){
            popBackStack()
        }
    }

    private fun initCamera() {
        cameraManager = CameraManager(
            requireContext(),
            this,
            binding.previewInterview,
            this
        )

        cameraManager.startCamera()
    }

    private fun startTimer() {
        binding.apply {
            cpiInterviewCounter.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.emerald_400))

            timer = object : CountDownTimer(60000, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    val secondsUntilFinished = millisUntilFinished / 1000
                    cpiInterviewCounter.progress = secondsUntilFinished.toInt()
                    btnInterviewCounter.text = secondsUntilFinished.toString()

                    if (secondsUntilFinished <= 10) {
                        cpiInterviewCounter.setIndicatorColor(ContextCompat.getColor(requireContext(), R.color.sunset))
                    }
                }
                override fun onFinish() {
                    cameraManager.stopCamera()
                    viewInterviewBlack.visibility = View.VISIBLE
                    toastMessage("답변 시간이 종료되었습니다.\n계속해서 다음 문제를 진행해주세요.")
                }
            }.start()
        }
    }

    fun onImageAnalyzed(smileProb: Float) {
        smileProbResult.add(smileProb)
    }

    fun speechStart(){
        with(binding) {
            if(!naverRecognizer?.getSpeechRecognizer()?.isRunning!!) {
                // Start button is pushed when SpeechRecognizer's state is inactive.
                // Run SpeechRecongizer by calling recognize().
                mResult = ""
                tvSttResult.text = "Connecting..."
                btnStt.setText(R.string.title_stop)
                naverRecognizer?.recognize()
            } else {
                Log.d(TAG, "stop and wait Final Result")
                btnStt.isEnabled = false;
                naverRecognizer?.getSpeechRecognizer()?.stop()
            }
        }
    }

    // Handle speech recognition Messages.
    private fun handleMessage(msg: Message) {
        with(binding) {
            when (msg.what) {
                R.id.clientReady -> {
                    // Now an user can speak.
                    tvSttResult.text = "Connected"
                    writer = AudioWriterPCM(
                        Environment.getExternalStorageDirectory().absolutePath + "/NaverSpeechTest"
                    )
                    writer!!.open("Test")
                }
                R.id.audioRecording -> writer!!.write((msg.obj as ShortArray))
                R.id.partialResult -> {
                    // Extract obj property typed with String.
                    mResult = msg.obj.toString()
                    tvSttResult.text = mResult
                }
                R.id.finalResult -> {
                    // Extract obj property typed with String array.
                    // The first element is recognition result for speech.
                    val speechRecognitionResult = msg.obj as SpeechRecognitionResult
                    val results = speechRecognitionResult.results
                    val strBuf = StringBuilder()
                    for (result in results) {
                        strBuf.append(result)
                        strBuf.append("\n")
                    }
                    mResult = strBuf.toString()
                    tvSttResult.text = mResult
                }
                R.id.recognitionError -> {
                    if (writer != null) {
                        writer!!.close()
                    }
                    mResult = "Error code : " + msg.obj.toString()
                    tvSttResult.text = mResult
                    btnStt.setText(R.string.title_start)
                    btnStt.isEnabled = true
                }
                R.id.clientInactive -> {
                    if (writer != null) {
                        writer!!.close()
                    }
                    btnStt.setText(R.string.title_start)
                    btnStt.isEnabled = true
                }
            }
        }
    }

    // Declare handler for handling SpeechRecognizer thread's Messages.
    internal class RecognitionHandler(fragment: InterviewFragment) : Handler(Looper.getMainLooper()) {
        private val mFragment: WeakReference<InterviewFragment> = WeakReference(fragment)

        override fun handleMessage(msg: Message) {
            val fragment = mFragment.get()
            fragment?.handleMessage(msg)
        }
    }
}

