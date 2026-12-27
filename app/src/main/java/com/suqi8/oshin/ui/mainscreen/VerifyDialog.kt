package com.suqi8.oshin.ui.mainscreen

import android.annotation.SuppressLint
import android.widget.Toast
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.highcapable.yukihookapi.hook.factory.prefs
import com.suqi8.oshin.BuildConfig
import com.suqi8.oshin.R
import top.yukonga.miuix.kmp.basic.ButtonDefaults
import top.yukonga.miuix.kmp.basic.TextButton
import top.yukonga.miuix.kmp.basic.TextField
import top.yukonga.miuix.kmp.extra.SuperDialog

@OptIn(ExperimentalAnimationApi::class)
@SuppressLint("LocalContextConfigurationRead")
@Composable
fun VerifyDialog() {
    val context = LocalContext.current

    val fullVersion = BuildConfig.VERSION_NAME
    val currentVersionPrefix = fullVersion.split(".")[0] + "." + fullVersion.split(".")[1]

    val show = remember {
        mutableStateOf((context.prefs("settings").getString("verifyVersion", "0") != currentVersionPrefix) && context.resources.configuration.locales[0].language.endsWith("zh"))
    }
    var inputText by remember { mutableStateOf("") }

    val verifySuccessText = stringResource(R.string.verify_success)
    val verifyInputIncorrectText = stringResource(R.string.verify_input_incorrect)

    val onVerificationSuccess = {
        Toast.makeText(context, verifySuccessText, Toast.LENGTH_SHORT).show()
        context.prefs("settings").edit()
            .putString("verifyVersion", currentVersionPrefix).apply()
        show.value = false
    }

    if (show.value && !BuildConfig.DEBUG) {
        SuperDialog(
            show = show,
            summary = stringResource(R.string.verify_dialog_summary)
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                TextVerificationContent(
                    text = inputText,
                    onTextChange = { inputText = it },
                    onVerify = {
                        when {
                            inputText.contains("github.com/suqi8/OShin", ignoreCase = true) -> onVerificationSuccess()
                            inputText.contains("github.com/Xposed-Modules-Repo/com.suqi8.oshin", ignoreCase = true) -> onVerificationSuccess()
                            else -> Toast.makeText(context, verifyInputIncorrectText, Toast.LENGTH_SHORT).show()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun TextVerificationContent(
    text: String,
    onTextChange: (String) -> Unit,
    onVerify: () -> Unit
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        TextField(
            value = text,
            onValueChange = onTextChange,
            label = stringResource(R.string.verify_github_address_label),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(8.dp))
        TextButton(
            modifier = Modifier.fillMaxWidth(),
            onClick = onVerify,
            colors = ButtonDefaults.textButtonColorsPrimary(),
            text = stringResource(R.string.verify_button)
        )
    }
}
