package com.om.project

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

/**
 * Application class - required by Hilt for dependency injection setup.
 * Hilt generates the component hierarchy starting from this class.
 */
@HiltAndroidApp
class SmartStudyAlarmApp : Application()
