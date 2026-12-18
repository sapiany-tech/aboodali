package com.example

import android.content.Context
import android.content.Intent
import androidx.test.core.app.ApplicationProvider
import com.example.data.NetworkModeController
import com.example.data.SwitchOutcome
import com.example.data.SystemInfoCollector
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf

@RunWith(RobolectricTestRunner::class)
class NetworkModeRobolectricTest {

  @Test
  fun dialerUriEncodesHashCharactersProperly() {
    val uri = NetworkModeController.buildEncodedDialUri()
    assertEquals("tel", uri.scheme)
    assertFalse("Encoded URI must not contain raw #", uri.encodedSchemeSpecificPart.contains('#'))
    assertTrue("Encoded URI must contain %23 for #", uri.encodedSchemeSpecificPart.contains("%23"))
    assertEquals("*#*#4636#*#*", uri.schemeSpecificPart)
  }

  @Test
  fun openSecretCodeDialerLaunchesActionDialIntent() {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val controller = NetworkModeController(context)
    val outcome = controller.openSecretCodeDialer()
    assertTrue(outcome is SwitchOutcome.DialerOpened)

    val started: Intent? = shadowOf(context as android.app.Application).nextStartedActivity
    assertEquals(Intent.ACTION_DIAL, started?.action)
    assertEquals("*#*#4636#*#*", started?.data?.schemeSpecificPart)
  }

  @Test
  fun systemInfoCollectorFormatsBytesAndReturnsValidDeviceIdentity() = runTest {
    val context = ApplicationProvider.getApplicationContext<Context>()
    val controller = NetworkModeController(context)
    val collector = SystemInfoCollector(context, controller)
    val snap = collector.collect()

    assertTrue(snap.apiLevel > 0)
    assertTrue(snap.cpuCores >= 1)
    assertEquals("2.00 GB", collector.formatBytes(2L * 1024L * 1024L * 1024L))
    assertEquals("512 MB", collector.formatBytes(512L * 1024L * 1024L))
  }
}
