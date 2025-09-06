package com.blindcicerone.ui.views.activities

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.util.Log
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.NavController
import androidx.navigation.NavOptions
import androidx.navigation.fragment.NavHostFragment
import com.blindcicerone.R
import com.blindcicerone.base.view.BaseActivity
import com.blindcicerone.databinding.ActivityMainBinding
import com.blindcicerone.ui.viewModels.MainViewModel
import com.blindcicerone.ui.views.fragments.FragmentHome
import com.blindcicerone.utils.Constants
import dagger.hilt.android.AndroidEntryPoint
import java.util.Locale


@AndroidEntryPoint
class MainActivity : BaseActivity(), RecognitionListener {
    private val REQUEST_RECORD_PERMISSION = 200
    private val maxLinesInput = 1
    private lateinit var speech: SpeechRecognizer
    private lateinit var recognizerIntent: Intent
    private var listening = false
    private lateinit var binding: ActivityMainBinding
    private lateinit var textToSpeech: TextToSpeech
    private val viewModel : MainViewModel by viewModels()
    //private var isSpeaking = false
    private var doubleBackToExitPressedOnce = false
    private var activeFragment: Int? = 0
    private lateinit var navOptions: NavOptions
    private val onBackPressedCallback: OnBackPressedCallback =
        object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {

                if (activeFragment == R.id.fragmentHome) {
                    processDoubleBackPress()
                } else {
                    getNavController().popBackStack()
                    viewModel.reInitiate()
                }
            }
        }

    private fun processDoubleBackPress() {
        if (doubleBackToExitPressedOnce) {
            finish()
        } else {
            doubleBackToExitPressedOnce = true
            Toast.makeText(this@MainActivity, "Press again to exit", Toast.LENGTH_SHORT).show()
            Handler(Looper.getMainLooper()).postDelayed(
                { doubleBackToExitPressedOnce = false },
                2000
            )
        }
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        enableEdgeToEdge()
        setContentView(binding.root)
        onBackPressedDispatcher.addCallback(this, onBackPressedCallback)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        initFragmentTransitionAnim()
        listenToFragmentNavigation()


        viewModelObserver()
    }

    private fun viewModelObserver() {
        viewModel.startListening.observe(this){
            Log.d(TAG, "viewModelObserver: starting to listen")
           if (it){
               startListening()
           }
        }

        viewModel.initTalk.observe(this){
            if(it){
                Log.d(TAG, "viewModelObserver: starting text to speech")
                FirstSpeak(Constants.INIT_SPEECH,Constants.INIT_ID)
            }
        }

        viewModel.tts.observe(this){
            it?.let {
                //Log.d(TAG, "viewModelObserver: $it $isSpeaking")
                /*if(!isSpeaking){
                    speak(it,Constants.OBJECT_DETECTION_ID)
                }*/
                speak(it,Constants.OBJECT_DETECTION_ID)
            }
        }



        viewModel.reinitiate.observe(this){
            if(it){
                reInit()
            }
        }

    }

    override fun onStart() {
        super.onStart()
        checkForPermission()
    }
    private fun init(){
        speech = SpeechRecognizer.createSpeechRecognizer(this)
        Log.i(TAG, "isRecognitionAvailable: " + SpeechRecognizer.isRecognitionAvailable(this))
        speech.setRecognitionListener(this)
        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        recognizerIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
            "en"
        )
        recognizerIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, maxLinesInput)
        viewModel.startInitialTalk()
    }

    private fun reInit(){
        speech = SpeechRecognizer.createSpeechRecognizer(this)
        Log.i(TAG, "isRecognitionAvailable: " + SpeechRecognizer.isRecognitionAvailable(this))
        speech.setRecognitionListener(this)
        recognizerIntent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH)
        recognizerIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE,
            "en"
        )
        recognizerIntent.putExtra(
            RecognizerIntent.EXTRA_LANGUAGE_MODEL,
            RecognizerIntent.LANGUAGE_MODEL_FREE_FORM
        )
        recognizerIntent.putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, maxLinesInput)
        startListening()
    }

    private fun checkForPermission() {
        Log.d(TAG, "checkForAudioRecordPermission: ${(checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED)} ")
        if(checkSelfPermission(Manifest.permission.RECORD_AUDIO) != android.content.pm.PackageManager.PERMISSION_GRANTED  || ContextCompat.checkSelfPermission(this, android.Manifest.permission.CAMERA) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(
                this@MainActivity, arrayOf<String>(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA),
                REQUEST_RECORD_PERMISSION
            )

        }else {
            init()
        }

    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        when (requestCode) {
            REQUEST_RECORD_PERMISSION -> if (grantResults.size > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                init()
            }
        }
    }


    companion object{
        private const val TAG = "MainActivity"
    }

    override fun onReadyForSpeech(params: Bundle?) {

    }

    override fun onBeginningOfSpeech() {

    }

    override fun onRmsChanged(rmsdB: Float) {
        if (!listening) {
            turnOf()
        }
    }

    override fun onBufferReceived(buffer: ByteArray?) {

    }

    override fun onEndOfSpeech() {

    }

    override fun onError(error: Int) {
        speech.startListening(recognizerIntent)
    }

    override fun onResults(results: Bundle?) {
        Log.i(TAG, "onResults")
        val matches = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)
        var text = ""
        for (result in matches!!) text += result + "\n"
        Log.i(TAG, "onResults=$text")
        verifyResult(text)
    }

    override fun onPartialResults(partialResults: Bundle?) {
        Log.i(TAG, "onPartialResults")
        val matches: ArrayList<String> = partialResults?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION) as ArrayList<String>
        var text = ""
        for (result in matches) text += result + "\n"
        Log.i(TAG, "onPartialResults=$text")
    }

    override fun onEvent(eventType: Int, params: Bundle?) {

    }

    fun startListening() {
        Log.d(TAG, "startListening: is listening $listening")
        if (!listening) {
            speech.startListening(recognizerIntent)
            listening = true
        }

        if(textToSpeech.isSpeaking){
            textToSpeech.stop()
          //  isSpeaking = false
        }
    }

    fun turnOf() {
        speech.stopListening()
        speech.destroy()
    }


    private fun verifyResult(text:String){
        val results = text.split("\n")
        var isDetected = false
        for (result in results) {
            when(result){
                Constants.Options.OBJECTDETECTION.value ->{
                    Log.d(TAG, "verifyResult: go to object detection")
                    listening = false
                    //isSpeaking = false
                    viewModel.startObjectDetection()
                    isDetected = true
                    turnOf()
                }
                Constants.Options.TEXT_RECOGNITION.value ->{
                    Log.d(TAG, "verifyResult: go to text recognition")
                    listening = false
                    //isSpeaking = false
                    viewModel.startTextToSpeech()
                    isDetected = true
                    turnOf()
                }

            }
        }

        Log.d(TAG, "verifyResult: $isDetected")

        if(!isDetected){
            speech.startListening(recognizerIntent)
        }

    }

    private fun FirstSpeak(text:String,id:String){
        textToSpeech = TextToSpeech(this
        ) {
            if (it == TextToSpeech.SUCCESS) {
                textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
            }
        }
        textToSpeech.setLanguage(Locale.ENGLISH)
        textToSpeech.setSpeechRate(0.8f)
        textToSpeech.setOnUtteranceProgressListener(utteranceProgressListener)
    }

    private fun speak(text: String,id: String){
        Log.d(TAG, "speak: $text")
        textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, id)
    }


    val utteranceProgressListener = object : UtteranceProgressListener(){
        override fun onStart(utteranceId: String?) {
           utteranceId?.let {
               when(it){
                   Constants.INIT_ID -> {
                       //isSpeaking = true
                   }
                   Constants.OBJECT_DETECTION_ID -> {
                       //isSpeaking = true
                   }
                   Constants.TEXT_RECOGNITION_ID -> {
                       //isSpeaking = false
                   }
               }
           }
        }

        override fun onDone(utteranceId: String?) {
            utteranceId?.let {
                when(it){
                    Constants.INIT_ID -> {
                        viewModel.startListening()
                    }
                    Constants.OBJECT_DETECTION_ID -> {
                       // isSpeaking = false
                    }
                    Constants.TEXT_RECOGNITION_ID -> {
                        //isSpeaking = false
                    }
                }
            }
        }

        override fun onError(utteranceId: String?) {
            Log.d(TAG, "onError: $utteranceId")
        }

    }


    override fun onDestroy() {
        super.onDestroy()
        textToSpeech.stop()
        textToSpeech.shutdown()
        turnOf()
    }

    private fun listenToFragmentNavigation() {
        val navController = getNavController()

        navController.addOnDestinationChangedListener { controller, destination, arguments ->
            activeFragment = controller.currentDestination?.id
        }
    }

    override fun onSupportNavigateUp(): Boolean {
        return getNavController().navigateUp() || super.onSupportNavigateUp()
    }

    private fun getNavController(): NavController {
        return getHostFragment().navController
    }

    private fun getHostFragment(): NavHostFragment {
        return supportFragmentManager.findFragmentById(R.id.MainFragmentContainer) as NavHostFragment
    }

    private fun initFragmentTransitionAnim() {
        val navBuilder = NavOptions.Builder()
        navBuilder.setEnterAnim(R.anim.enter_from_right).setExitAnim(R.anim.exit_to_left)
            .setPopEnterAnim(R.anim.enter_from_left).setPopExitAnim(R.anim.exit_to_right)

        navOptions = navBuilder.build()
    }



}