package io.originlabs.originagent.core

import org.junit.Assert.assertEquals
import org.junit.Test

class AppwriteConfigTest {
    @Test
    fun endpointPointsAtAppwriteCloud() {
        assertEquals("https://fra.cloud.appwrite.io/v1", AppwriteConfig.ENDPOINT)
    }

    @Test
    fun projectIdMatchesTheOriginAgentProject() {
        assertEquals("6b1d1bf60017dd0ef7d7", AppwriteConfig.PROJECT_ID)
    }

    @Test
    fun projectNameMatchesTheConsoleProject() {
        assertEquals("OriginAgent-Backend", AppwriteConfig.PROJECT_NAME)
    }

    @Test
    fun appVersionTracksTheBuild() {
        assertEquals("1.0.0", AppwriteConfig.APP_VERSION)
    }
}
