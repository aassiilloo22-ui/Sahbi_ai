package com.sahbiai.app

import android.Manifest
import android.app.role.RoleManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.Build
import android.provider.Settings
import android.view.View
import android.speech.RecognitionListener
import android.speech.RecognizerIntent
import android.speech.SpeechRecognizer
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import java.util.Locale
import java.text.SimpleDateFormat
import java.util.Date

private val Purple = Color(0xFF7826E8)
private val Ink = Color(0xFF24123D)
private val Page = Color(0xFF160E25)

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var speechRecognizer: SpeechRecognizer? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY)
        tts = TextToSpeech(this) { status ->
            if (status == TextToSpeech.SUCCESS) {
                val result = tts?.setLanguage(Locale("ar", "TN"))
                if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) tts?.setLanguage(Locale("ar"))
            }
        }
        setContent {
            MaterialTheme(colorScheme = darkColorScheme(primary = Purple, background = Page, surface = Color(0xFF251735))) {
                SahbiApp(onSpeak = { say(it) }, onListen = { callback -> startListening(callback) })
            }
        }
    }

    private fun say(text: String) { tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "sahbi-${System.currentTimeMillis()}") }

    private fun releaseSpeechRecognizer() {
        speechRecognizer?.cancel()
        speechRecognizer?.destroy()
        speechRecognizer = null
    }

    private fun startListening(onText: (String) -> Unit) {
        if (!SpeechRecognizer.isRecognitionAvailable(this)) { say("التعرّف على الصوت موش متوفر في التليفون هذا"); return }
        releaseSpeechRecognizer()
        speechRecognizer = SpeechRecognizer.createSpeechRecognizer(this)
        speechRecognizer?.setRecognitionListener(object : RecognitionListener {
            override fun onReadyForSpeech(params: Bundle?) {}
            override fun onBeginningOfSpeech() {}
            override fun onRmsChanged(rmsdB: Float) {}
            override fun onBufferReceived(buffer: ByteArray?) {}
            override fun onEndOfSpeech() {}
            override fun onError(error: Int) {
                releaseSpeechRecognizer()
                say("ما فهمتش، عاود احكيلي")
            }
            override fun onResults(results: Bundle?) {
                val words = results?.getStringArrayList(SpeechRecognizer.RESULTS_RECOGNITION)?.firstOrNull()
                releaseSpeechRecognizer()
                if (!words.isNullOrBlank()) onText(words)
            }
            override fun onPartialResults(partialResults: Bundle?) {}
            override fun onEvent(eventType: Int, params: Bundle?) {}
        })
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, "ar-TN")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, "ar-TN")
            putExtra(RecognizerIntent.EXTRA_PARTIAL_RESULTS, false)
        }
        speechRecognizer?.startListening(intent)
    }

    override fun onStop() {
        // Do not keep the microphone or speech output active after the app leaves the foreground.
        releaseSpeechRecognizer()
        tts?.stop()
        super.onStop()
    }

    override fun onDestroy() {
        releaseSpeechRecognizer()
        tts?.stop()
        tts?.shutdown()
        super.onDestroy()
    }
}

private data class ChatLine(val text: String, val fromUser: Boolean)

@Composable
private fun SahbiApp(onSpeak: (String) -> Unit, onListen: ((String) -> Unit) -> Unit) {
    var page by remember { mutableStateOf("home") }
    var pendingVoiceCallback by remember { mutableStateOf<((String) -> Unit)?>(null) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) onListen { recognized ->
            val callback = pendingVoiceCallback
            pendingVoiceCallback = null
            if (callback != null) callback(recognized) else onSpeak("سمعتك تقول: $recognized")
        } else { pendingVoiceCallback = null; onSpeak("يلزمني إذن الميكروفون باش نسمعك") }
    }
    fun requestMic() {
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) {
            onListen { recognized -> onSpeak("سمعتك تقول: $recognized") }
        } else { pendingVoiceCallback = null; permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    }
    if (page == "home") {
        ReferenceHome(onChat = { page = "chat" }, onMic = { page = "chat" },
            onFeature = { label -> when (label) { "الإعدادات" -> page = "settings"; "اختيار المحرك" -> page = "avatar3d"; "المساعدة الذكية" -> page = "phoneApps"; else -> onSpeak("قسم $label، مازال قيد التطوير") } },
            onInfo = { onSpeak("Sahbi AI، المساعد الذكي Assiliano باللهجة التونسية") })
    } else if (page == "settings") SettingsPage(onBack = { page = "home" })
    else if (page == "avatar3d") Assiliano3DStage(onBack = { page = "home" })
    else if (page == "phoneApps") PhoneAppsPage(onBack = { page = "home" })
    else ChatPage(onBack = { page = "home" }, onSpeak = onSpeak, onMic = { callback ->
        if (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED) onListen(callback)
        else { pendingVoiceCallback = callback; permissionLauncher.launch(Manifest.permission.RECORD_AUDIO) }
    })
}

@Composable
private fun ReferenceHome(onChat: () -> Unit, onMic: () -> Unit, onFeature: (String) -> Unit, onInfo: () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize().background(Page)) {
        Image(painter = painterResource(id = R.drawable.sahbi_home_reference),
            contentDescription = "واجهة Sahbi AI Assiliano المرجعية",
            modifier = Modifier.fillMaxSize(), contentScale = ContentScale.FillBounds)
        TouchZone(Modifier.offset(x = maxWidth * 0.88f, y = maxHeight * 0.055f).size(maxWidth * 0.10f, maxHeight * 0.07f), onMic)
        TouchZone(Modifier.offset(x = maxWidth * 0.53f, y = maxHeight * 0.385f).size(maxWidth * 0.44f, maxHeight * 0.095f), onChat)
        TouchZone(Modifier.offset(x = maxWidth * 0.53f, y = maxHeight * 0.485f).size(maxWidth * 0.44f, maxHeight * 0.085f), { onFeature("الصوت العربي") })
        TouchZone(Modifier.offset(x = maxWidth * 0.53f, y = maxHeight * 0.575f).size(maxWidth * 0.44f, maxHeight * 0.085f), { onFeature("المساعدة الذكية") })
        TouchZone(Modifier.offset(x = maxWidth * 0.53f, y = maxHeight * 0.665f).size(maxWidth * 0.44f, maxHeight * 0.075f), { onFeature("اختيار المحرك") })
        TouchZone(Modifier.offset(x = maxWidth * 0.52f, y = maxHeight * 0.75f).size(maxWidth * 0.45f, maxHeight * 0.075f), onChat)
        TouchZone(Modifier.offset(x = maxWidth * 0.54f, y = maxHeight * 0.84f).size(maxWidth * 0.14f, maxHeight * 0.09f), { onFeature("الإعدادات") })
        TouchZone(Modifier.offset(x = maxWidth * 0.70f, y = maxHeight * 0.84f).size(maxWidth * 0.14f, maxHeight * 0.09f), onInfo)
        TouchZone(Modifier.offset(x = maxWidth * 0.85f, y = maxHeight * 0.84f).size(maxWidth * 0.13f, maxHeight * 0.09f), { onFeature("تقييم التطبيق") })
    }
}


private data class LaunchableApp(val label: String, val launchIntent: Intent)

@Composable
private fun PhoneAppsPage(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val apps = remember {
        val query = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
        @Suppress("DEPRECATION")
        context.packageManager.queryIntentActivities(query, 0)
            .mapNotNull { info ->
                val launch = context.packageManager.getLaunchIntentForPackage(info.activityInfo.packageName)
                if (launch == null) null else LaunchableApp(
                    info.loadLabel(context.packageManager).toString(),
                    launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
            .distinctBy { it.label.lowercase() }
            .sortedBy { it.label.lowercase() }
    }
    Column(
        Modifier.fillMaxSize().background(Page).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White)
            }
            Text("تطبيقات الهاتف", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
        }
        Text("اختار التطبيق اللي تحب Assiliano تفتحو. بعض تطبيقات النظام ما تظهرش حسب قيود Android.", color = Color.LightGray, fontSize = 13.sp)
        if (apps.isEmpty()) {
            Text("ما لقيتش تطبيقات قابلة للفتح.", color = Color.White)
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                items(apps) { app ->
                    Surface(
                        color = Color(0xFF30213F),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().clickable {
                            runCatching { context.startActivity(app.launchIntent) }
                        }
                    ) {
                        Text(
                            app.label,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                            fontSize = 16.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TouchZone(modifier: Modifier, onClick: () -> Unit) { Box(modifier = modifier.clickable(onClick = onClick)) }

@Composable
private fun SettingsPage(onBack: () -> Unit) {
    val context = androidx.compose.ui.platform.LocalContext.current
    var apiKey by remember { mutableStateOf(SecureKeyStore.load(context)) }
    var saved by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize().background(Page).padding(20.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White) }
            Text("إعدادات الذكاء الاصطناعي", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
        }
        Text("واجهة الهاتف الرئيسية", color = Color(0xFFD5B8FF), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("تنجم تختار Sahbi AI كشاشة Home. Android يبقى أساس الهاتف، أما Assiliano تولّي الواجهة اللي ترجع لها بزر Home.", color = Color.White)
        OutlinedButton(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    val roleManager = context.getSystemService(RoleManager::class.java)
                    if (roleManager != null && roleManager.isRoleAvailable(RoleManager.ROLE_HOME)) {
                        context.startActivity(roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME))
                    } else {
                        context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                    }
                } else {
                    context.startActivity(Intent(Settings.ACTION_MANAGE_DEFAULT_APPS_SETTINGS))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("اختيار Sahbi AI كشاشة Home") }
        Text("ربط Gemini", color = Color(0xFFD5B8FF), fontSize = 17.sp, fontWeight = FontWeight.Bold)
        Text("حطّ مفتاح Gemini API متاعك. يتخزّن مشفّر على الهاتف، أما الأفضل للإصدار التجاري تمرير الطلبات عبر خادم خاص لحماية المفتاح.", color = Color.White)
        OutlinedTextField(value = apiKey, onValueChange = { apiKey = it; saved = false }, modifier = Modifier.fillMaxWidth(),
            label = { Text("Gemini API Key") }, placeholder = { Text("ألصق المفتاح هنا") }, singleLine = true,
            visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
            colors = OutlinedTextFieldDefaults.colors(focusedTextColor = Color.White, unfocusedTextColor = Color.White,
                focusedBorderColor = Color(0xFFD5B8FF), unfocusedBorderColor = Color.Gray,
                focusedLabelColor = Color(0xFFD5B8FF), unfocusedLabelColor = Color.LightGray, cursorColor = Color.White))
        Button(onClick = { SecureKeyStore.save(context, apiKey); saved = true }, modifier = Modifier.fillMaxWidth()) { Text("حفظ المفتاح بأمان") }
        if (saved) Text("تم حفظ المفتاح مشفّر في هذا الهاتف.", color = Color(0xFF9BE7B0))
        Text("تنجم تعمل مفتاح من Google AI Studio. استعمال API ينجم يكون عليه تسعير وحدود حسب حسابك.", color = Color.LightGray, fontSize = 12.sp)
        Text("المحرّك: Gemini 4 Hydrogen • generateContent", color = Color(0xFFD5B8FF), fontSize = 12.sp)
        TextButton(onClick = { apiKey = ""; SecureKeyStore.save(context, ""); saved = true }) { Text("مسح المفتاح من الهاتف", color = Color(0xFFFFB4AB)) }
    }
}

@Composable
private fun ChatPage(onBack: () -> Unit, onSpeak: (String) -> Unit, onMic: ((String) -> Unit) -> Unit) {
    var draft by remember { mutableStateOf("") }
    var waiting by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current
    val messages = remember { mutableStateListOf(ChatLine("عسلامة صاحبي ❤️ أنا Assiliano. اكتبلي ولا استعمل الميكروفون.", false)) }
    fun submitMessage(raw: String) {
        val value = raw.trim()
        if (value.isEmpty() || waiting) return
        messages.add(ChatLine(value, true)); draft = ""
        val phoneAction = PhoneCommandRouter.handle(context, value)
        if (phoneAction != null) {
            messages.add(ChatLine(phoneAction, false))
            onSpeak(phoneAction)
            return
        }
        val avatarCommand = AvatarCommandParser.parse(value)
        if (avatarCommand != null) {
            val answer = "فهمت أمرك: ${avatarCommand.reply} أما الحركة وتبديل اللبسة فعلياً يستناو ملف الشخصية ثلاثية الأبعاد الأصلي."
            messages.add(ChatLine(answer, false))
            onSpeak(answer)
            return
        }
        val key = SecureKeyStore.load(context)
        if (key.isBlank()) {
            val answer = "باش نجاوبك بالذكاء الاصطناعي يلزمك تضيف Gemini API Key من الإعدادات. توّا تنجم تستعمل الردود المحلية الأساسية."
            messages.add(ChatLine(answer, false)); onSpeak(answer); return
        }
        waiting = true
        val history = messages.takeLast(12).joinToString("\n") { (if (it.fromUser) "المستخدم" else "Assiliano") + ": " + it.text }
        messages.add(ChatLine("نخمّم ونحضّرلك الإجابة...", false))
        GeminiService.reply(key, history) { result ->
            waiting = false
            if (messages.isNotEmpty() && messages.last().text == "نخمّم ونحضّرلك الإجابة...") messages.removeAt(messages.lastIndex)
            val answer = result.getOrElse { "ما نجمتش نتصل بمحرّك Gemini: ${it.message ?: "تحقّق من الإنترنت والمفتاح"}" }
            messages.add(ChatLine(answer, false)); onSpeak(answer)
        }
    }
    Column(Modifier.fillMaxSize().background(Page).padding(14.dp)) {
        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) { Icon(Icons.Default.ArrowBack, contentDescription = "رجوع", tint = Color.White) }
            Column(Modifier.weight(1f), horizontalAlignment = Alignment.End) {
                Text("محادثة ذكية", color = Color.White, fontSize = 21.sp, fontWeight = FontWeight.Bold)
                Text(if (SecureKeyStore.load(context).isBlank()) "Assiliano • وضع محلي" else "Assiliano • Gemini متصل بالمفتاح", color = Color(0xFFD5B8FF), fontSize = 12.sp)
            }
        }
        LazyColumn(Modifier.weight(1f).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(vertical = 12.dp)) {
            items(messages) { line ->
                Row(Modifier.fillMaxWidth(), horizontalArrangement = if (line.fromUser) Arrangement.Start else Arrangement.End) {
                    Surface(color = if (line.fromUser) Color(0xFF5421A3) else Color(0xFFF0E4FF), shape = RoundedCornerShape(18.dp), modifier = Modifier.widthIn(max = 300.dp)) {
                        Text(line.text, color = if (line.fromUser) Color.White else Ink, modifier = Modifier.padding(13.dp), textAlign = TextAlign.End)
                    }
                }
            }
        }
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            IconButton(onClick = { onMic { recognized -> submitMessage(recognized) } }, enabled = !waiting, modifier = Modifier.size(48.dp).background(Purple, CircleShape)) {
                Icon(Icons.Default.Mic, contentDescription = "تسجيل صوت", tint = Color.White)
            }
            TextField(value = draft, onValueChange = { draft = it }, modifier = Modifier.weight(1f),
                placeholder = { Text("اكتب رسالتك...") }, singleLine = true, shape = RoundedCornerShape(24.dp),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send), keyboardActions = KeyboardActions(onSend = { submitMessage(draft) }),
                colors = TextFieldDefaults.colors(focusedContainerColor = Color(0xFFF4ECFF), unfocusedContainerColor = Color(0xFFF4ECFF), focusedTextColor = Ink, unfocusedTextColor = Ink))
            IconButton(onClick = { submitMessage(draft) }, enabled = !waiting, modifier = Modifier.size(48.dp).background(Purple, CircleShape)) {
                Icon(Icons.Default.Send, contentDescription = "إرسال", tint = Color.White)
            }
        }
    }
}
