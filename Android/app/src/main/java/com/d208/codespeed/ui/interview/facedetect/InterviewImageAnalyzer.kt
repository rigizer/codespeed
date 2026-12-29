package com.d208.codespeed.ui.interview.facedetect

import android.graphics.*
import android.util.Log
import androidx.annotation.OptIn
import androidx.camera.core.ExperimentalGetImage
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.fragment.app.Fragment
import com.d208.codespeed.ui.interview.InterviewFragment
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

private const val TAG = "BaseImageAnalyzer_코드스피드"
class InterviewImageAnalyzer : ImageAnalysis.Analyzer {
    lateinit var fragment: Fragment

    private val realTimeOpts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_ACCURATE)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
        .build()

    private val detector = FaceDetection.getClient(realTimeOpts)

    private fun detectInImage(image: InputImage): Task<List<Face>> {
        return detector.process(image)
    }

    private fun onSuccess(
        results: List<Face>
    ) {
        results.forEach {
            if (it.smilingProbability != null) {
                val smileProb = it.smilingProbability
                (fragment as? InterviewFragment)?.onImageAnalyzed(smileProb!!)

            }
        }
    }

    private fun onFailure(e: Exception) {
//        Log.w(TAG, "Face Detector failed.$e")
    }

    @OptIn(ExperimentalGetImage::class)
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        mediaImage?.let { it ->
            detectInImage(InputImage.fromMediaImage(it, imageProxy.imageInfo.rotationDegrees))
                .addOnSuccessListener { results ->
                    onSuccess(results)
                }
                .addOnFailureListener { e ->
                    onFailure(e)
                }
                .addOnCompleteListener {
                    imageProxy.close()
                }
        }
    }
}