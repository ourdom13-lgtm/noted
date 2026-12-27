package com.noted.app.ui.screens

import com.noted.app.data.tr
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.noted.app.R
import com.noted.app.security.AppLock
import com.noted.app.security.PinHash
import com.noted.app.ui.components.PinDots
import com.noted.app.ui.components.PinPad
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The gate that stands in front of the notebook. Nothing inside Noted is
 * composed while this is on screen, so no note text can flash up before the
 * PIN is accepted.
 */
@Composable
fun LockScreen(lock: AppLock, onUnlocked: () -> Unit) {
    var entered by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var failures by rememberSaveable { mutableStateOf(0) }
    var blockedUntil by rememberSaveable { mutableStateOf(0L) }
    var now by remember { mutableStateOf(System.currentTimeMillis()) }
    var checking by remember { mutableStateOf(false) }
    var forgot by rememberSaveable { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    // Five wrong tries buy 30 seconds of quiet, which is enough to make
    // guessing all 10,000 PINs by hand pointless.
    val blockedFor = (blockedUntil - now).coerceAtLeast(0L)

    LaunchedEffect(blockedUntil) {
        while (System.currentTimeMillis() < blockedUntil) {
            now = System.currentTimeMillis()
            delay(200)
        }
        if (blockedUntil > 0L) {
            blockedUntil = 0L
            now = System.currentTimeMillis()
            error = null
        }
    }

    fun attempt(pin: String) {
        if (checking) return
        checking = true
        scope.launch {
            // 120,000 hash rounds are deliberately slow; keep them off the UI thread.
            val accepted = withContext(Dispatchers.Default) { lock.check(pin) }
            checking = false
            if (accepted) {
                onUnlocked()
            } else {
                failures += 1
                if (failures >= 5) {
                    failures = 0
                    blockedUntil = System.currentTimeMillis() + 30_000L
                    error = null
                } else {
                    error = if (5 - failures == 1) tr("Wrong PIN — 1 try left")
                    else "Wrong PIN — ${5 - failures} tries left"
                }
            }
        }
    }

    LaunchedEffect(entered) {
        if (entered.length == PinHash.LENGTH) {
            val pin = entered
            entered = ""
            attempt(pin)
        }
    }

    Box(Modifier.fillMaxSize()) {
        Column(
            Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding().padding(horizontal = 30.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(1f))
            Image(painterResource(R.drawable.noted_logo), null, Modifier.size(54.dp))
            Spacer(Modifier.height(18.dp))
            Text(tr("Notepad is locked"), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(7.dp))
            Text(
                if (blockedFor > 0L) tr("Too many attempts") else tr("Enter your 4-digit PIN"),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(28.dp))
            PinDots(entered.length, error = error != null)
            Spacer(Modifier.height(14.dp))
            Text(
                text = when {
                    blockedFor > 0L -> "Try again in ${(blockedFor + 999) / 1000} s"
                    error != null -> error.orEmpty()
                    else -> ""
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth().height(20.dp)
            )
            Spacer(Modifier.weight(0.7f))
            PinPad(
                onDigit = { digit -> if (entered.length < PinHash.LENGTH) entered += digit },
                onBackspace = { entered = entered.dropLast(1) },
                enabled = blockedFor == 0L && !checking
            )
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = { forgot = true }) {
                Text(tr("Forgot your PIN?"), style = MaterialTheme.typography.labelLarge)
            }
            Spacer(Modifier.weight(0.25f))
        }
    }

    if (forgot) AlertDialog(
        onDismissRequest = { forgot = false },
        title = { Text(tr("Forgotten PIN")) },
        text = {
            Text(
                "Your PIN isn't stored anywhere, so it can't be recovered or emailed to you. " +
                    "The only way back in is to clear Notepad's data in Android Settings → Apps → Notepad → Storage. " +
                    "That also deletes the notes on this phone, so restore a backup afterwards if you have one."
            )
        },
        confirmButton = { TextButton(onClick = { forgot = false }) { Text(tr("Got it")) } }
    )
}
