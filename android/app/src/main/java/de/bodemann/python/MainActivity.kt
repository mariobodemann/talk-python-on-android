package de.bodemann.python

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.graphics.Bitmap
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import de.bodemann.fraktur.R
import de.bodemann.python.hsm.DirectHsm
import de.bodemann.python.hsm.WebHsm
import de.bodemann.python.theme.PythonTheme

sealed class Mode {
    object Embedded : Mode()
    object WebServer : Mode()
}

class MainActivity : ComponentActivity() {
    private val pythons by lazy {
        mapOf(
            Mode.WebServer to WebHsm(applicationContext),
            Mode.Embedded to DirectHsm(applicationContext),
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            var matplotBitmap: Bitmap? by remember { mutableStateOf<Bitmap?>(null) }

            PythonTheme {
                AppView(
                    encrypt = ::encrypt,
                    decrypt = ::decrypt,
                    matplot = { matplotBitmap = matplot() },
                    copyToClipboard = ::copyToClipboard,
                )
                matplotBitmap?.let { bmp ->
                    Image(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background.copy(alpha = 0.8f))
                            .clickable(
                                onClick = { matplotBitmap = null }
                            ),
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null
                    )
                }
            }
        }
    }

    private fun encrypt(mode: Mode, message: String): String = try {
        val hsm = pythons[mode]!!
        val result = hsm.encrypt(message)
        result
    } catch (e: Exception) {
        Log.e("MAinPY", "Couldn't encrypt.", e)
        ""
    }

    private fun decrypt(mode: Mode, message: String): String = try {
        val hsm = pythons[mode]!!
        val result = hsm.decrypt(message)
        result
    } catch (e: Exception) {
        Log.e("MaInPy", "Couldn't decrypt.", e)
        ""
    }

    private fun matplot() =
        (pythons[Mode.Embedded] as DirectHsm).matplot()

    private fun copyToClipboard(message: String) {
        val manager = getSystemService(ClipboardManager::class.java)
        manager.setPrimaryClip(
            ClipData(
                ClipDescription(
                    "label",
                    arrayOf("plain/text")
                ),
                ClipData.Item(
                    message
                )
            )
        )
    }
}

@Preview
@Composable
@OptIn(ExperimentalMaterial3Api::class)
fun AppView(
    encrypt: (Mode, String) -> String = { _, _ -> "" },
    decrypt: (Mode, String) -> String = { _, _ -> "" },
    matplot: () -> Unit = { },
    copyToClipboard: (String) -> Unit = {},
) {
    var mode by remember { mutableStateOf<Mode>(Mode.WebServer) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(R.string.app_name)) },
                actions = {
                    IconButton(
                        modifier = Modifier.markIfSame(mode, Mode.WebServer),
                        onClick = { mode = Mode.WebServer }
                    ) {
                        Text("🌐")
                    }
                    IconButton(
                        modifier = Modifier.markIfSame(mode, Mode.Embedded),
                        onClick = { mode = Mode.Embedded }
                    ) {
                        Text("🐍")
                    }
                    IconButton(
                        modifier = Modifier.background(
                            color = Color.Transparent, shape = RoundedCornerShape(124.dp)
                        ),
                        onClick = matplot,
                    ) {
                        Text("📈")
                    }
                }
            )
        },
        modifier = Modifier.fillMaxSize()
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxWidth()
        ) {
            var plainText: String by remember { mutableStateOf("") }
            var encryptedText: String by remember { mutableStateOf("") }

            TextField(
                value = plainText,
                modifier = Modifier.fillMaxWidth(),
                onValueChange = { plainText = it },
                label = { Text("Plain Text") },
                trailingIcon = {
                    IconButton(onClick = {
                        copyToClipboard(plainText)
                    }) { Text("📋") }
                })
            Row {
                Spacer(modifier = Modifier.weight(1.0f))
                Button(onClick = { encryptedText = encrypt(mode, plainText) }) { Text("⬇️") }
                Button(onClick = { plainText = decrypt(mode, encryptedText) }) { Text("⬆️") }
                Spacer(modifier = Modifier.weight(1.0f))
            }
            TextField(
                value = encryptedText,
                modifier = Modifier.fillMaxWidth(),
                onValueChange = { encryptedText = it },
                label = { Text("Encrypted Text") },
                trailingIcon = {
                    IconButton(onClick = {
                        copyToClipboard(encryptedText)
                    }) { Text("📋") }
                }
            )
        }
    }
}

@Composable
private fun Modifier.markIfSame(a: Mode, b: Mode) = background(
    color = if (a.javaClass == b.javaClass) {
        Color.DarkGray
    } else {
        Color.Transparent
    },
    shape = RoundedCornerShape(124.dp)
)
