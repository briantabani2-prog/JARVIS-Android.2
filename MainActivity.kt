package com.faith.jarvis

import android.Manifest
import android.app.Activity
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.provider.AlarmClock
import android.speech.RecognizerIntent
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale

private val Night = Color(0xFF090B16)
private val Panel = Color(0xFF151A2B)
private val Violet = Color(0xFF9B8CFF)
private val Muted = Color(0xFFADB4C8)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var ttsReady = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        tts = TextToSpeech(this) { status ->
            ttsReady = status == TextToSpeech.SUCCESS
            if (ttsReady) {
                tts?.language = Locale.getDefault()
                // Select a female-sounding installed voice when the device provides one.
                val voices = tts?.voices?.filter { !it.isNetworkConnectionRequired } ?: emptyList()
                val preferred = voices.firstOrNull {
                    val label = (it.name + " " + it.locale).lowercase()
                    label.contains("female") || label.contains("woman")
                }
                if (preferred != null) tts?.voice = preferred
                tts?.setSpeechRate(0.92f)
                tts?.setPitch(1.12f)
            }
        }
        setContent { JarvisScreen(::speak, ::handleCommand) }
    }

    private fun speak(text: String) {
        if (ttsReady) tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "jarvis_reply")
    }

    private fun handleCommand(raw: String): String {
        val command = raw.trim().lowercase(Locale.getDefault())
        return when {
            command.contains("open youtube") -> launchPackage("com.google.android.youtube", "I couldn't find YouTube on this phone.")
            command.contains("open whatsapp") -> launchPackage("com.whatsapp", "I couldn't find WhatsApp on this phone.")
            command.contains("open camera") -> {
                try {
                    startActivity(Intent("android.media.action.IMAGE_CAPTURE"))
                    "Opening the camera."
                } catch (_: Exception) { "I couldn't open the camera." }
            }
            command.contains("set alarm") -> {
                try {
                    val i = Intent(AlarmClock.ACTION_SET_ALARM).putExtra(AlarmClock.EXTRA_SKIP_UI, false)
                    startActivity(i)
                    "Opening the alarm screen. Please confirm the alarm time."
                } catch (_: Exception) { "I couldn't open the alarm app." }
            }
            command.contains("what time") || command == "time" ->
                "The time on your phone is " + java.text.SimpleDateFormat("h:mm a", Locale.getDefault()).format(java.util.Date()) + "."
            command.startsWith("hello") || command.startsWith("hi") ->
                "Hello. I'm Jarvis, your personal assistant. How can I help?"
            else ->
                "I heard: $raw. I can currently open supported apps, open the camera, show the time and help you set an alarm. To answer general questions and plan more complex tasks, connect a secure AI service in the next setup step."
        }
    }

    private fun launchPackage(pkg: String, failure: String): String {
        return try {
            val launch = packageManager.getLaunchIntentForPackage(pkg)
            if (launch == null) failure else {
                startActivity(launch)
                "Opening the app."
            }
        } catch (_: Exception) { failure }
    }

    override fun onDestroy() {
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

@Composable
private fun JarvisScreen(speak: (String) -> Unit, handleCommand: (String) -> String) {
    val context = LocalContext.current
    var input by remember { mutableStateOf("") }
    var listening by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Your assistant is ready") }
    val messages = remember { mutableStateListOf("JARVIS: Hello. I'm Jarvis. How may I assist you?") }

    val speechLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        listening = false
        val spoken = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)?.firstOrNull()
        if (!spoken.isNullOrBlank()) {
            input = spoken
            val reply = handleCommand(spoken)
            messages.add("YOU: $spoken")
            messages.add("JARVIS: $reply")
            speak(reply)
            status = "Ready for your next instruction"
        } else status = "I didn't catch that. Please try again."
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) startListening(context as Activity, speechLauncher) else status = "Microphone permission is needed for voice commands."
    }

    fun submit(text: String) {
        if (text.isBlank()) return
        messages.add("YOU: $text")
        val reply = handleCommand(text)
        messages.add("JARVIS: $reply")
        speak(reply)
        input = ""
        status = "Ready for your next instruction"
    }

    Column(
        modifier = Modifier.fillMaxSize().background(
            Brush.verticalGradient(listOf(Color(0xFF11152A), Night, Color(0xFF080A12)))
        ).padding(18.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text("J.A.R.V.I.S", color = Color.White, fontSize = 27.sp, fontWeight = FontWeight.Bold)
                Text("PERSONAL AI ASSISTANT", color = Violet, fontSize = 10.sp, letterSpacing = 2.sp)
            }
            Surface(color = Color(0xFF1D2940), shape = RoundedCornerShape(50)) {
                Text("● ONLINE", color = Color(0xFF83E6B0), modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp), fontSize = 10.sp)
            }
        }
        Spacer(Modifier.height(28.dp))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Box(
                Modifier.size(172.dp).background(
                    Brush.radialGradient(listOf(Color(0xFF6654C8), Color(0xFF28234D), Color.Transparent)),
                    CircleShape
                ),
                contentAlignment = Alignment.Center
            ) {
                Box(Modifier.size(104.dp).background(Brush.linearGradient(listOf(Violet, Color(0xFF5446A7))), CircleShape), contentAlignment = Alignment.Center) {
                    Text("J", color = Color.White, fontSize = 58.sp, fontWeight = FontWeight.Light)
                }
            }
        }
        Text(status, color = Muted, modifier = Modifier.fillMaxWidth(), fontSize = 13.sp)
        Spacer(Modifier.height(12.dp))
        Text("CONVERSATION", color = Violet, fontSize = 11.sp, letterSpacing = 1.5.sp)
        LazyColumn(
            modifier = Modifier.weight(1f).fillMaxWidth().padding(top = 8.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            items(messages) { message ->
                val isJarvis = message.startsWith("JARVIS:")
                Surface(color = if (isJarvis) Panel else Color(0xFF20243A), shape = RoundedCornerShape(14.dp), modifier = Modifier.fillMaxWidth()) {
                    Text(message, color = if (isJarvis) Color.White else Color(0xFFD4D8E5), modifier = Modifier.padding(13.dp), fontSize = 14.sp)
                }
            }
        }
        OutlinedTextField(
            value = input, onValueChange = { input = it },
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Tell Jarvis what to do…", color = Muted) },
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = Violet, unfocusedBorderColor = Color(0xFF454B64),
                cursorColor = Violet
            )
        )
        Spacer(Modifier.height(10.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            Button(
                onClick = {
                    if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
                        startListening(context as Activity, speechLauncher)
                    } else permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF5145A5)),
                shape = RoundedCornerShape(14.dp)
            ) { Text("🎙  Speak") }
            Button(
                onClick = { submit(input) },
                modifier = Modifier.weight(1f),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF252B43)),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Send") }
        }
        Spacer(Modifier.height(8.dp))
        Text("Voice availability and sound depend on the voices installed on your Android device.", color = Muted, fontSize = 10.sp)
    }
}

private fun startListening(
    activity: Activity,
    launcher: androidx.activity.result.ActivityResultLauncher<Intent>
) {
    try {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak to Jarvis")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, Locale.getDefault())
        }
        launcher.launch(intent)
    } catch (_: Exception) {
        // Speech recognition service may not be installed or available.
    }
}
