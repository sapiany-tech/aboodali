package com.example

import com.example.data.NetworkModeController
import com.example.data.NetworkModeSpec
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NetworkModeUnitTest {

  @Test
  fun rilCodesMatchExactSpecification() {
    assertEquals(1, NetworkModeSpec.ONLY_2G.rilCode)
    assertEquals(2, NetworkModeSpec.ONLY_3G.rilCode)
    assertEquals(11, NetworkModeSpec.ONLY_4G.rilCode)
    assertEquals(23, NetworkModeSpec.ONLY_5G.rilCode)
    assertEquals(9, NetworkModeSpec.AUTO_2G_3G_4G.rilCode)
    assertEquals(26, NetworkModeSpec.AUTO_2G_3G_4G_5G.rilCode)
  }

  @Test
  fun fromRilCodeResolvesKnownAndUnknownCodes() {
    assertEquals(NetworkModeSpec.ONLY_4G, NetworkModeSpec.fromRilCode(11))
    assertEquals(NetworkModeSpec.AUTO_2G_3G_4G_5G, NetworkModeSpec.fromRilCode(26))
    assertNull(NetworkModeSpec.fromRilCode(999))
    assertNull(NetworkModeSpec.fromRilCode(null))
  }

  @Test
  fun rootCommandUsesExactSettingsGlobalSyntax() {
    assertEquals(
      "settings put global preferred_network_mode 11",
      NetworkModeController.buildRootModeCommand(NetworkModeSpec.ONLY_4G.rilCode),
    )
    assertEquals(
      "settings put global preferred_network_mode 23",
      NetworkModeController.buildRootModeCommand(NetworkModeSpec.ONLY_5G.rilCode),
    )
  }

  @Test
  fun hiddenRadioTargetsFollowExactPriorityOrder() {
    val targets = NetworkModeController.HIDDEN_RADIO_TARGETS
    assertEquals(4, targets.size)
    assertEquals("com.android.phone" to "com.android.phone.settings.RadioInfo", targets[0].pkg to targets[0].cls)
    assertEquals("com.android.settings" to "com.android.settings.RadioInfo", targets[1].pkg to targets[1].cls)
    assertEquals("com.android.settings" to "com.android.settings.TestingSettings", targets[2].pkg to targets[2].cls)
    assertEquals("com.android.settings" to "com.android.settings.Settings\$RadioInfoActivity", targets[3].pkg to targets[3].cls)
  }
}
