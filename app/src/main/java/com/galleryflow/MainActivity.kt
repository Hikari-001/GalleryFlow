package com.galleryflow

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.galleryflow.ui.settings.AppStrings
import com.galleryflow.ui.settings.LocaleHelper
import com.galleryflow.ui.settings.SettingsManager
import com.galleryflow.ui.theme.DeepSeaBlue
import com.galleryflow.ui.theme.TextSecondary
import com.galleryflow.ui.theme.TextTertiary
import com.galleryflow.ui.theme.WarmGold

/**
 * Entry point for Gallery Flow.
 *
 * Handles runtime permission requests for:
 * - Photo access (MediaStore images)
 * - Audio access (local music files)
 * before launching the main app experience.
 */
class MainActivity : ComponentActivity() {

    private val requiredPermissions = buildList {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            add(Manifest.permission.READ_MEDIA_IMAGES)
            add(Manifest.permission.READ_MEDIA_AUDIO)
        } else {
            add(Manifest.permission.READ_EXTERNAL_STORAGE)
        }
    }.toTypedArray()

    private var onPermissionsResult: (() -> Unit)? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { onPermissionsResult?.invoke() }

    override fun attachBaseContext(newBase: Context) {
        val s = SettingsManager.get(newBase)
        val wrapped = LocaleHelper.wrapContext(newBase, s.language)
        super.attachBaseContext(wrapped)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            var hasPermissions by remember { mutableStateOf(checkPermissions()) }

            LaunchedEffect(Unit) {
                hasPermissions = checkPermissions()
            }

            // Register callback that updates state when permission result returns
            LaunchedEffect(Unit) {
                onPermissionsResult = { hasPermissions = checkPermissions() }
            }

            // Also re-check on resume (user might have granted via system settings)
            DisposableEffect(Unit) {
                onDispose { onPermissionsResult = null }
            }

            if (hasPermissions) {
                GalleryFlowApp()
            } else {
                PermissionGate(
                    onRequestPermissions = {
                        permissionLauncher.launch(requiredPermissions)
                    }
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
    }

    private fun checkPermissions(): Boolean {
        return requiredPermissions.all { permission ->
            ContextCompat.checkSelfPermission(this, permission) ==
                PackageManager.PERMISSION_GRANTED
        }
    }
}

@Composable
private fun PermissionGate(onRequestPermissions: () -> Unit) {
    val ctx = LocalContext.current
    val str = AppStrings.remember(ctx)

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(DeepSeaBlue),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(32.dp)
        ) {
            Text(
                text = str.get("gallery_flow"),
                fontSize = 28.sp,
                color = WarmGold,
                letterSpacing = 6.sp,
                textAlign = TextAlign.Center
            )
            Text(
                text = str.get("app_subtitle"),
                fontSize = 16.sp,
                color = TextTertiary,
                letterSpacing = 4.sp,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(48.dp))

            Text(
                text = str.get("perm_desc"),
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp
            )
            Text(
                text = str.get("perm_need"),
                fontSize = 13.sp,
                color = TextTertiary,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = onRequestPermissions,
                colors = ButtonDefaults.buttonColors(containerColor = WarmGold)
            ) {
                Text(str.get("grant_access"), color = DeepSeaBlue, letterSpacing = 2.sp)
            }
        }
    }
}
