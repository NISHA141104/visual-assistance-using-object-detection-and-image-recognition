package com.blindcicerone.ui.views.fragments

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.camera.core.AspectRatio
import androidx.camera.core.Camera
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.core.R
import androidx.camera.core.TorchState
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.CameraController
import androidx.camera.view.LifecycleCameraController
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.LifecycleOwner
import com.blindcicerone.base.view.BaseFragment
import com.blindcicerone.databinding.LayoutImagetextToSpeechBinding
import com.blindcicerone.ui.viewModels.MainViewModel
import com.blindcicerone.utils.Constants
import com.blindcicerone.utils.TextRecognitionAnalyzer
import dagger.hilt.android.AndroidEntryPoint
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors


@AndroidEntryPoint
class FragmentTextToSpeech:BaseFragment() {
    private lateinit var binding: LayoutImagetextToSpeechBinding
    private val viewModel : MainViewModel by activityViewModels()
    private var detectedTimer: Long = 0
    private val cameraControler: LifecycleCameraController by lazy {
        LifecycleCameraController(requireContext())
    }
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LayoutImagetextToSpeechBinding.inflate(inflater, container, false)
        clickListener()
        init()
        return binding.root
    }


    private fun init(){
       /**/

        Handler(Looper.getMainLooper()).postDelayed({
            binding.viewFinder.apply {
                setBackgroundColor(Color.BLACK)
                implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                scaleType = PreviewView.ScaleType.FILL_START
            }.also { previewView ->
                binding.progressBar.visibility = View.GONE
                startTextRecognition(
                    context = requireContext(),
                    cameraController = cameraControler,
                    lifecycleOwner = this,
                    previewView = previewView,
                    onDetectedTextUpdated = {

                        if(System.currentTimeMillis() - detectedTimer > Constants.TEXT_RECOGNITION_THRESHOLD_TIME){
                            viewModel.speak(it.trim())
                            detectedTimer = System.currentTimeMillis()
                        }

                    }
                )
            }
        }, 1000)
    }



    override fun clickListener() {

    }

    private fun startTextRecognition(
        context: Context,
        cameraController: LifecycleCameraController,
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView,
        onDetectedTextUpdated: (String) -> Unit
    ) {

        cameraController.imageAnalysisTargetSize = CameraController.OutputSize(AspectRatio.RATIO_16_9)
        cameraController.setImageAnalysisAnalyzer(
            ContextCompat.getMainExecutor(context),
            TextRecognitionAnalyzer(onDetectedTextUpdated = onDetectedTextUpdated)
        )

        cameraController.bindToLifecycle(lifecycleOwner)
        previewView.controller = cameraController
    }


    companion object{
        private const val TAG = "FragmentTextToSpeech"
    }


}