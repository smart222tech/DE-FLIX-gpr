package com.lagradost.cloudstream4.viewmodels

import kotlin.test.assertFalse
import kotlin.test.assertTrue
import kotlin.test.Test

class UpdateVersionTest {
    @Test
    fun onlyHigherVersionsAreNewer() {
        assertTrue(isNewerVersion("v4.9.2", "4.9.1"))
        assertTrue(isNewerVersion("v4.10.0", "4.9.1"))
        assertTrue(isNewerVersion("v5", "4.9.1"))
        assertFalse(isNewerVersion("v4.9.1", "4.9.1"))
        assertFalse(isNewerVersion("v1.0.0", "4.9.1"))
        assertFalse(isNewerVersion("latest", "4.9.1"))
    }
}
