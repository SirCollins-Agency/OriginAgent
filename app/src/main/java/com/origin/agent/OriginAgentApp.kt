package com.origin.agent

import android.app.Application
import com.origin.agent.data.OriginStore

class OriginAgentApp : Application() {
    val store: OriginStore by lazy { OriginStore() }
}
