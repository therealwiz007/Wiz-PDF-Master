package com.wizlabs.pdfmaster

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.ui.Modifier
import androidx.core.content.FileProvider
import java.io.File
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch

sealed interface Screen {
    data object Home : Screen
    data object Camera : Screen
    data object Review : Screen
    data class Crop(val index: Int) : Screen
    data class Viewer(val ref: PdfRef, val sign: Boolean = false, val fill: Boolean = false, val export: Boolean = false) : Screen
    data object Settings : Screen
    data object Tools : Screen
    data object Merge : Screen
    /** Page grid: reorder, rotate, delete, extract; [split] opens the split dialog straight away. */
    data class Pages(val ref: PdfRef, val password: String? = null, val split: Boolean = false) : Screen {
        override fun toString() = "Pages(${ref.key}, $split)"       // never put the password in a route name
    }
    data class Compress(val ref: PdfRef, val password: String? = null) : Screen {
        override fun toString() = "Compress(${ref.key})"
    }
    /** Export pages as JPEG pictures; [page] preselects a single page (zero-based). */
    data class ToJpg(val ref: PdfRef, val password: String? = null, val page: Int? = null) : Screen {
        override fun toString() = "ToJpg(${ref.key}, $page)"
    }
    /** Add a password to a PDF, or remove the one it has. */
    data class Protect(val ref: PdfRef, val password: String? = null) : Screen {
        override fun toString() = "Protect(${ref.key})"
    }
    /** Highlight, draw and write notes on the pages; starts on [page]. */
    data class Annotate(val ref: PdfRef, val password: String? = null, val page: Int = 0) : Screen {
        override fun toString() = "Annotate(${ref.key})"
    }
    /** Watermark, or page numbers when [numbers] is set. */
    data class Stamp(val ref: PdfRef, val password: String? = null, val numbers: Boolean = false) : Screen {
        override fun toString() = "Stamp(${ref.key}, $numbers)"
    }
    /** Fill in the form fields of a PDF. */
    data class Form(val ref: PdfRef, val password: String? = null) : Screen {
        override fun toString() = "Form(${ref.key})"
    }
    data object Qr : Screen
}

class Nav {
    val stack = mutableStateListOf<Screen>(Screen.Home)
    val current get() = stack.last()
    /** Direction of the last navigation, for the slide transition (true = deeper). */
    var forward = true
        private set
    fun push(s: Screen) { forward = true; stack.add(s) }
    fun pop(): Boolean = if (stack.size > 1) { forward = false; stack.removeAt(stack.lastIndex); true } else false
    /** Replace the top screen (e.g. Review -> Viewer after saving, so Back goes home). */
    fun replace(s: Screen) { if (stack.size > 1) stack[stack.lastIndex] = s else stack.add(s) }
    fun popTo(s: Screen) { forward = false; while (stack.size > 1 && stack.last() != s) stack.removeAt(stack.lastIndex) }
}

class MainActivity : ComponentActivity() {
    private val nav = Nav()
    private var update: com.wizlabs.update.WizUpdate? = null
    private val uiScope = kotlinx.coroutines.MainScope()
    private val feel by lazy { com.wizlabs.pdfmaster.ui.WizFeel(this) { window.decorView } }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        applyBars()
        if (savedInstanceState == null) handleIntent(intent)
        setContent {
            WizTheme {
                val dark = com.wizlabs.pdfmaster.ui.theme.Ruby.dark
                androidx.compose.runtime.SideEffect { applyBars() }   // bar icon colours follow the in-app theme
                val motion = rememberMotionOn()
                LaunchedEffect(motion) { feel.reduceMotion = !motion }
                CompositionLocalProvider(com.wizlabs.pdfmaster.ui.LocalWizFeel provides feel) { AppRoot(nav) }
            }
        }
        // Play update card (flexible, Home only, English) after the content is set.
        update = createWizUpdate(this)
        PdfUi.hideCard = { update?.hideCard() }
        // A PDF the user just made is the success moment for the rating prompt (Play decides whether it shows).
        com.wizlabs.pdfmaster.ui.WizFeel.current = feel
        uiScope.launch {
            WizMoments.saved.collect { name ->
                feel.play(com.wizlabs.pdfmaster.engine.Slot.PDF_SAVED)
                if (name != null) com.wizlabs.pdfmaster.ui.mascot.PaigeBus.post(com.wizlabs.pdfmaster.engine.PaigeEvent.ScanSaved(name))
                SaveMoment.report(this@MainActivity)
            }
        }
    }

    override fun onResume() { super.onResume(); update?.onResume() }
    override fun onPause() { update?.onPause(); super.onPause() }
    /** The sound pool lives only while the app is visible. */
    override fun onStop() { feel.release(); com.wizlabs.ads.WizAds.onActivityStop(); super.onStop() }
    override fun onDestroy() { uiScope.cancel(); com.wizlabs.pdfmaster.ui.WizFeel.current = null; PdfUi.hideCard = null; update?.onDestroy(); update = null; super.onDestroy() }

    /** Edge-to-edge without any API on Play's deprecated list (see WizEdgeToEdge). */
    private fun applyBars() = WizEdgeToEdge.apply(this, com.wizlabs.pdfmaster.ui.theme.ThemePref.darkNow)

    override fun onStart() {
        super.onStart()
        com.wizlabs.ads.WizAds.onActivityStart(this)   // session count only; no SDK in this build
    }

    override fun dispatchTouchEvent(ev: android.view.MotionEvent): Boolean {
        if (ev.actionMasked == android.view.MotionEvent.ACTION_DOWN) MotionIdle.onTouch()
        return super.dispatchTouchEvent(ev)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        if (LaunchActions.from(intent)) { nav.popTo(Screen.Home); return }
        if (debugSeed(intent)) return
        HomeShortcuts.refFrom(intent)?.let { ref -> openFromShortcut(ref); return }
        val uri: Uri = when (intent?.action) {
            Intent.ACTION_VIEW -> intent.data
            Intent.ACTION_SEND -> {
                @Suppress("DEPRECATION")
                if (android.os.Build.VERSION.SDK_INT >= 33) intent.getParcelableExtra(Intent.EXTRA_STREAM, Uri::class.java)
                else intent.getParcelableExtra(Intent.EXTRA_STREAM)
            }
            else -> null
        } ?: return
        if (DefaultPdfApp.isSample(uri)) return      // our own "set as default" sample: the Home card confirms
        openExternal(this, nav, uri)
    }

    /**
     * Debug builds only (store screenshots and QA): `--es wiz_seed <folder>` imports the pictures in
     * files/seed/<folder> through the normal scan pipeline and opens Review. Never active in release builds.
     */
    private fun debugSeed(intent: Intent?): Boolean {
        if (applicationInfo.flags and android.content.pm.ApplicationInfo.FLAG_DEBUGGABLE == 0) return false
        if (intent?.getBooleanExtra("wiz_sheet", false) == true) { LaunchActions.debugSheet = true; return true }
        val dir = intent?.getStringExtra("wiz_seed") ?: return false
        val files = File(filesDir, "seed/$dir").listFiles()?.filter { it.isFile }?.sortedBy { it.name } ?: return true
        App.appScope.launch(kotlinx.coroutines.Dispatchers.Main) {
            ScanSession.clear(this@MainActivity)
            importImages(this@MainActivity, files.map { Uri.fromFile(it) }) { }
            if (ScanSession.pages.isNotEmpty()) { nav.popTo(Screen.Home); nav.push(Screen.Review) }
        }
        return true
    }

    /** A PDF pinned to the phone's home screen was tapped. */
    private fun openFromShortcut(ref: PdfRef) {
        when (ref) {
            is PdfRef.Local -> App.appScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                Library.awaitLoaded()           // the library is read off the main thread at start-up
                val doc = Library.doc(ref.docId)
                kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.Main) {
                    if (doc == null) { toast(this@MainActivity, "This document was deleted"); return@withContext }
                    nav.popTo(Screen.Home)
                    nav.push(Screen.Viewer(PdfRef.Local(doc.id, doc.name)))
                }
            }
            is PdfRef.External -> {
                Library.touchRecent(this, ref.uri)
                nav.popTo(Screen.Home)
                nav.push(Screen.Viewer(ref))
            }
        }
    }
}

fun openExternal(ctx: Context, nav: Nav, uri: Uri, sign: Boolean = false, fill: Boolean = false) {
    runCatching {
        ctx.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    val (name, _) = queryNameSize(ctx, uri)
    Library.touchRecent(ctx, uri)
    nav.push(Screen.Viewer(PdfRef.External(uri, name.removeSuffix(".pdf").removeSuffix(".PDF")), sign, fill))
}

@Composable
fun AppRoot(nav: Nav) {
    val peek = remember { BackPeek() }
    // Once the back transition has played, drop the peek so the next visit starts full size.
    LaunchedEffect(nav.current) { kotlinx.coroutines.delay(650); if (!peek.dragging) peek.reset() }
    // Tell the ads gate where we are, so slots know if they may appear (plan 3.4).
    LaunchedEffect(nav.current) { com.wizlabs.ads.WizAds.onScreen(AdsSetup.nameOf(nav.current)) }
    if (LaunchActions.debugSheet) { com.wizlabs.pdfmaster.ui.mascot.EmotionSheet(); return }
    val ctxOb = androidx.compose.ui.platform.LocalContext.current
    var showOnboarding by remember { mutableStateOf(!Prefs.onboarded(ctxOb)) }
    if (showOnboarding) {
        OnboardingScreen { Prefs.setOnboarded(ctxOb); showOnboarding = false }
        return
    }
    CompositionLocalProvider(LocalBackPeek provides peek) {
    WizBackHandler(nav.current.toString(), enabled = nav.stack.size > 1) { nav.pop() }
    // Surface sets the default text/icon colour for every screen (otherwise plain Text is black).
    // imePadding: with edge-to-edge the window no longer resizes for the keyboard (target 35+), so the root lifts content above it.
    androidx.compose.material3.Surface(Modifier.fillMaxSize().imePadding(), color = WizBg, contentColor = WizText) {
        AnimatedContent(
            targetState = nav.current,
            transitionSpec = {
                // Slide deeper screens in from the right, back out to the right; a short fade keeps it soft.
                if (nav.forward) {
                    (slideInHorizontally(tween(300, easing = Emphasized)) { it / 4 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(300, easing = Emphasized)) { -it / 8 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(300, easing = Emphasized)) { -it / 8 } + fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(300, easing = Emphasized)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "nav"
        ) { screen ->
          // Camera preview is a SurfaceView, which ignores layer transforms: no peek there.
          Box(if (screen == Screen.Camera || screen == Screen.Qr) Modifier.fillMaxSize() else Modifier.fillMaxSize().backPeek(screen.toString())) {
            when (screen) {
                Screen.Home -> HomeScreen(nav)
                Screen.Camera -> CameraScreen(nav)
                Screen.Review -> ReviewScreen(nav)
                is Screen.Crop -> CropScreen(nav, screen.index)
                is Screen.Viewer -> ViewerScreen(nav, screen.ref, screen.sign, screen.fill, screen.export)
                Screen.Settings -> SettingsScreen(nav)
                Screen.Tools -> ToolsScreen(nav)
                Screen.Merge -> MergeScreen(nav)
                is Screen.Pages -> PagesScreen(nav, screen.ref, screen.password, screen.split)
                is Screen.Compress -> CompressScreen(nav, screen.ref, screen.password)
                is Screen.ToJpg -> PdfToJpgScreen(nav, screen.ref, screen.password, screen.page)
                is Screen.Protect -> ProtectScreen(nav, screen.ref, screen.password)
                is Screen.Annotate -> AnnotateScreen(nav, screen.ref, screen.password, screen.page)
                is Screen.Stamp -> StampScreen(nav, screen.ref, screen.password, screen.numbers)
                is Screen.Form -> FormScreen(nav, screen.ref, screen.password)
                Screen.Qr -> QrScreen(nav)
            }
          }
        }
    }
    }
}

// ---- Sharing / exporting -------------------------------------------------------------------

/** Copy [doc] to a nicely named file in cache/share and return a FileProvider Uri for it. */
fun shareUriFor(ctx: Context, doc: Doc): Uri {
    val dir = File(ctx.cacheDir, "share").apply { mkdirs() }
    dir.listFiles()?.filter { it.name.endsWith(".pdf") && System.currentTimeMillis() - it.lastModified() > 3_600_000 }
        ?.forEach { it.delete() }
    val f = File(dir, safeFileName(doc.name) + ".pdf")
    Library.fileOf(ctx, doc.id).copyTo(f, overwrite = true)
    return FileProvider.getUriForFile(ctx, ctx.packageName + ".files", f)
}

fun sharePdf(ctx: Context, uri: Uri, title: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "application/pdf"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_SUBJECT, title)
        // "Made with Wiz PDF Master" + Play link (Settings switch). Only text next to the file; the PDF is never touched.
        com.wizlabs.pdfmaster.data.WizLinks.shareText(com.wizlabs.pdfmaster.ui.WizSettings.shareLink, ctx.getString(R.string.share_made_with))
            ?.let { putExtra(Intent.EXTRA_TEXT, it) }
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    ctx.startActivity(Intent.createChooser(send, "Share PDF").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

fun shareText(ctx: Context, text: String) {
    val send = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    ctx.startActivity(Intent.createChooser(send, "Share text").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
}

fun copyDocTo(ctx: Context, doc: Doc, target: Uri): Boolean = runCatching {
    ctx.contentResolver.openOutputStream(target, "w")?.use { out ->
        Library.fileOf(ctx, doc.id).inputStream().use { it.copyTo(out) }
    } != null
}.getOrDefault(false)

fun toast(ctx: Context, msg: String) = Toast.makeText(ctx, msg, Toast.LENGTH_SHORT).show()
