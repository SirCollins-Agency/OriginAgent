package com.origin.agent

import android.app.Application
import com.origin.agent.data.OriginStore

class OriginAgentApp : Application() {
    lateinit var store: OriginStore
        private set

    override fun onCreate() {
        super.onCreate()
        store = OriginStore(applicationContext)
    }
}
