package com.example

import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class MainLaunchCheckTest {
    @Test
    fun checkMainActivityLaunch() {
        val controller = Robolectric.buildActivity(MainActivity::class.java).setup()
        assert(!controller.get().isFinishing)
    }
}
