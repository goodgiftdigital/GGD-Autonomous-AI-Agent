package com.goodgiftdigital.agent

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.R
import com.goodgiftdigital.agent.permissions.PermissionCategoryStatus
import com.goodgiftdigital.agent.permissions.PermissionStateInspector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class PermissionStateRobolectricTest {

    @Test
    fun `app name matches Goodgift Digital branding`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        assertEquals("GGD AI Agent", context.getString(R.string.app_name))
    }

    @Test
    fun `permission inspector reports compliant in-app mode without prohibited permissions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val items = PermissionStateInspector.inspect(context)

        val inAppEngine = items.first { it.id == "in_app_engine" }
        assertEquals(PermissionCategoryStatus.ACTIVE, inAppEngine.status)

        val overlay = items.first { it.id == "floating_overlay" }
        assertEquals(PermissionCategoryStatus.NOT_REQUIRED, overlay.status)

        val mic = items.first { it.id == "microphone" }
        assertEquals(PermissionCategoryStatus.DEFERRED_PHASE_3, mic.status)

        val pkgInfo = context.packageManager.getPackageInfo(
            context.packageName,
            android.content.pm.PackageManager.GET_PERMISSIONS
        )
        val declared = pkgInfo.requestedPermissions?.toList().orEmpty()
        assertFalse(declared.contains("android.permission.BIND_ACCESSIBILITY_SERVICE"))
        assertFalse(declared.contains("android.permission.SYSTEM_ALERT_WINDOW"))
        assertFalse(declared.contains("android.permission.QUERY_ALL_PACKAGES"))
        assertTrue(items.isNotEmpty())
    }
}
