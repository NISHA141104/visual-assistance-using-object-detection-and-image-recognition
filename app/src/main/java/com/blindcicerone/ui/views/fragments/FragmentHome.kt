package com.blindcicerone.ui.views.fragments

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.blindcicerone.R
import com.blindcicerone.base.view.BaseFragment
import com.blindcicerone.databinding.LayoutHomeBinding
import com.blindcicerone.ui.viewModels.MainViewModel
import com.blindcicerone.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale
import kotlin.math.log


@AndroidEntryPoint
class FragmentHome:BaseFragment() {
    private lateinit var binding: LayoutHomeBinding
    private val viewModel : MainViewModel by activityViewModels()
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        binding = LayoutHomeBinding.inflate(inflater, container, false)
        viewModelObserver()
        clickListener()
        return binding.root
    }

    private fun viewModelObserver() {
        viewModel.goToObjectDetection.observe(viewLifecycleOwner) {
            if (it) {
                viewModel.goToObjectDetection.value = false
                findNavController().navigate(R.id.action_fragmentHome_to_fragmentObjectDetection)
            }
        }
        viewModel.goToTextToSpeech.observe(viewLifecycleOwner) {
            if (it) {
                viewModel.goToTextToSpeech.value = false
                findNavController().navigate(R.id.action_fragmentHome_to_fragmentTextToSpeech)
            }
        }
    }


    override fun clickListener() {

    }

    override fun onStart() {
        super.onStart()
    }



    companion object{
        private const val TAG = "FragmentHome"
    }

}