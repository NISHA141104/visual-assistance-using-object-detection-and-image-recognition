package com.blindcicerone.ui.viewModels

import android.app.Application
import androidx.lifecycle.MutableLiveData
import com.blindcicerone.base.viewModel.BaseViewModel
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject



@HiltViewModel
class MainViewModel @Inject constructor(
    application: Application
):BaseViewModel(application) {


    val initTalk = MutableLiveData<Boolean>()
    val startListening = MutableLiveData<Boolean>()
    val reinitiate = MutableLiveData<Boolean>()
    val tts = MutableLiveData<String>()

    val goToObjectDetection = MutableLiveData<Boolean>()
    val goToTextToSpeech = MutableLiveData<Boolean>()

    fun startInitialTalk() {
        initTalk.postValue(true)
    }

    fun startListening() {
        startListening.postValue(true)
    }

    fun speak(text: String) {
        tts.postValue(text)
    }


    fun startObjectDetection() {
        goToObjectDetection.postValue(true)
    }

    fun startTextToSpeech() {
        goToTextToSpeech.postValue(true)
    }

    fun reInitiate() {
        reinitiate.postValue(true)
    }
}