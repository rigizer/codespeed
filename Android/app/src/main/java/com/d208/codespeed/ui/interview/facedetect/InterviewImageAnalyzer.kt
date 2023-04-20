package com.d208.codespeed.ui.interview.facedetect

import android.annotation.SuppressLint
import android.graphics.*
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.android.gms.tasks.Task
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.Face
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

private const val TAG = "BaseImageAnalyzer_코드스피드"
class InterviewImageAnalyzer : ImageAnalysis.Analyzer {
    private val realTimeOpts = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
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
                Log.d("코드스피드", "initCamera: ${smileProb}")
            }
        }
    }

    private fun onFailure(e: Exception) {
        Log.w(TAG, "Face Detector failed.$e")
    }

    @SuppressLint("UnsafeExperimentalUsageError")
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