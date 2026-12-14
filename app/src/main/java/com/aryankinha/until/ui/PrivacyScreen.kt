package com.aryankinha.until.ui

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aryankinha.until.ui.components.BackButton
import com.aryankinha.until.ui.components.Hairline
import com.aryankinha.until.ui.components.SectionLabel
import com.aryankinha.until.ui.components.TextAction
import com.aryankinha.until.ui.theme.LocalUntilColors
import com.aryankinha.until.ui.theme.UntilType

const val PRIVACY_URL = "https://aryankinha.github.io/Until/privacy.html"
const val PRIVACY_EMAIL = "aryankinha2@gmail.com"
const val PRIVACY_LAST_UPDATED = "14 December 2026"

@Composable
fun PrivacyScreen(onBack: () -> Unit) {
    val colors = LocalUntilColors.current
    val context = LocalContext.current

    fun open(url: String) {
        val intent = if (url.startsWith("mailto:")) {
            Intent(Intent.ACTION_SENDTO, Uri.parse(url))
        } else {
            Intent(Intent.ACTION_VIEW, Uri.parse(url))
        }
        runCatching { context.startActivity(intent) }
            .onFailure {
                Toast.makeText(context, "No app available to open this link.", Toast.LENGTH_SHORT)
                    .show()
            }
    }

    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
        Column(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth()
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, end = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                BackButton(onClick = onBack)
            }

            Spacer(Modifier.height(32.dp))

            Appear {
                Column {
                    SectionLabel("Privacy", Modifier.semantics { heading() })
                    Spacer(Modifier.height(12.dp))
                    Text(
                        text = "Your data stays here.",
                        style = UntilType.heroTitle.copy(fontSize = 32.sp, lineHeight = 38.sp),
                        color = colors.text,
                        modifier = Modifier.semantics { heading() },
                    )
                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Until does not collect, share, or sell your data. It has no account, no ads, no analytics, and no internet permission.",
                        style = UntilType.body,
                        color = colors.secondary,
                    )
                }
            }

            Spacer(Modifier.height(28.dp))

            PrivacySection(
                title = "What Until stores",
                body = "Until stores the countdowns you create — title, date, optional time, colour, and widget settings — in the app's private storage on your Android device. This information is used only to show your countdowns and home-screen widgets.",
            )
            PrivacySection(
                title = "What Until does not collect",
                body = "No name, email address, phone number, or account.\nNo location, contacts, calendar, photos, camera, microphone, or files.\nNo analytics, crash reports, advertising identifiers, or usage tracking.\nNo third-party SDKs that collect data.",
            )
            PrivacySection(
                title = "Android backup",
                body = "If you have Android backup enabled, your device's operating system may include app data in a backup to your Google account, or transfer it to a new device. That backup or transfer is controlled by Android and Google, not by Until, and Until does not receive a copy of it. You can turn Android backup off in your device settings.",
            )
            PrivacySection(
                title = "Deleting your data",
                body = "You are in control of the data on your device: delete a countdown inside Until, clear the app's storage in Android Settings → Apps → Until → Storage, or uninstall Until. Because Until has no server, there is no separate server-side data to delete or request.",
            )
            PrivacySection(
                title = "Children",
                body = "Until is a general-purpose utility and is not directed to children under 13. It does not collect personal information from anyone.",
            )
            PrivacySection(
                title = "Permissions",
                body = "Until requests only RECEIVE_BOOT_COMPLETED, so it can restore widget update schedules after your device restarts. It does not request internet, location, contacts, camera, microphone, storage, or advertising permissions.",
            )
            PrivacySection(
                title = "Changes",
                body = "If this policy changes, the new version will be posted at this URL with a new date. The current version always describes the app distributed on Google Play.",
            )

            Spacer(Modifier.height(4.dp))
            Hairline()
            Spacer(Modifier.height(20.dp))

            SectionLabel("Contact", Modifier.semantics { heading() })
            Spacer(Modifier.height(8.dp))
            TextAction(
                text = "Email $PRIVACY_EMAIL",
                onClick = { open("mailto:$PRIVACY_EMAIL") },
                color = colors.text,
                modifier = Modifier.fillMaxWidth(),
            )
            TextAction(
                text = "Open the full policy online",
                onClick = { open(PRIVACY_URL) },
                color = colors.text,
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                text = PRIVACY_URL.removePrefix("https://"),
                style = UntilType.rowMeta,
                color = colors.tertiary,
                modifier = Modifier.padding(start = 4.dp, bottom = 14.dp),
            )
            Text(
                text = "Last updated $PRIVACY_LAST_UPDATED",
                style = UntilType.rowMeta,
                color = colors.tertiary,
                modifier = Modifier.padding(start = 4.dp),
            )
        }
    }
}

@Composable
private fun PrivacySection(title: String, body: String) {
    val colors = LocalUntilColors.current
    Column(Modifier.padding(bottom = 24.dp)) {
        SectionLabel(title, Modifier.semantics { heading() })
        Spacer(Modifier.height(8.dp))
        Text(
            text = body,
            style = UntilType.body,
            color = colors.secondary,
        )
    }
}
