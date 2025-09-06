package com.blindcicerone.utils

object Constants {
    const val INIT_SPEECH = "Hello, Welcome to Blind Cicerone, Please Select one of the options, for Object Detection Say Object Detection, for Text Recognition Say Text Recognition"
    const val FAILED_SPEECH = "Sorry, I didn't get that. Please try again"

    const val INIT_ID = "init_id"
    const val  FAILED_ID = "failed_id"
    const val OBJECT_DETECTION_ID = "object_detection_id"
    const val TEXT_RECOGNITION_ID = "text_recognition_id"
    const val TEXT_RECOGNITION_THRESHOLD_TIME = 10000
    const val OBJECT_DETECTION_THRESHOLD_TIME = 2000
    enum class Options(val value: String) {
        OBJECTDETECTION("object detection"),
        TEXT_RECOGNITION("text recognition")


    }
}