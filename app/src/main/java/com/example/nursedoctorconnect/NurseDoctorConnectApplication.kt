package com.example.nursedoctorconnect

import android.app.Application
import com.example.nursedoctorconnect.data.database.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class NurseDoctorConnectApplication : Application() {

    val applicationScope = CoroutineScope(SupervisorJob())

    override fun onCreate() {
        super.onCreate()

        AppDatabase.getDatabase(this, applicationScope)
    }
}