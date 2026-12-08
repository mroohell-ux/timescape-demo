package com.example.timescapedemo

import android.Manifest
import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.app.Dialog
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.ContentResolver
import android.content.Context

import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.content.res.ColorStateList
import android.content.res.Configuration
import android.graphics.*
import android.graphics.pdf.PdfRenderer
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.ColorDrawable
import android.graphics.drawable.GradientDrawable
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.os.SystemClock
import android.provider.OpenableColumns
import android.provider.DocumentsContract
import android.text.InputType
import android.speech.tts.TextToSpeech
import android.util.Base64
import android.util.JsonReader
import android.util.JsonToken
import android.util.JsonWriter
import android.view.ContextThemeWrapper
import android.view.DragEvent
import android.view.Gravity
import android.view.GestureDetector
import android.view.HapticFeedbackConstants
import android.view.InputDevice
import android.view.KeyEvent
import android.view.LayoutInflater
import android.view.MenuItem
import android.view.MotionEvent
import android.view.View
import android.view.ViewConfiguration
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import android.widget.EditText
import android.widget.FrameLayout
import android.widget.GridLayout
import android.widget.HorizontalScrollView
import android.widget.ImageButton
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.PopupWindow
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.annotation.ColorInt
import androidx.appcompat.content.res.AppCompatResources
import androidx.coordinatorlayout.widget.CoordinatorLayout
import androidx.activity.addCallback
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.appcompat.widget.Toolbar
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.GestureDetectorCompat
import androidx.core.view.doOnLayout
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.core.graphics.ColorUtils
import androidx.core.graphics.applyCanvas
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isGone
import androidx.core.view.isVisible
import androidx.core.view.updateLayoutParams
import androidx.core.view.updatePadding
import androidx.core.widget.NestedScrollView
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.DefaultItemAnimator
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.viewpager2.widget.ViewPager2
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.button.MaterialButton
import com.google.android.material.button.MaterialButtonToggleGroup
import com.google.android.material.card.MaterialCardView
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.navigation.NavigationView
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.slider.Slider
import org.json.JSONArray
import org.json.JSONException
import org.json.JSONObject
import android.webkit.MimeTypeMap
import android.media.MediaMetadataRetriever
import java.io.FileNotFoundException
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.io.InputStream
import java.io.InputStreamReader
import java.io.IOException
import java.io.OutputStreamWriter
import java.io.StringReader
import java.nio.charset.StandardCharsets
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.Collections
import java.util.concurrent.CountDownLatch
import java.util.concurrent.TimeUnit
import java.net.Inet4Address
import java.net.NetworkInterface
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.collections.ArrayDeque
import android.util.Log
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.common.model.DownloadConditions
import com.google.mlkit.common.model.RemoteModelManager
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognition
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModel
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognitionModelIdentifier
import com.google.mlkit.vision.digitalink.recognition.DigitalInkRecognizerOptions
import com.google.mlkit.vision.digitalink.recognition.Ink
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.chinese.ChineseTextRecognizerOptions
class MainActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var rootLayout: CoordinatorLayout
    private lateinit var toolbar: MaterialToolbar
    private lateinit var flowPager: ViewPager2
    private lateinit var flowMotion: FlowPagerMotionController
    private lateinit var flowBar: FlowDockView
    private lateinit var flowChipGroup: FlowDockChipGroup
    private lateinit var flowChipScroll: HorizontalScrollView
    private lateinit var flowLibraryButton: MaterialButton
    private lateinit var flowChipDragController: FlowChipDragController

    private var searchMenuItem: MenuItem? = null
    private var searchView: SearchView? = null
    private var flowSearchQueryText: String = ""
    private var flowSearchQueryNormalized: String = ""
    private var flowSearchReturnState: FlowSearchReturnState? = null
    private var globalSearchQueryText: String = ""
    private var globalSearchQueryNormalized: String = ""
    private val menuVisibilityCacheDuringSearch: MutableMap<Int, Boolean> = mutableMapOf()
    private lateinit var drawerGlobalSearchButton: MaterialButton
    private lateinit var drawerSections: DrawerSections
    private var isUpdatingFlowSearchInput: Boolean = false
    private var isUpdatingGlobalSearchInput: Boolean = false
    private var searchResultsDialog: Dialog? = null
    private var searchResultsSearchView: SearchView? = null
    private var searchResultsAdapter: CardsAdapter? = null
    private var searchResultsLayoutManager: RightRailFlowLayoutManager? = null
    private var searchResultsRecycler: RecyclerView? = null
    private var searchResultsSummary: TextView? = null
    private var searchResultsEmpty: TextView? = null
    private var searchResultEntries: List<SearchResultEntry> = emptyList()

    private lateinit var drawerRecyclerImages: RecyclerView
    private lateinit var drawerAddImagesButton: MaterialButton
    private lateinit var drawerClearImagesButton: MaterialButton
    private lateinit var drawerPickAppBackgroundButton: MaterialButton
    private lateinit var drawerResetAppBackgroundButton: MaterialButton
    private lateinit var drawerExportNotesButton: MaterialButton
    private lateinit var drawerExportStickyNotesButton: MaterialButton
    private lateinit var drawerToggleWatchSyncButton: MaterialButton
    private lateinit var drawerWatchSyncStatus: TextView
    private lateinit var drawerWatchSyncEndpoint: TextView
    private lateinit var drawerCopyWatchEndpointButton: MaterialButton
    private lateinit var drawerWatchSyncHelpButton: MaterialButton
    private lateinit var drawerImportNotesButton: MaterialButton
    private lateinit var drawerVideoMuteToggleButton: MaterialButton
    private lateinit var appBackgroundPreview: ImageView
    private val appBackgroundPresetViews = mutableMapOf<FlowWallpaperPreset, MaterialCardView>()
    private lateinit var notificationFrequencySlider: Slider
    private lateinit var notificationFrequencyValue: TextView
    private lateinit var cardFontSizeSlider: Slider
    private lateinit var cardFontSizeValue: TextView
    private lateinit var drawerPickFontButton: MaterialButton
    private lateinit var drawerResetFontButton: MaterialButton
    private lateinit var cardFontNameView: TextView

    private lateinit var imagesAdapter: SelectedImagesAdapter
    private lateinit var flowAdapter: FlowPagerAdapter

    private val selectedImages: MutableList<BgImage> = mutableListOf()
    private val flows: MutableList<CardFlow> = mutableListOf()
    private val flowControllers: MutableMap<Long, FlowPageController> = mutableMapOf()
    private val flowShuffleStates: MutableMap<Long, FlowShuffleState> = mutableMapOf()

    private val cardTint: TintStyle = TintStyle.None

    private var appBackground: BgImage? = null
    private var appBackgroundPreset = FlowWallpaperPreset.BLUE

    private var nextCardId: Long = 0
    private var nextFlowId: Long = 0
    private var selectedFlowIndex: Int = 0
        set(value) {
            field = value
            if (::flowPager.isInitialized) updateVisibleVideoPlayback()
        }
    private var lastStylusButtonEventTime: Long = Long.MIN_VALUE
    private var spaceFlipKeyActive: Boolean = false
    private var samsungSpenRemoteBridge: SamsungSpenRemoteBridge? = null
    private var notificationFrequencyPerHour: Int = DEFAULT_NOTIFICATION_FREQUENCY_PER_HOUR
    private var cardFontSizeSp: Float = DEFAULT_CARD_FONT_SIZE_SP
    private var cardTypeface: Typeface? = null
    private var cardFontPath: String? = null
    private var cardFontDisplayName: String? = null
    private var isTwoFlowLandscapeEnabled: Boolean = false
    private var isFlowLabelsTemporarilyVisible: Boolean = false
    private var isFlowLabelsWidgetInteractionActive: Boolean = false
    private var flowLabelsInteractionStartedAtMs: Long = 0L
    private val hideFlowLabelsRunnable: Runnable = Runnable {
        if (::flowChipDragController.isInitialized && flowChipDragController.isDragging) {
            flowBar.postDelayed(hideFlowLabelsRunnable, FLOW_LABELS_INTERACTION_RETRY_MS)
            return@Runnable
        }
        if (isFlowLabelsWidgetInteractionActive) {
            val activeDuration = SystemClock.elapsedRealtime() - flowLabelsInteractionStartedAtMs
            if (activeDuration >= FLOW_LABELS_INTERACTION_MAX_DURATION_MS) {
                isFlowLabelsWidgetInteractionActive = false
            } else {
                flowBar.postDelayed(hideFlowLabelsRunnable, FLOW_LABELS_INTERACTION_RETRY_MS)
                return@Runnable
            }
        }
        if (!isFlowLabelsTemporarilyVisible) {
            updateFlowBarVisibility()
            return@Runnable
        }
        isFlowLabelsTemporarilyVisible = false
        updateFlowBarVisibility()
    }
    private var lastFlowChipTapId: Long = -1L
    private var lastFlowChipTapTime: Long = 0L
    private var textToSpeech: TextToSpeech? = null
    private var textToSpeechReady: Boolean = false
    private var textToSpeechInitializing: Boolean = false
    private val pendingTextToSpeechRequests: ArrayDeque<String> = ArrayDeque()
    private val textRecognizer by lazy {
        TextRecognition.getClient(ChineseTextRecognizerOptions.Builder().build())
    }
    private val stickyNotePalette = listOf(
        Color.parseColor("#FFF8A6"),
        Color.parseColor("#FFE0B2"),
        Color.parseColor("#D7FFD9"),
        Color.parseColor("#D7E8FF"),
        Color.parseColor("#FFE4F3")
    )

    private var pendingStickyNoteNotificationTarget: StickyNoteTarget? = null
    private var hasDispatchedStartupStickyNote = false
    private var stickyNoteNotificationJob: Job? = null
    private var videoProgressPersistJob: Job? = null
    private var stickyNoteNotificationSequence = 0
    private var isGlobalVideoMuted: Boolean = false
    private var isVideoPlaybackForeground = false
    private var lanServer: TimescapeLanServer? = null
    private var isWatchSyncEnabled: Boolean = false

    private data class StickyNoteFaces(val front: String, val back: String)

    private sealed interface ImageCardRequest {
        val flowId: Long

        fun toBundle(): Bundle = Bundle().apply {
            putString(STATE_IMAGE_CARD_REQUEST_TYPE, when (this@ImageCardRequest) {
                is ImageCardRequest.Create -> STATE_IMAGE_CARD_REQUEST_TYPE_CREATE
                is ImageCardRequest.Replace -> STATE_IMAGE_CARD_REQUEST_TYPE_REPLACE
            })
            putLong(STATE_IMAGE_CARD_REQUEST_FLOW_ID, flowId)
            if (this@ImageCardRequest is ImageCardRequest.Replace) {
                putLong(STATE_IMAGE_CARD_REQUEST_CARD_ID, cardId)
            }
        }

        data class Create(override val flowId: Long) : ImageCardRequest
        data class Replace(override val flowId: Long, val cardId: Long) : ImageCardRequest

        companion object {
            fun fromBundle(bundle: Bundle?): ImageCardRequest? {
                if (bundle == null) return null
                val flowId = bundle.getLong(STATE_IMAGE_CARD_REQUEST_FLOW_ID, Long.MIN_VALUE)
                if (flowId == Long.MIN_VALUE) return null
                return when (bundle.getString(STATE_IMAGE_CARD_REQUEST_TYPE)) {
                    STATE_IMAGE_CARD_REQUEST_TYPE_CREATE -> Create(flowId)
                    STATE_IMAGE_CARD_REQUEST_TYPE_REPLACE -> {
                        val cardId = bundle.getLong(STATE_IMAGE_CARD_REQUEST_CARD_ID, Long.MIN_VALUE)
                        if (cardId == Long.MIN_VALUE) null else Replace(flowId, cardId)
                    }
                    else -> null
                }
            }
        }
    }

    private var pendingImageCardRequest: ImageCardRequest? = null
    private var pendingHandwritingImageInsert: ((Bitmap) -> Unit)? = null
    private var pendingPdfImportFlowId: Long? = null
    private var pendingExportFlowId: Long? = null
    private var pendingExportFileName: String? = null

    private data class HandwritingDialogExtras(
        val baseBitmap: Bitmap? = null,
        val lockedCanvasSize: Pair<Int, Int>? = null,
        val disableCanvasPalette: Boolean = false,
        val lockedPaperColor: Int? = null,
        val lockedPaperStyle: HandwritingPaperStyle? = null,
        val lockedFormat: HandwritingFormat? = null,
        val onSaveBitmap: ((Bitmap, HandwritingOptions) -> Boolean)? = null
    )

    private data class CardMoveDragData(
        val sourceFlowId: Long,
        val cardId: Long
    )

    private data class FontLoadSuccess(val path: String, val displayName: String?)

    private data class StickyNoteTarget(
        val flowId: Long,
        val cardId: Long,
        val noteId: Long,
        val frontText: String
    )

    private lateinit var cardMovePagerDragController: CardMovePagerDragController

    private var toolbarBasePaddingTop: Int = 0
    private var toolbarBasePaddingBottom: Int = 0
    private var toolbarBaseHeight: Int = 0
    private var pagerBasePaddingStart: Int = 0
    private var pagerBasePaddingTop: Int = 0
    private var pagerBasePaddingEnd: Int = 0
    private var pagerBasePaddingBottom: Int = 0
    private var flowBarBaseMarginBottom: Int = 0

    private val prefs: SharedPreferences by lazy {
        getSharedPreferences(PREFS_NAME, MODE_PRIVATE)
    }
    private val bookmarkButtonPosition by lazy { FloatingButtonPosition(prefs, "bookmark") }
    private val flipButtonPosition by lazy { FloatingButtonPosition(prefs, "flip") }

    private val pickImages =
        registerForActivityResult(ActivityResultContracts.PickMultipleVisualMedia()) { uris ->
            if (!uris.isNullOrEmpty()) {
                uris.forEach(::persistReadPermission)
                selectedImages.addAll(uris.map { BgImage.UriRef(it) })
                selectedImages.shuffle()
                imagesAdapter.submit(selectedImages)
                refreshAllFlows()
                saveState()
                snackbar("Added ${uris.size} image(s)")
            } else snackbar("No photos selected")
        }

    private val openDocs =
        registerForActivityResult(ActivityResultContracts.OpenMultipleDocuments()) { uris ->
            if (!uris.isNullOrEmpty()) {
                uris.forEach(::persistReadPermission)
                selectedImages.addAll(uris.map { BgImage.UriRef(it) })
                selectedImages.shuffle()
                imagesAdapter.submit(selectedImages)
                refreshAllFlows()
                saveState()
                snackbar("Added ${uris.size} image(s)")
            } else snackbar("No photos selected")
        }

    private val pickVideoFolder =
        registerForActivityResult(ActivityResultContracts.OpenDocumentTree()) { uri ->
            if (uri == null) {
                snackbar(getString(R.string.snackbar_video_folder_missing))
                return@registerForActivityResult
            }
            persistReadPermission(uri)
            prefs.edit().putString(KEY_VIDEO_SOURCE_URI, uri.toString()).apply()
            ensureVideoFlow()
            refreshVideoFlow(showSnackbar = true)
            snackbar(getString(R.string.snackbar_video_folder_saved))
        }

    private val pickImageCard =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            handleImageCardResult(uri)
        }

    private val openImageCard =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            handleImageCardResult(uri)
        }

    private val openHandwritingInsertImage =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            val callback = pendingHandwritingImageInsert
            pendingHandwritingImageInsert = null
            if (uri == null || callback == null) return@registerForActivityResult
            persistReadPermission(uri)
            val bitmap = openImageUriStream(uri)?.use { BitmapFactory.decodeStream(it) }
            if (bitmap == null) {
                snackbar(getString(R.string.snackbar_app_background_failed))
            } else {
                callback(bitmap)
            }
        }

    private val openPdfCard =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            handlePdfCardResult(uri)
        }

    private val pickAppBackground =
        registerForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
            if (uri != null) {
                handleAppBackgroundUri(uri)
            } else snackbar("No photos selected")
        }

    private val openAppBackground =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                handleAppBackgroundUri(uri)
            } else snackbar("No photos selected")
        }

    private val pickFontLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                importCardFontFromUri(uri)
            } else snackbar(getString(R.string.snackbar_font_no_selection))
        }

    private val exportNotesLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            val fileName = pendingExportFileName ?: buildExportFileName()
            pendingExportFileName = null
            if (uri != null) {
                exportNotes(uri, fileName)
            } else snackbar(getString(R.string.snackbar_export_cancelled))
        }

    private val exportStickyNotesLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            val fileName = pendingExportFileName ?: buildStickyNotesExportFileName()
            pendingExportFileName = null
            if (uri != null) {
                exportStickyNotes(uri, fileName)
            } else snackbar(getString(R.string.snackbar_export_cancelled))
        }

    private val exportFlowLauncher =
        registerForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
            val flowId = pendingExportFlowId
            pendingExportFlowId = null
            val fileName = pendingExportFileName ?: buildExportFileName()
            pendingExportFileName = null
            if (uri != null && flowId != null) {
                val flow = flows.firstOrNull { it.id == flowId }
                if (flow != null) {
                    exportSingleFlow(flow, uri, fileName)
                } else {
                    Log.w(
                        EXPORT_LOG_TAG,
                        "Flow export failed: selected flow not found (flowId=$flowId, fileName=$fileName)"
                    )
                    snackbar(getString(R.string.snackbar_flow_not_found_for_export))
                }
            } else if (uri == null) {
                Log.d(
                    EXPORT_LOG_TAG,
                    "Flow export cancelled: CreateDocument returned null uri (flowId=$flowId, fileName=$fileName)"
                )
                snackbar(getString(R.string.snackbar_export_cancelled))
            } else {
                Log.w(
                    EXPORT_LOG_TAG,
                    "Flow export failed: missing pending flow id while uri was returned (uri=$uri, fileName=$fileName)"
                )
                snackbar(getString(R.string.snackbar_flow_not_found_for_export))
            }
        }

    private val importNotesLauncher =
        registerForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
            if (uri != null) {
                importNotes(uri)
            } else snackbar(getString(R.string.snackbar_import_cancelled))
        }

    override fun dispatchKeyEvent(event: KeyEvent): Boolean {
        if (handleStylusButtonKeyEvent(event)) return true
        if (handleSpaceFlipKeyEvent(event)) return true
        if (event.action == KeyEvent.ACTION_DOWN) {
            val horizontalCards = currentController()?.layoutManager?.isHorizontal == true
            when (event.keyCode) {
                KeyEvent.KEYCODE_DPAD_UP -> if (
                    if (horizontalCards) handleFlowArrowKey(-1) else handleCardArrowKey(-1)
                ) return true
                KeyEvent.KEYCODE_DPAD_DOWN -> if (
                    if (horizontalCards) handleFlowArrowKey(1) else handleCardArrowKey(1)
                ) return true
                KeyEvent.KEYCODE_DPAD_LEFT -> if (
                    if (horizontalCards) handleCardArrowKey(-1) else handleFlowArrowKey(-1)
                ) return true
                KeyEvent.KEYCODE_DPAD_RIGHT -> if (
                    if (horizontalCards) handleCardArrowKey(1) else handleFlowArrowKey(1)
                ) return true
            }
        }
        return super.dispatchKeyEvent(event)
    }

    private fun handleSpaceFlipKeyEvent(event: KeyEvent): Boolean {
        if (event.keyCode != KeyEvent.KEYCODE_SPACE) return false

        if (event.action == KeyEvent.ACTION_UP && spaceFlipKeyActive) {
            spaceFlipKeyActive = false
            return true
        }
        if (event.action != KeyEvent.ACTION_DOWN) return false
        if (spaceFlipKeyActive) return true
        if (!::flowPager.isInitialized || isKeyboardNavigationSuppressed()) return false

        // Consume the complete key sequence. Passing only ACTION_UP to the focused Android view
        // can leave its pressed/ripple overlay drawn as a grey veil after the card has flipped.
        spaceFlipKeyActive = true
        if (event.repeatCount == 0) handleCardFlipKey()
        return true
    }

    private fun handleStylusButtonKeyEvent(event: KeyEvent): Boolean {
        if (!::flowPager.isInitialized) return false
        if (event.action != KeyEvent.ACTION_DOWN || event.repeatCount != 0) return false
        val isStylusButton = event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_PRIMARY ||
            event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_SECONDARY ||
            event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_TERTIARY ||
            event.keyCode == KeyEvent.KEYCODE_STYLUS_BUTTON_TAIL
        if (!isStylusButton) return false
        return dispatchStylusCardFlip(event.eventTime)
    }

    override fun dispatchGenericMotionEvent(event: MotionEvent): Boolean {
        if (handleStylusButtonEvent(event)) return true
        return super.dispatchGenericMotionEvent(event)
    }

    override fun dispatchTouchEvent(event: MotionEvent): Boolean {
        if (handleStylusButtonEvent(event)) return true
        return super.dispatchTouchEvent(event)
    }

    private fun handleStylusButtonEvent(event: MotionEvent): Boolean {
        if (!::flowPager.isInitialized) return false
        if (!event.isFromSource(InputDevice.SOURCE_STYLUS)) return false
        if (event.actionMasked != MotionEvent.ACTION_BUTTON_PRESS) return false
        val supportedButton = event.actionButton == MotionEvent.BUTTON_STYLUS_PRIMARY ||
            event.actionButton == MotionEvent.BUTTON_STYLUS_SECONDARY ||
            event.actionButton == MotionEvent.BUTTON_SECONDARY
        if (!supportedButton) return false
        return dispatchStylusCardFlip(event.eventTime)
    }

    private fun dispatchStylusCardFlip(eventTime: Long): Boolean {
        // Samsung firmware can report one press through the Remote SDK plus Android input paths.
        if (eventTime - lastStylusButtonEventTime in 0..STYLUS_BUTTON_DEDUP_WINDOW_MS) return true
        lastStylusButtonEventTime = eventTime
        return currentController()?.flipCurrentMainCard() == true
    }

    private fun handleCardArrowKey(delta: Int): Boolean {
        if (delta == 0 || !::flowPager.isInitialized) return false
        if (isKeyboardNavigationSuppressed()) return false
        val flow = currentFlow() ?: return false
        val controller = flowControllers[flow.id] ?: return false
        return controller.moveSelectionBy(delta, flow)
    }

    private fun handleCardFlipKey(): Boolean {
        if (!::flowPager.isInitialized || isKeyboardNavigationSuppressed()) return false
        return currentController()?.flipCurrentMainCard() == true
    }

    private fun handleFlowArrowKey(delta: Int): Boolean {
        if (delta == 0 || !::flowPager.isInitialized || flows.isEmpty()) return false
        if (isKeyboardNavigationSuppressed()) return false
        val current = (flowMotion.requestedTarget ?: selectedFlowIndex).coerceIn(0, flows.lastIndex)
        val target = (current + delta).coerceIn(0, flows.lastIndex)
        captureVisibleFlowStates()
        if (target != current) {
            flowMotion.navigateTo(target)
            showFlowLabelsWidgetTemporarily()
        }
        return true
    }

    private fun isKeyboardNavigationSuppressed(): Boolean {
        if (::drawerLayout.isInitialized && drawerLayout.isDrawerOpen(GravityCompat.START)) return true
        val focused = currentFocus
        if (focused?.onCheckIsTextEditor() == true) return true
        return searchView?.hasFocus() == true || searchResultsSearchView?.hasFocus() == true
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        hasDispatchedStartupStickyNote =
            savedInstanceState?.getBoolean(STATE_HAS_SENT_STARTUP_STICKY_NOTE, false) ?: false
        WindowCompat.setDecorFitsSystemWindows(window, false)
        notificationFrequencyPerHour =
            prefs.getInt(KEY_NOTIFICATION_FREQUENCY_PER_HOUR, DEFAULT_NOTIFICATION_FREQUENCY_PER_HOUR)
        cardFontSizeSp = prefs.getFloat(KEY_CARD_FONT_SIZE, DEFAULT_CARD_FONT_SIZE_SP)
        cardFontPath = prefs.getString(KEY_CARD_FONT_PATH, null)
        cardFontDisplayName = prefs.getString(KEY_CARD_FONT_NAME, null)
        if (prefs.contains("flow_reorder_mode_enabled")) {
            prefs.edit().remove("flow_reorder_mode_enabled").apply()
        }
        isTwoFlowLandscapeEnabled = prefs.getBoolean(KEY_TWO_FLOW_LANDSCAPE_ENABLED, false)
        cardTypeface = cardFontPath?.let { loadCardTypeface(it) }
        if (cardTypeface == null) {
            cardFontPath = null
            cardFontDisplayName = null
        }
        setContentView(R.layout.activity_main)
        pendingImageCardRequest = ImageCardRequest.fromBundle(
            savedInstanceState?.getBundle(STATE_PENDING_IMAGE_CARD_REQUEST)
        )
        pendingPdfImportFlowId = savedInstanceState?.getLong(STATE_PENDING_PDF_IMPORT_FLOW_ID, Long.MIN_VALUE)
            ?.takeIf { it != Long.MIN_VALUE }
        pendingExportFlowId = savedInstanceState?.getLong(STATE_PENDING_EXPORT_FLOW_ID, Long.MIN_VALUE)
            ?.takeIf { it != Long.MIN_VALUE }
        pendingExportFileName = savedInstanceState?.getString(STATE_PENDING_EXPORT_FILE_NAME)

        initializeTextToSpeech()
        samsungSpenRemoteBridge = SamsungSpenRemoteBridge(this) {
            runOnUiThread { dispatchStylusCardFlip(SystemClock.uptimeMillis()) }
        }

        drawerLayout = findViewById(R.id.drawerLayout)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)
        rootLayout = findViewById(R.id.rootLayout)
        toolbar = findViewById(R.id.toolbar)
        flowPager = findViewById(R.id.flowPager)
        flowBar = findViewById(R.id.flowBar)
        flowChipGroup = findViewById(R.id.flowChips)
        flowChipScroll = findViewById(R.id.flowChipScroll)
        flowLibraryButton = findViewById(R.id.buttonFlowLibrary)
        flowChipDragController = FlowChipDragController(
            flowChipGroup, flowChipScroll, findViewById(R.id.flowDragHint),
            onReorder = ::moveFlowToIndex,
            onMerge = ::confirmMergeFlows,
            onInteraction = { active ->
                if (active) beginFlowLabelsWidgetInteraction() else endFlowLabelsWidgetInteraction()
            },
            onFailure = { snackbar(getString(R.string.flow_drag_unavailable)) }
        )

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
            window.statusBarColor = Color.TRANSPARENT
            window.navigationBarColor = Color.TRANSPARENT
        }
        WindowCompat.getInsetsController(window, rootLayout).apply {
            isAppearanceLightStatusBars = true
            isAppearanceLightNavigationBars = true
        }

        toolbar.title = ""

        val header = navigationView.getHeaderView(0)
        val drawerBasePaddingTop = header.paddingTop
        val drawerBasePaddingBottom = header.paddingBottom
        drawerSections = DrawerSections(header, savedInstanceState)
        drawerGlobalSearchButton = header.findViewById(R.id.buttonDrawerGlobalSearch)
        drawerExportNotesButton = header.findViewById(R.id.buttonDrawerExportNotes)
        drawerExportStickyNotesButton = header.findViewById(R.id.buttonDrawerExportStickyNotes)
        drawerToggleWatchSyncButton = header.findViewById(R.id.buttonDrawerToggleWatchSync)
        drawerWatchSyncStatus = header.findViewById(R.id.textDrawerWatchSyncStatus)
        drawerWatchSyncEndpoint = header.findViewById(R.id.textDrawerWatchSyncEndpoint)
        drawerCopyWatchEndpointButton = header.findViewById(R.id.buttonDrawerCopyWatchEndpoint)
        drawerWatchSyncHelpButton = header.findViewById(R.id.buttonDrawerWatchSyncHelp)
        drawerImportNotesButton = header.findViewById(R.id.buttonDrawerImportNotes)
        drawerVideoMuteToggleButton = header.findViewById(R.id.buttonDrawerVideoMute)
        drawerRecyclerImages = header.findViewById(R.id.drawerRecyclerImages)
        drawerAddImagesButton = header.findViewById(R.id.buttonDrawerAddImages)
        drawerClearImagesButton = header.findViewById(R.id.buttonDrawerClearImages)
        drawerPickAppBackgroundButton = header.findViewById(R.id.buttonDrawerPickAppBackground)
        drawerResetAppBackgroundButton = header.findViewById(R.id.buttonDrawerResetAppBackground)
        appBackgroundPreview = header.findViewById(R.id.imageAppBackgroundPreview)
        notificationFrequencySlider = header.findViewById(R.id.sliderNotificationFrequency)
        notificationFrequencyValue = header.findViewById(R.id.textNotificationFrequencyValue)
        cardFontSizeSlider = header.findViewById(R.id.sliderCardFontSize)
        cardFontSizeValue = header.findViewById(R.id.textCardFontSizeValue)
        drawerPickFontButton = header.findViewById(R.id.buttonDrawerPickFont)
        drawerResetFontButton = header.findViewById(R.id.buttonDrawerResetFont)
        cardFontNameView = header.findViewById(R.id.textCardFontName)
        val frequencyMin = notificationFrequencySlider.valueFrom
        val frequencyMax = notificationFrequencySlider.valueTo
        val initialFrequencyValue =
            notificationFrequencyPerHour.toFloat().coerceIn(frequencyMin, frequencyMax)
        notificationFrequencySlider.value = initialFrequencyValue
        updateNotificationFrequency(initialFrequencyValue, fromUser = false)
        notificationFrequencySlider.addOnChangeListener { _, value, fromUser ->
            updateNotificationFrequency(value, fromUser)
        }
        val sliderMin = cardFontSizeSlider.valueFrom
        val sliderMax = cardFontSizeSlider.valueTo
        val initialSliderValue = cardFontSizeSp.coerceIn(sliderMin, sliderMax)
        cardFontSizeSlider.value = initialSliderValue
        updateCardFontSize(initialSliderValue, fromUser = false)
        cardFontSizeSlider.addOnChangeListener { _, value, fromUser ->
            updateCardFontSize(value, fromUser)
        }
        updateCardFontLabel()

        drawerGlobalSearchButton.setOnClickListener {
            showGlobalSearchDialog(focusSearchInput = true)
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        flowLibraryButton.setOnClickListener { showFlowLibraryDialog() }

        toolbarBasePaddingTop = toolbar.paddingTop
        toolbarBasePaddingBottom = toolbar.paddingBottom
        toolbarBaseHeight = toolbar.layoutParams.height.takeIf { it > 0 }
            ?: toolbar.minimumHeight.takeIf { it > 0 }
            ?: (56 * resources.displayMetrics.density).roundToInt()
        pagerBasePaddingStart = flowPager.paddingStart
        pagerBasePaddingTop = flowPager.paddingTop
        pagerBasePaddingEnd = flowPager.paddingEnd
        pagerBasePaddingBottom = flowPager.paddingBottom
        flowBarBaseMarginBottom =
            (flowBar.layoutParams as? CoordinatorLayout.LayoutParams)?.bottomMargin ?: 0

        toolbar.navigationIcon = AppCompatResources.getDrawable(this, R.drawable.ic_menu_drawer)
        toolbar.setNavigationOnClickListener { drawerLayout.openDrawer(GravityCompat.START) }
        toolbar.setOnClickListener { scrollActiveFlowToFirstCard() }

        setupToolbarActions()
        flowAdapter = FlowPagerAdapter()
        setupFlowPager()

        drawerRecyclerImages.layoutManager = GridLayoutManager(this, 3)
        imagesAdapter = SelectedImagesAdapter(onDelete = { img ->
            selectedImages.remove(img)
            imagesAdapter.submit(selectedImages)
            refreshAllFlows()
            val backgroundCleared = appBackground == img
            if (backgroundCleared) setAppBackground(null, announce = false, persist = false)
            saveState()
            val message = if (backgroundCleared) {
                getString(R.string.snackbar_removed_image_reset_app_background)
            } else getString(R.string.snackbar_removed_image)
            snackbar(message)
        }, onSelect = { img ->
            setAppBackground(img)
            drawerLayout.closeDrawer(GravityCompat.START)
        })
        drawerRecyclerImages.adapter = imagesAdapter

        drawerExportNotesButton.setOnClickListener {
            val defaultName = buildExportFileName()
            pendingExportFileName = defaultName
            exportNotesLauncher.launch(defaultName)
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        drawerExportStickyNotesButton.setOnClickListener {
            val defaultName = buildStickyNotesExportFileName()
            pendingExportFileName = defaultName
            exportStickyNotesLauncher.launch(defaultName)
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        drawerImportNotesButton.setOnClickListener {
            importNotesLauncher.launch(arrayOf("application/json", "application/octet-stream", "text/plain"))
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        drawerCopyWatchEndpointButton.setOnClickListener {
            val endpoint = buildManualWatchEndpoint()
            if (endpoint == null) {
                snackbar(getString(R.string.snackbar_watch_endpoint_unavailable))
            } else {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as android.content.ClipboardManager
                val clip = ClipData.newPlainText("Timescape watch endpoint", endpoint)
                clipboard.setPrimaryClip(clip)
                snackbar(getString(R.string.snackbar_watch_endpoint_copied))
            }
        }
        drawerToggleWatchSyncButton.setOnClickListener {
            setWatchSyncEnabled(!isWatchSyncEnabled)
        }
        drawerWatchSyncHelpButton.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle(R.string.drawer_watch_sync_help_title)
                .setMessage(getString(R.string.drawer_watch_sync_help_message))
                .setPositiveButton(android.R.string.ok, null)
                .show()
        }
        drawerVideoMuteToggleButton.setOnClickListener {
            setGlobalVideoMuted(!isGlobalVideoMuted, persist = true)
        }

        drawerAddImagesButton.setOnClickListener { launchPicker() }
        drawerClearImagesButton.setOnClickListener {
            if (selectedImages.isEmpty()) {
                snackbar(getString(R.string.snackbar_no_images_to_clear))
            } else {
                selectedImages.clear()
                imagesAdapter.submit(selectedImages)
                refreshAllFlows()
                setAppBackground(null, announce = false, persist = false)
                saveState()
                snackbar(getString(R.string.snackbar_cleared_all_images))
            }
        }
        drawerPickAppBackgroundButton.setOnClickListener { launchAppBackgroundPicker() }
        setupAppBackgroundPresets(header.findViewById(R.id.appBackgroundPresets))
        drawerResetAppBackgroundButton.setOnClickListener {
            setAppBackground(null)
            drawerLayout.closeDrawer(GravityCompat.START)
        }
        drawerPickFontButton.setOnClickListener { launchFontPicker() }
        drawerResetFontButton.setOnClickListener {
            resetCardFont()
            drawerLayout.closeDrawer(GravityCompat.START)
        }

        loadState()
        ensureVideoFlow()
        refreshVideoFlow(showSnackbar = false)
        setGlobalVideoMuted(prefs.getBoolean(KEY_VIDEO_GLOBAL_MUTED, false), persist = false)

        imagesAdapter.submit(selectedImages)
        refreshAllFlows()
        indexExistingImageCardText()
        applyCardFontSizeToAdapters()
        applyCardTypefaceToAdapters()

        applyAppBackground()

        flowAdapter.notifyDataSetChanged()
        val initialIndex = if (flows.isEmpty()) 0 else selectedFlowIndex.coerceIn(0, flows.lastIndex)
        if (flowPager.currentItem != initialIndex) {
            flowMotion.navigateTo(initialIndex, false)
        }
        selectedFlowIndex = initialIndex
        renderFlowChips(initialIndex)
        updateChipSelection(initialIndex)
        updateToolbarSubtitle()

        ViewCompat.setOnApplyWindowInsetsListener(rootLayout) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            header.updatePadding(
                top = drawerBasePaddingTop + systemBars.top,
                bottom = drawerBasePaddingBottom + systemBars.bottom
            )
            toolbar.updateLayoutParams<ViewGroup.LayoutParams> {
                height = toolbarBaseHeight + systemBars.top
            }
            toolbar.updatePadding(
                top = toolbarBasePaddingTop + systemBars.top,
                bottom = toolbarBasePaddingBottom
            )
            flowPager.setPaddingRelative(
                pagerBasePaddingStart,
                pagerBasePaddingTop,
                pagerBasePaddingEnd,
                pagerBasePaddingBottom
            )
            flowBar.updateLayoutParams<CoordinatorLayout.LayoutParams> {
                bottomMargin = flowBarBaseMarginBottom + systemBars.bottom
            }
            insets
        }
        ViewCompat.requestApplyInsets(rootLayout)

        onBackPressedDispatcher.addCallback(this) {
            if (searchMenuItem?.isActionViewExpanded == true) {
                searchMenuItem?.collapseActionView()
                return@addCallback
            }
            if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                drawerLayout.closeDrawer(GravityCompat.START)
                return@addCallback
            }
            val controller = currentController()
            if (controller != null && controller.layoutManager.hasSelection()) {
                controller.recycler.stopScroll()
                controller.layoutManager.clearFocus()
            } else {
                remove()
                onBackPressedDispatcher.onBackPressed()
            }
        }

        handleStickyNoteIntent(intent)
        maybeDispatchStartupStickyNoteNotification()
        restartStickyNoteNotificationSchedule()
        refreshWatchSyncUi()
    }

    override fun onStart() {
        super.onStart()
        samsungSpenRemoteBridge?.connect()
        restartStickyNoteNotificationSchedule()
    }

    override fun onResume() {
        super.onResume()
        isVideoPlaybackForeground = true
        updateVisibleVideoPlayback()
    }

    override fun onPause() {
        isVideoPlaybackForeground = false
        updateVisibleVideoPlayback()
        super.onPause()
    }

    private fun updateVisibleVideoPlayback() {
        flowControllers.values.forEach { it.updateVideoPlaybackVisibility() }
    }

    private fun setupFlowPager() {
        flowPager.adapter = flowAdapter
        flowMotion = FlowPagerMotionController(
            flowPager,
            enabled = { !isTwoFlowPresentationActive() },
            pageReady = { page ->
                val recycler = page.findViewById<RecyclerView>(R.id.recyclerFlowCards)
                FlowPagerMotionController.isPageReady(page) &&
                    flowControllers.values.any { it.recycler === recycler && it.cardsReadyForTransition }
            },
            onRequestChanged = { target -> updateChipSelection(target ?: selectedFlowIndex) }
        )
        flowPager.offscreenPageLimit = 1
        flowPager.clipToPadding = false
        flowPager.clipChildren = false
        (flowPager.getChildAt(0) as? RecyclerView)?.overScrollMode = RecyclerView.OVER_SCROLL_NEVER
        (flowPager.getChildAt(0) as? RecyclerView)?.let(::installTwoFlowSwipeNavigation)
        applyFlowPagerPresentation()
        flowPager.registerOnPageChangeCallback(object : ViewPager2.OnPageChangeCallback() {
            override fun onPageSelected(position: Int) {
                super.onPageSelected(position)
                selectedFlowIndex = position
                prefs.edit().putInt(KEY_SELECTED_FLOW_INDEX, position).apply()
                updateChipSelection(position)
                updateToolbarSubtitle()
                updateShuffleMenuState()
                flowPager.requestTransform()
            }

            override fun onPageScrollStateChanged(state: Int) {
                super.onPageScrollStateChanged(state)
                updateVisibleVideoPlayback()
            }
        })
        cardMovePagerDragController = CardMovePagerDragController(
            flowPager,
            currentIndex = { selectedFlowIndex },
            flowCount = { flows.size },
            requestedTarget = { flowMotion.requestedTarget },
            navigate = { flowMotion.navigateTo(it) },
            onDrop = { event, targetIndex ->
                val moveData = event.localState as? CardMoveDragData
                val target = flows.getOrNull(targetIndex)
                if (moveData == null || target == null) false
                else {
                    moveCardToFlow(moveData.cardId, moveData.sourceFlowId, target.id)
                    true
                }
            }
        )
    }

    private fun installTwoFlowSwipeNavigation(touchSurface: RecyclerView) {
        val touchSlop = ViewConfiguration.get(this).scaledTouchSlop
        touchSurface.addOnItemTouchListener(object : RecyclerView.SimpleOnItemTouchListener() {
            private var downX = 0f
            private var downY = 0f
            private var handlingHorizontalSwipe = false
            private var canNavigateFlows = true

            override fun onInterceptTouchEvent(rv: RecyclerView, event: MotionEvent): Boolean {
                if (!isTwoFlowPresentationActive()) return false
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        downX = event.x
                        downY = event.y
                        handlingHorizontalSwipe = false
                        canNavigateFlows = (rv.layoutManager as? RightRailFlowLayoutManager)
                            ?.hasCardUnder(event.x, event.y) != true
                    }
                    MotionEvent.ACTION_MOVE -> {
                        if (!canNavigateFlows) return false
                        val dx = event.x - downX
                        val dy = event.y - downY
                        if (kotlin.math.abs(dx) > touchSlop && kotlin.math.abs(dx) > kotlin.math.abs(dy)) {
                            handlingHorizontalSwipe = true
                            return true
                        }
                    }
                    MotionEvent.ACTION_CANCEL, MotionEvent.ACTION_UP -> handlingHorizontalSwipe = false
                }
                return false
            }

            override fun onTouchEvent(rv: RecyclerView, event: MotionEvent) {
                if (!handlingHorizontalSwipe) return
                when (event.actionMasked) {
                    MotionEvent.ACTION_UP -> {
                        val dx = event.x - downX
                        navigateTwoFlowSwipe(dx)
                        handlingHorizontalSwipe = false
                    }
                    MotionEvent.ACTION_CANCEL -> handlingHorizontalSwipe = false
                }
            }
        })
    }

    private fun isTwoFlowPresentationActive(): Boolean =
        isTwoFlowLandscapeEnabled &&
            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE

    private fun navigateTwoFlowSwipe(horizontalDistance: Float) {
        if (flows.isEmpty() || horizontalDistance == 0f) return
        val current = selectedFlowIndex.coerceIn(0, flows.lastIndex)
        val target = twoFlowSwipeTarget(current, flows.size, horizontalDistance)
        if (target == current) return
        captureVisibleFlowStates()
        selectedFlowIndex = target
        prefs.edit().putInt(KEY_SELECTED_FLOW_INDEX, target).apply()
        updateChipSelection(target)
        updateToolbarSubtitle()
        updateShuffleMenuState()
        flowMotion.navigateTo(target)
        showFlowLabelsWidgetTemporarily()
    }

    private fun activateFlowPane(targetIndex: Int) {
        if (flows.isEmpty()) return
        val target = targetIndex.coerceIn(0, flows.lastIndex)
        if (target == selectedFlowIndex) return
        captureVisibleFlowStates()
        // Pane activation only changes which visible flow owns actions. It must not page/swipe.
        selectedFlowIndex = target
        prefs.edit().putInt(KEY_SELECTED_FLOW_INDEX, target).apply()
        updateChipSelection(target)
        updateToolbarSubtitle()
        updateShuffleMenuState()
        flowPager.requestTransform()
        showFlowLabelsWidgetTemporarily()
    }

    private fun applyFlowPagerPresentation() {
        if (!::flowPager.isInitialized) return
        val showTwoFlows = isTwoFlowPresentationActive()
        flowPager.isUserInputEnabled = !showTwoFlows
        if (showTwoFlows) {
            flowPager.offscreenPageLimit = 1
            flowPager.setPageTransformer { page, position ->
                FlowWindPageTransformer.resetPage(page)
                page.pivotX = 0f
                page.pivotY = page.height / 2f
                page.scaleX = 1f
                page.scaleY = 1f
                val showPreviousOnRight = position < -0.5f &&
                    flowPager.currentItem == flows.lastIndex
                page.translationX = if (showPreviousOnRight) {
                    -position * page.width * 1.5f
                } else {
                    -position * page.width / 2f
                }
                val pagerRecycler = flowPager.getChildAt(0) as? RecyclerView
                val pageIndex = pagerRecycler?.getChildAdapterPosition(page)
                    ?: RecyclerView.NO_POSITION
                val isActivePane = pageIndex == selectedFlowIndex
                // Keep both panes visually identical; the Preview badge alone marks inactivity.
                page.alpha = 1f
                val paneWidth = (page.width / 2).coerceAtLeast(1)
                page.findViewById<RecyclerView>(R.id.recyclerFlowCards)?.let { recycler ->
                    setFlowPaneWidth(recycler, paneWidth)
                    setFlowPaneTopPadding(recycler, toolbar.height.coerceAtLeast(0))
                }
                page.findViewById<View>(R.id.inactiveFlowOverlay)?.let { overlay ->
                    setFlowPaneWidth(overlay, paneWidth)
                    overlay.isVisible = !isActivePane
                }
            }
        } else {
            val wind = FlowWindPageTransformer()
            flowPager.setPageTransformer { page, position ->
                page.pivotX = page.width / 2f
                page.pivotY = page.height / 2f
                page.findViewById<RecyclerView>(R.id.recyclerFlowCards)?.let {
                    setFlowPaneWidth(it, ViewGroup.LayoutParams.MATCH_PARENT)
                    setFlowPaneTopPadding(it, 0)
                }
                page.findViewById<View>(R.id.inactiveFlowOverlay)?.let { overlay ->
                    setFlowPaneWidth(overlay, ViewGroup.LayoutParams.MATCH_PARENT)
                    overlay.isVisible = false
                }
                wind.transformPage(page, position)
            }
        }
        flowPager.requestTransform()
        updateVisibleVideoPlayback()
    }

    private fun setFlowPaneWidth(view: View, width: Int) {
        val params = view.layoutParams
        if (params.width == width) return
        params.width = width
        view.layoutParams = params
    }

    private fun setFlowPaneTopPadding(recycler: RecyclerView, top: Int) {
        if (recycler.paddingTop == top) return
        recycler.updatePadding(top = top)
    }

    private fun setTwoFlowLandscapeEnabled(enabled: Boolean) {
        isTwoFlowLandscapeEnabled = enabled
        prefs.edit().putBoolean(KEY_TWO_FLOW_LANDSCAPE_ENABLED, enabled).apply()
        snackbar(
            getString(
                if (enabled) R.string.snackbar_two_flow_landscape_enabled
                else R.string.snackbar_two_flow_landscape_disabled
            )
        )
        // Flow layout managers calculate card geometry from their viewport at construction time.
        // Recreate so both panes receive half-width geometry instead of clipping full-screen cards.
        toolbar.post { recreate() }
    }

    private fun updateTwoFlowLandscapeMenuState() {
        if (!::toolbar.isInitialized) return
        toolbar.menu.findItem(R.id.action_two_flow_landscape)?.let { item ->
            item.isVisible = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
            item.isChecked = isTwoFlowLandscapeEnabled
        }
    }

    private fun setupToolbarActions() {
        toolbar.menu.clear()
        menuInflater.inflate(R.menu.menu_main, toolbar.menu)
        setupSearchAction(toolbar.menu.findItem(R.id.action_search_cards))
        updateShuffleMenuState()
        updateTwoFlowLandscapeMenuState()
        toolbar.setOnMenuItemClickListener { mi ->
            when (mi.itemId) {
                R.id.action_shuffle_cards -> { toggleShuffleCards(); true }
                R.id.action_export_flow -> { launchExportCurrentFlow(); true }
                R.id.action_two_flow_landscape -> {
                    setTwoFlowLandscapeEnabled(!isTwoFlowLandscapeEnabled)
                    true
                }
                R.id.action_add_card -> {
                    if (currentFlow()?.id == VIDEO_FLOW_ID) {
                        snackbar(getString(R.string.snackbar_video_folder_missing))
                    } else showAddCardDialog()
                    true
                }
                R.id.action_import_text_cards -> {
                    if (currentFlow()?.id == VIDEO_FLOW_ID) {
                        snackbar(getString(R.string.snackbar_video_folder_missing))
                    } else showImportTextCardsDialog()
                    true
                }
                R.id.action_add_image_card -> {
                    if (currentFlow()?.id == VIDEO_FLOW_ID) {
                        snackbar(getString(R.string.snackbar_video_folder_missing))
                    } else showAddImageCardDialog()
                    true
                }
                R.id.action_add_pdf_card -> {
                    if (currentFlow()?.id == VIDEO_FLOW_ID) {
                        snackbar(getString(R.string.snackbar_video_folder_missing))
                    } else showAddPdfCardDialog()
                    true
                }
                R.id.action_add_handwriting -> {
                    if (currentFlow()?.id == VIDEO_FLOW_ID) {
                        snackbar(getString(R.string.snackbar_video_folder_missing))
                    } else showAddHandwritingDialog()
                    true
                }
                R.id.action_add_flow -> { showAddFlowDialog(); true }
                R.id.action_pick_video_folder -> { pickVideoFolder.launch(null); true }
                R.id.action_refresh_video_folder -> { refreshVideoFlow(showSnackbar = true); true }
                R.id.action_toggle_video_mute -> {
                    setGlobalVideoMuted(!isGlobalVideoMuted, persist = true)
                    updateShuffleMenuState()
                    true
                }
                else -> false
            }
        }
    }

    private fun setupSearchAction(searchItem: MenuItem?) {
        searchMenuItem = searchItem
        val view = searchItem?.actionView as? SearchView ?: run {
            searchView = null
            return
        }
        searchView = view
        view.maxWidth = resources.displayMetrics.widthPixels
            view.queryHint = getString(R.string.search_cards_hint)
            view.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS
            view.imeOptions = EditorInfo.IME_ACTION_SEARCH
            view.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    setFlowSearchQuery(query.orEmpty(), restoreStateWhenCleared = true)
                    view.clearFocus()
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    val value = newText.orEmpty()
                    if (value == flowSearchQueryText) return true
                    setFlowSearchQuery(value, restoreStateWhenCleared = true)
                    return true
                }
            })
        searchItem.setOnActionExpandListener(object : MenuItem.OnActionExpandListener {
            override fun onMenuItemActionExpand(item: MenuItem): Boolean {
                beginFlowSearch()
                view.setQuery(flowSearchQueryText, false)
                view.post {
                    view.requestFocus()
                    expandSearchViewToToolbarWidth(view)
                    setToolbarItemsHiddenForSearch(true)
                }
                return true
            }

            override fun onMenuItemActionCollapse(item: MenuItem): Boolean {
                view.clearFocus()
                flowSearchQueryText = ""
                flowSearchQueryNormalized = ""
                syncFlowSearchInput("")
                restoreFlowSearchReturnState()
                flowSearchReturnState = null
                setToolbarItemsHiddenForSearch(false)
                return true
            }
        })

        if (flowSearchQueryText.isNotEmpty()) {
            searchItem.expandActionView()
            view.setQuery(flowSearchQueryText, false)
            view.clearFocus()
        } else {
            view.setQuery("", false)
        }
    }

    private fun setFlowSearchQuery(
        rawQuery: String,
        restoreStateWhenCleared: Boolean
    ) {
        val normalized = rawQuery.trim()
        val rawChanged = rawQuery != flowSearchQueryText
        val normalizedChanged = normalized != flowSearchQueryNormalized
        if (!rawChanged && !normalizedChanged) {
            syncFlowSearchInput(rawQuery)
            return
        }
        if (normalized.isNotEmpty()) beginFlowSearch()
        flowSearchQueryText = rawQuery
        flowSearchQueryNormalized = normalized
        syncFlowSearchInput(rawQuery)
        updateFlowSearchResults(restoreStateWhenCleared)
    }

    private fun syncFlowSearchInput(rawQuery: String) {
        if (isUpdatingFlowSearchInput) return
        isUpdatingFlowSearchInput = true
        searchView?.let { view ->
            if (view.query.toString() != rawQuery) view.setQuery(rawQuery, false)
        }
        isUpdatingFlowSearchInput = false
    }

    private fun syncGlobalSearchInput(rawQuery: String) {
        if (isUpdatingGlobalSearchInput) return
        isUpdatingGlobalSearchInput = true
        searchResultsSearchView?.let { view ->
            if (view.query.toString() != rawQuery) view.setQuery(rawQuery, false)
        }
        isUpdatingGlobalSearchInput = false
    }

    private fun setGlobalSearchQuery(rawQuery: String) {
        val normalized = rawQuery.trim()
        val rawChanged = rawQuery != globalSearchQueryText
        val normalizedChanged = normalized != globalSearchQueryNormalized
        if (!rawChanged && !normalizedChanged) return
        globalSearchQueryText = rawQuery
        globalSearchQueryNormalized = normalized
        syncGlobalSearchInput(rawQuery)
        refreshSearchResultsOverlay()
    }

    private fun clearGlobalSearchState() {
        setGlobalSearchQuery("")
        searchResultEntries = emptyList()
    }

    private fun beginFlowSearch() {
        if (flowSearchReturnState != null) return
        val flow = currentFlow() ?: return
        captureVisibleFlowStates()
        flowSearchReturnState = FlowSearchReturnState.capture(flows, flow.id)
    }

    private fun restoreFlowSearchReturnState() {
        val state = flowSearchReturnState ?: return
        flows.forEachIndexed { index, flow ->
            val position = state.positionFor(flow) ?: CardFlowPosition(
                flow.lastViewedCardId, flow.lastViewedCardIndex, flow.lastViewedCardFocused
            ).resolved(flow.cards)
            position.restoreTo(flow, flow.cards)
            val controller = flowControllers[flow.id]
            if (controller != null) {
                controller.updateDisplayedCards(
                    flow, "", shouldRestoreState = true, shouldScrollToTop = false,
                    positionToRestore = position
                )
            } else {
                flowAdapter.notifyItemChanged(index)
            }
        }
        val returnIndex = flows.indexOfFirst { it.id == state.flowId }
        if (returnIndex >= 0) flowMotion.navigateTo(returnIndex, false)
    }

    private fun updateFlowSearchResults(restoreStateWhenCleared: Boolean) {
        val normalized = flowSearchQueryNormalized
        if (normalized.isEmpty() && restoreStateWhenCleared && flowSearchReturnState != null) {
            restoreFlowSearchReturnState()
            return
        }
        val flow = currentFlow() ?: return
        val controller = flowControllers[flow.id]
        val shouldRestoreState = normalized.isEmpty() && restoreStateWhenCleared
        val shouldScrollToTop = normalized.isNotEmpty()
        if (controller != null) {
            controller.updateDisplayedCards(
                flow = flow,
                query = normalized,
                shouldRestoreState = shouldRestoreState,
                shouldScrollToTop = shouldScrollToTop
            )
        } else {
            val index = flows.indexOfFirst { it.id == flow.id }
            if (index >= 0) flowAdapter.notifyItemChanged(index)
        }
    }

    private fun refreshSearchResultsOverlay() {
        val normalized = globalSearchQueryNormalized
        if (searchResultsDialog?.isShowing == true) {
            bindSearchResultsToDialog(normalized)
        }
    }

    private fun showGlobalSearchDialog(focusSearchInput: Boolean) {
        val normalized = globalSearchQueryNormalized
        val dialog = ensureSearchResultsDialog()
        bindSearchResultsToDialog(normalized)
        if (!dialog.isShowing) dialog.show()
        if (focusSearchInput) {
            searchResultsSearchView?.apply {
                requestFocus()
                isIconified = false
            }
        }
    }

    private fun ensureSearchResultsDialog(): Dialog {
        val existing = searchResultsDialog
        if (existing != null) return existing
        val dialog = Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen)
        dialog.window?.setBackgroundDrawable(
            ColorDrawable(ContextCompat.getColor(this, R.color.white))
        )
        val content = layoutInflater.inflate(R.layout.dialog_search_results, null)
        dialog.setContentView(content)
        val toolbar = content.findViewById<MaterialToolbar>(R.id.searchResultsToolbar)
        toolbar.setNavigationIcon(android.R.drawable.ic_menu_close_clear_cancel)
        toolbar.setNavigationOnClickListener { dialog.dismiss() }
        searchResultsSearchView = content.findViewById(R.id.searchResultsInput)
        searchResultsSummary = content.findViewById(R.id.searchResultsSummary)
        searchResultsEmpty = content.findViewById(R.id.searchResultsEmpty)
        val recycler = content.findViewById<RecyclerView>(R.id.searchResultsRecycler)
        searchResultsRecycler = recycler
        val layoutManager = createLayoutManager()
        recycler.layoutManager = layoutManager
        recycler.setHasFixedSize(true)
        searchResultsLayoutManager = layoutManager
        val adapter = CardsAdapter(
            cardTint,
            onItemClick = { index -> handleSearchResultTap(index) },
            onItemDoubleClick = { card, _ -> handleSearchResultCardOpen(card) },
            onItemLongPress = { _, _ -> false },
            onStickyNotesClick = { card -> showSearchResultStickyNotes(card) },
            onTitleSpeakClick = { card -> speakCardTitle(card) }
        )
        adapter.setBodyTextSize(cardFontSizeSp)
        adapter.setBodyTypeface(cardTypeface)
        recycler.adapter = adapter
        searchResultsAdapter = adapter
        searchResultsSearchView?.apply {
            setIconifiedByDefault(false)
            isIconified = false
            queryHint = getString(R.string.drawer_global_search_hint)
            setOnQueryTextListener(object : SearchView.OnQueryTextListener {
                override fun onQueryTextSubmit(query: String?): Boolean {
                    setGlobalSearchQuery(query.orEmpty())
                    bindSearchResultsToDialog(globalSearchQueryNormalized)
                    clearFocus()
                    return true
                }

                override fun onQueryTextChange(newText: String?): Boolean {
                    val value = newText.orEmpty()
                    if (value == globalSearchQueryText) return true
                    setGlobalSearchQuery(value)
                    return true
                }
            })
            setQuery(globalSearchQueryText, false)
        }
        dialog.setOnDismissListener {
            clearGlobalSearchState()
            searchResultsDialog = null
            searchResultsAdapter = null
            searchResultsLayoutManager = null
            searchResultsRecycler = null
            searchResultsSummary = null
            searchResultsEmpty = null
            searchResultsSearchView = null
            searchResultEntries = emptyList()
        }
        searchResultsDialog = dialog
        return dialog
    }

    private fun dismissSearchResultsDialog() {
        searchResultsDialog?.dismiss()
    }

    private fun bindSearchResultsToDialog(query: String) {
        if (query.isBlank()) {
            searchResultEntries = emptyList()
            searchResultsSummary?.text = getString(R.string.drawer_global_search_hint)
            searchResultsEmpty?.apply {
                isVisible = true
                text = getString(R.string.search_results_empty_prompt)
            }
            searchResultsRecycler?.isVisible = false
            searchResultsAdapter?.submitList(emptyList())
            return
        }
        val entries = buildSearchResultEntries(query)
        searchResultEntries = entries
        val flowCount = entries.map { it.flowId }.toSet().size
        searchResultsSummary?.text = getString(
            R.string.search_results_summary,
            entries.size,
            flowCount,
            query
        )
        val hasResults = entries.isNotEmpty()
        searchResultsEmpty?.apply {
            isVisible = !hasResults
            text = getString(R.string.search_results_empty, query)
        }
        searchResultsRecycler?.isVisible = hasResults
        if (hasResults) {
            searchResultsLayoutManager?.clearFocus(immediate = true)
            searchResultsLayoutManager?.restoreState(0, false)
        }
        searchResultsAdapter?.submitList(entries.map { it.card })
    }

    private fun buildSearchResultEntries(query: String): List<SearchResultEntry> {
        if (query.isBlank()) return emptyList()
        return flows.flatMap { flow ->
            filterCardsForSearch(flow.cards, query).map { card ->
                SearchResultEntry(card, flow.id, flow.name)
            }
        }
    }

    private fun handleSearchResultTap(index: Int) {
        val entry = searchResultEntries.getOrNull(index) ?: return
        openCardFromSearch(entry.flowId, entry.card.id)
    }

    private fun handleSearchResultCardOpen(card: CardItem) {
        val entry = searchResultEntries.firstOrNull { it.card.id == card.id } ?: return
        openCardFromSearch(entry.flowId, card.id)
    }

    private fun showSearchResultStickyNotes(card: CardItem) {
        val entry = searchResultEntries.firstOrNull { it.card.id == card.id } ?: return
        val flow = flows.firstOrNull { it.id == entry.flowId } ?: return
        val target = flow.cards.firstOrNull { it.id == card.id } ?: return
        showStickyNotesDialog(flow, target)
    }

    private fun openCardFromSearch(flowId: Long, cardId: Long) {
        val flowIndex = flows.indexOfFirst { it.id == flowId }
        if (flowIndex < 0) return
        val flow = flows.getOrNull(flowIndex) ?: return
        val cardIndex = flow.cards.indexOfFirst { it.id == cardId }
        if (cardIndex < 0) return
        flow.lastViewedCardIndex = cardIndex
        flow.lastViewedCardId = cardId
        flow.lastViewedCardFocused = true
        flowMotion.navigateTo(flowIndex, false)
        val controller = flowControllers[flowId]
        if (controller != null) {
            controller.updateDisplayedCards(
                flow = flow,
                query = flowSearchQueryNormalized,
                shouldRestoreState = true,
                shouldScrollToTop = false
            )
            controller.restoreState(flow)
        } else {
            flowAdapter.notifyItemChanged(flowIndex)
        }
        flowPager.post {
            flowControllers[flowId]?.restoreState(flow)
        }
        searchResultsDialog?.dismiss()
    }

    private fun handleStickyNoteIntent(intent: Intent?) {
        if (intent == null) return
        val flowId = intent.getLongExtra(EXTRA_TARGET_FLOW_ID, Long.MIN_VALUE)
        val cardId = intent.getLongExtra(EXTRA_TARGET_CARD_ID, Long.MIN_VALUE)
        val noteId = intent.getLongExtra(EXTRA_TARGET_STICKY_NOTE_ID, Long.MIN_VALUE)
        val showBack = intent.getBooleanExtra(EXTRA_TARGET_STICKY_NOTE_SHOW_BACK, false)
        if (flowId == Long.MIN_VALUE || cardId == Long.MIN_VALUE || noteId == Long.MIN_VALUE) return
        intent.removeExtra(EXTRA_TARGET_FLOW_ID)
        intent.removeExtra(EXTRA_TARGET_CARD_ID)
        intent.removeExtra(EXTRA_TARGET_STICKY_NOTE_ID)
        intent.removeExtra(EXTRA_TARGET_STICKY_NOTE_SHOW_BACK)
        openCardFromNotification(flowId, cardId, noteId, showBack)
    }

    private fun openCardFromNotification(
        flowId: Long,
        cardId: Long,
        noteId: Long,
        showBack: Boolean
    ) {
        val flowIndex = flows.indexOfFirst { it.id == flowId }
        if (flowIndex < 0) return
        val flow = flows.getOrNull(flowIndex) ?: return
        val cardIndex = flow.cards.indexOfFirst { it.id == cardId }
        if (cardIndex < 0) return
        flow.lastViewedCardIndex = cardIndex
        flow.lastViewedCardId = cardId
        flow.lastViewedCardFocused = true
        flowMotion.navigateTo(flowIndex, false)
        val controller = flowControllers[flowId]
        if (controller != null) {
            controller.updateDisplayedCards(
                flow = flow,
                query = flowSearchQueryNormalized,
                shouldRestoreState = true,
                shouldScrollToTop = false
            )
            controller.restoreState(flow)
        } else {
            flowAdapter.notifyItemChanged(flowIndex)
        }
        flowPager.post {
            val targetFlow = flows.getOrNull(flowIndex) ?: return@post
            val targetCard = targetFlow.cards.firstOrNull { it.id == cardId } ?: return@post
            showStickyNotesDialog(
                targetFlow,
                targetCard,
                focusedNoteId = noteId,
                showBackOfFocused = showBack
            )
        }
    }

    private fun updateToolbarSubtitle() {
        val flow = currentFlow()
        toolbar.title = flow?.name ?: getString(R.string.app_name)
        if (flow?.id == VIDEO_FLOW_ID) {
            val source = prefs.getString(KEY_VIDEO_SOURCE_URI, null)
            val folder = source?.let { Uri.parse(it).lastPathSegment?.substringAfterLast(':') } ?: ""
            toolbar.subtitle = folder
        } else {
            toolbar.subtitle = ""
        }
    }

    private fun expandSearchViewToToolbarWidth(view: SearchView) {
        val displayWidth = resources.displayMetrics.widthPixels
        val toolbarWidth = toolbar.width.takeIf { it > 0 } ?: displayWidth
        val insetStart = toolbar.contentInsetStartWithNavigation
        val insetEnd = toolbar.contentInsetEndWithActions
        val paddingStart = toolbar.paddingStart
        val paddingEnd = toolbar.paddingEnd
        val availableWidth = (toolbarWidth - insetStart - insetEnd - paddingStart - paddingEnd)
            .coerceAtLeast(0)
        val targetWidth = availableWidth.takeIf { it > 0 } ?: displayWidth
        view.maxWidth = targetWidth
        val layoutParams = (view.layoutParams as? Toolbar.LayoutParams)
            ?: Toolbar.LayoutParams(targetWidth, Toolbar.LayoutParams.WRAP_CONTENT)
        layoutParams.width = targetWidth
        view.layoutParams = layoutParams
        view.requestLayout()
    }

    private fun setToolbarItemsHiddenForSearch(hidden: Boolean) {
        val menu = toolbar.menu
        if (hidden) {
            menuVisibilityCacheDuringSearch.clear()
            for (i in 0 until menu.size()) {
                val item = menu.getItem(i)
                if (item.itemId == R.id.action_search_cards) continue
                menuVisibilityCacheDuringSearch[item.itemId] = item.isVisible
                item.isVisible = false
            }
        } else {
            for ((id, wasVisible) in menuVisibilityCacheDuringSearch) {
                val item = menu.findItem(id) ?: continue
                item.isVisible = wasVisible
            }
            menuVisibilityCacheDuringSearch.clear()
            updateShuffleMenuState()
        }
    }

    private fun updateShuffleMenuState() {
        val menu = toolbar.menu
        val menuItem = menu.findItem(R.id.action_shuffle_cards) ?: return
        val flow = currentFlow()
        val isVideoFlow = flow?.id == VIDEO_FLOW_ID
        menu.findItem(R.id.action_pick_video_folder)?.isVisible = isVideoFlow
        menu.findItem(R.id.action_refresh_video_folder)?.isVisible = isVideoFlow
        menu.findItem(R.id.action_toggle_video_mute)?.let { muteItem ->
            muteItem.isVisible = isVideoFlow
            muteItem.title = getString(if (isGlobalVideoMuted) R.string.video_unmute else R.string.video_mute)
            muteItem.icon = AppCompatResources.getDrawable(
                this,
                if (isGlobalVideoMuted) android.R.drawable.ic_lock_silent_mode
                else android.R.drawable.ic_lock_silent_mode_off
            )
        }
        val isShuffled = flow?.let { flowShuffleStates.containsKey(it.id) } == true
        menuItem.isCheckable = true
        menuItem.isChecked = isShuffled
        menuItem.title = getString(
            if (isShuffled) R.string.menu_unshuffle_cards else R.string.menu_shuffle_cards
        )
    }

    private fun setGlobalVideoMuted(muted: Boolean, persist: Boolean) {
        isGlobalVideoMuted = muted
        if (::drawerVideoMuteToggleButton.isInitialized) {
            drawerVideoMuteToggleButton.text = if (muted) {
                getString(R.string.drawer_video_unmute)
            } else {
                getString(R.string.drawer_video_mute)
            }
        }
        flowControllers.values.forEach { controller ->
            controller.adapter.setGlobalVideoMuted(muted)
        }
        if (persist) {
            prefs.edit().putBoolean(KEY_VIDEO_GLOBAL_MUTED, muted).apply()
        }
        if (::toolbar.isInitialized) {
            updateShuffleMenuState()
        }
    }

    private fun updateChipSelection(position: Int) {
        for (i in 0 until flowChipGroup.childCount) {
            val chip = flowChipGroup.getChildAt(i) as? Chip ?: continue
            chip.isChecked = i == position
        }
        centerSelectedChip(position)
    }

    private fun handleFlowChipTap(flowId: Long, index: Int) {
        val now = SystemClock.elapsedRealtime()
        val isDoubleTap = lastFlowChipTapId == flowId &&
            now - lastFlowChipTapTime <= FLOW_OPTIONS_DOUBLE_TAP_WINDOW_MS
        lastFlowChipTapId = flowId
        lastFlowChipTapTime = now
        if (isDoubleTap) {
            val targetIndex = flows.indexOfFirst { it.id == flowId }
            if (targetIndex >= 0) showFlowActionsDialog(targetIndex)
        } else {
            flowMotion.navigateTo(index)
        }
    }

    private fun renderFlowChips(selectedIndex: Int = selectedFlowIndex) {
        flowChipDragController.cancel()
        cardMovePagerDragController.cancel()
        val safeIndex = selectedIndex.coerceIn(0, max(0, flows.lastIndex))
        flowChipGroup.removeAllViews()
        val dragListener = View.OnDragListener { view, event ->
            val targetChip = view as? Chip ?: return@OnDragListener false
            val targetId = targetChip.tag as? Long ?: return@OnDragListener false
            val label = event.clipDescription?.label?.toString()
            val isCardMove = label == CARD_MOVE_DRAG_LABEL
            if (!isCardMove) return@OnDragListener false
            val moveData = event.localState as? CardMoveDragData ?: return@OnDragListener false
            val isSelf = moveData.sourceFlowId == targetId
            when (event.action) {
                DragEvent.ACTION_DRAG_STARTED -> !isSelf
                DragEvent.ACTION_DRAG_ENTERED -> {
                    beginFlowLabelsWidgetInteraction()
                    if (!isSelf) {
                        targetChip.animate().scaleX(1.08f).scaleY(1.08f).setDuration(80).start()
                    }
                    true
                }
                DragEvent.ACTION_DRAG_EXITED -> {
                    targetChip.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                    true
                }
                DragEvent.ACTION_DROP -> {
                    targetChip.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
                    if (!isSelf) {
                        moveCardToFlow(moveData.cardId, moveData.sourceFlowId, targetId)
                    }
                    true
                }
                DragEvent.ACTION_DRAG_ENDED -> {
                    endFlowLabelsWidgetInteraction()
                    resetFlowChipDragState()
                    true
                }
                else -> false
            }
        }
        flows.forEachIndexed { index, flow ->
            val chip = flowChipGroup.createChip(flow.id, flow.name, index == safeIndex).apply {
                flowChipDragController.bind(this, flow.id) {
                    val position = flows.indexOfFirst { it.id == flow.id }
                    if (position >= 0) {
                        handleFlowChipTap(flow.id, position)
                    }
                }
                setOnDragListener(dragListener)
            }
            flowChipGroup.addView(chip)
        }
        updateFlowBarVisibility()
        centerSelectedChip(safeIndex)
    }

    private fun updateFlowBarVisibility() {
        val persistent = resources.configuration.smallestScreenWidthDp >= 600
        flowBar.isVisible = flows.size > 1 && (persistent || isFlowLabelsTemporarilyVisible)
        flowBar.setEmphasized(isFlowLabelsTemporarilyVisible || isFlowLabelsWidgetInteractionActive)
    }

    private fun showFlowLabelsWidgetTemporarily() {
        if (flows.size <= 1) return
        isFlowLabelsTemporarilyVisible = true
        updateFlowBarVisibility()
        flowBar.removeCallbacks(hideFlowLabelsRunnable)
        flowBar.postDelayed(hideFlowLabelsRunnable, FLOW_LABELS_VISIBLE_DURATION_MS)
    }

    private fun beginFlowLabelsWidgetInteraction() {
        if (!isFlowLabelsWidgetInteractionActive) {
            flowLabelsInteractionStartedAtMs = SystemClock.elapsedRealtime()
        }
        isFlowLabelsWidgetInteractionActive = true
        flowBar.removeCallbacks(hideFlowLabelsRunnable)
        updateFlowBarVisibility()
    }

    private fun endFlowLabelsWidgetInteraction() {
        isFlowLabelsWidgetInteractionActive = false
        flowLabelsInteractionStartedAtMs = 0L
        updateFlowBarVisibility()
        if (isFlowLabelsTemporarilyVisible) {
            flowBar.removeCallbacks(hideFlowLabelsRunnable)
            flowBar.postDelayed(hideFlowLabelsRunnable, FLOW_LABELS_VISIBLE_DURATION_MS)
        }
    }

    private fun hideFlowLabelsWidget() {
        flowBar.removeCallbacks(hideFlowLabelsRunnable)
        isFlowLabelsWidgetInteractionActive = false
        flowLabelsInteractionStartedAtMs = 0L
        if (!isFlowLabelsTemporarilyVisible) return
        isFlowLabelsTemporarilyVisible = false
        updateFlowBarVisibility()
    }

    private fun resetFlowChipDragState() {
        for (i in 0 until flowChipGroup.childCount) {
            val chip = flowChipGroup.getChildAt(i) as? Chip ?: continue
            chip.animate().scaleX(1f).scaleY(1f).setDuration(80).start()
            chip.alpha = 1f
        }
    }

    private fun moveFlowToIndex(sourceFlowId: Long, targetIndex: Int) {
        val sourceIndex = flows.indexOfFirst { it.id == sourceFlowId }
        if (sourceIndex < 0) {
            snackbar(getString(R.string.flow_drag_target_unavailable))
            return
        }
        val clampedTargetIndex = targetIndex.coerceIn(0, flows.size)
        val adjustedTargetIndex = if (sourceIndex < clampedTargetIndex) {
            clampedTargetIndex - 1
        } else {
            clampedTargetIndex
        }.coerceIn(0, flows.lastIndex)
        if (sourceIndex == adjustedTargetIndex) return

        val selectedId = currentFlow()?.id
        val sourceFlow = flows.removeAt(sourceIndex)
        flows.add(adjustedTargetIndex, sourceFlow)
        flowAdapter.notifyItemMoved(sourceIndex, adjustedTargetIndex)

        selectedFlowIndex = flows.indexOfFirst { it.id == selectedId }.coerceAtLeast(0)
        renderFlowChips(selectedFlowIndex)
        flowMotion.navigateTo(selectedFlowIndex, false)
        updateToolbarSubtitle()
        updateShuffleMenuState()
        saveState()
    }

    private fun startCardMoveDrag(cardView: View, flow: CardFlow, card: CardItem): Boolean {
        if (flows.size <= 1) {
            snackbar(getString(R.string.snackbar_need_another_flow_to_move_card))
            return false
        }
        val dragData = ClipData.newPlainText(CARD_MOVE_DRAG_LABEL, card.id.toString())
        val payload = CardMoveDragData(flow.id, card.id)
        val shadow = View.DragShadowBuilder(cardView)
        val started = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            cardView.startDragAndDrop(dragData, shadow, payload, View.DRAG_FLAG_OPAQUE)
        } else {
            @Suppress("DEPRECATION")
            cardView.startDrag(dragData, shadow, payload, 0)
        }
        if (started) {
            cardView.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            cardView.animate().alpha(0.65f).scaleX(0.98f).scaleY(0.98f).setDuration(120).start()
        }
        cardView.setOnDragListener { view, event ->
            if (event.action == DragEvent.ACTION_DRAG_ENDED) {
                view.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(120).start()
            }
            false
        }
        return started
    }

    private fun confirmMergeFlows(sourceId: Long, targetId: Long) {
        val sourceIndex = flows.indexOfFirst { it.id == sourceId }
        val targetIndex = flows.indexOfFirst { it.id == targetId }
        if (sourceIndex < 0 || targetIndex < 0) {
            snackbar(getString(R.string.flow_drag_target_unavailable))
            return
        }
        if (sourceIndex == targetIndex) return
        val source = flows[sourceIndex]
        val target = flows[targetIndex]
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_merge_flows_title, source.name, target.name))
            .setMessage(getString(R.string.dialog_merge_flows_message, source.name, target.name))
            .setPositiveButton(R.string.dialog_merge) { _, _ ->
                val currentSource = flows.indexOfFirst { it.id == sourceId }
                val currentTarget = flows.indexOfFirst { it.id == targetId }
                if (currentSource < 0 || currentTarget < 0) {
                    snackbar(getString(R.string.flow_drag_target_unavailable))
                } else {
                    mergeFlows(currentSource, currentTarget)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun mergeFlows(sourceIndex: Int, targetIndex: Int) {
        if (sourceIndex !in flows.indices || targetIndex !in flows.indices || sourceIndex == targetIndex) return
        val sourceFlow = flows[sourceIndex]
        val targetFlow = flows[targetIndex]
        val sourceId = sourceFlow.id
        val targetId = targetFlow.id
        if (sourceId == targetId) return
        val cardsToMove = sourceFlow.cards.toList()
        targetFlow.cards.addAll(cardsToMove)
        targetFlow.cards.apply {
            val promotedCards = collectedCardsFirst(this)
            clear()
            addAll(promotedCards)
        }
        applyCardBackgrounds(targetFlow)
        flowShuffleStates.remove(sourceId)
        flowShuffleStates.remove(targetId)
        flowControllers.remove(sourceId)?.dispose()
        flows.removeAt(sourceIndex)
        updateFlowBarVisibility()
        flowAdapter.notifyItemRemoved(sourceIndex)
        val newTargetIndex = flows.indexOfFirst { it.id == targetId }.coerceAtLeast(0)
        flowAdapter.notifyItemChanged(newTargetIndex)
        refreshFlow(targetFlow)
        selectedFlowIndex = newTargetIndex
        renderFlowChips(newTargetIndex)
        flowMotion.navigateTo(newTargetIndex, false)
        updateToolbarSubtitle()
        updateShuffleMenuState()
        saveState()
        snackbar(getString(R.string.snackbar_merged_flows, sourceFlow.name, targetFlow.name))
    }

    private fun moveCardToFlow(cardId: Long, sourceFlowId: Long, targetFlowId: Long) {
        if (sourceFlowId == targetFlowId) return
        val sourceFlow = flows.firstOrNull { it.id == sourceFlowId } ?: return
        val targetFlow = flows.firstOrNull { it.id == targetFlowId } ?: return
        val sourceIndex = sourceFlow.cards.indexOfFirst { it.id == cardId }
        if (sourceIndex < 0) return
        val card = sourceFlow.cards.removeAt(sourceIndex)
        card.updatedAt = System.currentTimeMillis()
        card.relativeTimeText = null
        flowShuffleStates.remove(sourceFlowId)
        flowShuffleStates.remove(targetFlowId)

        val clampedSourceIndex = sourceFlow.lastViewedCardIndex
            .coerceIn(0, max(0, sourceFlow.cards.lastIndex))
        sourceFlow.lastViewedCardIndex = clampedSourceIndex
        sourceFlow.lastViewedCardId = sourceFlow.cards.getOrNull(clampedSourceIndex)?.id
        sourceFlow.lastViewedCardFocused = sourceFlow.lastViewedCardFocused && sourceFlow.cards.isNotEmpty()

        targetFlow.cards.add(0, card)
        targetFlow.lastViewedCardIndex = 0
        targetFlow.lastViewedCardId = card.id
        targetFlow.lastViewedCardFocused = false

        refreshFlow(sourceFlow, scrollToTop = false)
        refreshFlow(targetFlow, scrollToTop = true)
        saveState()
        snackbar(getString(R.string.snackbar_moved_card_to_flow, targetFlow.name))
    }

    private fun animateCollectionThrow(cardView: View, movingUp: Boolean) {
        if (cardView.width <= 0 || cardView.height <= 0) return
        val root = window.decorView as? ViewGroup ?: return
        val startLocation = IntArray(2)
        val rootLocation = IntArray(2)
        cardView.getLocationOnScreen(startLocation)
        root.getLocationOnScreen(rootLocation)
        val snapshot = Bitmap.createBitmap(cardView.width, cardView.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(snapshot)
        cardView.draw(canvas)
        val startX = (startLocation[0] - rootLocation[0]).toFloat()
        val startY = (startLocation[1] - rootLocation[1]).toFloat()
        val density = resources.displayMetrics.density
        val cameraDistance = density * CARD_COLLECTION_THROW_CAMERA_DISTANCE
        val baseElevation = cardView.elevation + CARD_COLLECTION_THROW_ELEVATION
        val verticalDirection = if (movingUp) -1f else 1f
        val horizontalDirection = if (movingUp) -1f else 1f
        val liftY = -verticalDirection * CARD_COLLECTION_THROW_LIFT_PX * density
        val travelY = max(cardView.height * CARD_COLLECTION_THROW_DISTANCE_MULTIPLIER, root.height * 0.48f) * verticalDirection
        val travelX = cardView.width * CARD_COLLECTION_THROW_SIDE_DRIFT_FRACTION * horizontalDirection
        val curveX = cardView.width * CARD_COLLECTION_THROW_CURVE_FRACTION * horizontalDirection
        val flipX = CARD_COLLECTION_THROW_FLIP_X_DEG * verticalDirection
        val twist = CARD_COLLECTION_THROW_ROTATION_DEG * horizontalDirection

        fun buildThrowLayer(alphaMultiplier: Float, extraScale: Float): ImageView = ImageView(this).apply {
            setImageBitmap(snapshot)
            scaleType = ImageView.ScaleType.FIT_XY
            pivotX = cardView.width * 0.5f
            pivotY = cardView.height * 0.5f
            this.cameraDistance = cameraDistance
            elevation = baseElevation
            alpha = alphaMultiplier
            x = startX
            y = startY
            scaleX = extraScale
            scaleY = extraScale
            layoutParams = ViewGroup.LayoutParams(cardView.width, cardView.height)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                setRenderEffect(
                    RenderEffect.createBlurEffect(
                        CARD_COLLECTION_THROW_BLUR_RADIUS_PX,
                        CARD_COLLECTION_THROW_BLUR_RADIUS_PX,
                        Shader.TileMode.CLAMP
                    )
                )
            }
        }

        val blurView = buildThrowLayer(CARD_COLLECTION_THROW_BLUR_ALPHA, CARD_COLLECTION_THROW_BLUR_SCALE)
        val throwView = buildThrowLayer(1f, 1f)
        root.addView(blurView)
        root.addView(throwView)

        val animator = ValueAnimator.ofFloat(0f, 1f).apply {
            duration = CARD_COLLECTION_THROW_ANIMATION_MS
            addUpdateListener { animation ->
                val progress = animation.animatedValue as Float
                val liftProgress = (progress / CARD_COLLECTION_THROW_LIFT_PORTION).coerceIn(0f, 1f)
                val flightProgress = ((progress - CARD_COLLECTION_THROW_LIFT_PORTION) / (1f - CARD_COLLECTION_THROW_LIFT_PORTION))
                    .coerceIn(0f, 1f)
                val lifted = smoothStep(liftProgress)
                val flight = flightProgress * flightProgress
                val arc = sin(flightProgress * Math.PI).toFloat()
                val fade = ((flightProgress - CARD_COLLECTION_THROW_FADE_START) / (1f - CARD_COLLECTION_THROW_FADE_START))
                    .coerceIn(0f, 1f)
                val x = startX + (travelX * flight) + (curveX * arc)
                val y = startY + (liftY * lifted) + (travelY * flight)
                val scale = 1f + ((CARD_COLLECTION_THROW_POP_SCALE - 1f) * lifted) - ((1f - CARD_COLLECTION_THROW_SCALE) * flight)
                val rotationX = flipX * flight
                val rotationY = CARD_COLLECTION_THROW_FLIP_Y_DEG * horizontalDirection * arc
                val rotationZ = twist * flight
                val alpha = 1f - fade
                val depth = CARD_COLLECTION_THROW_ELEVATION * (1f - flightProgress) + CARD_COLLECTION_THROW_DEPTH_Z * arc

                applyThrowFrame(throwView, x, y, scale, rotationX, rotationY, rotationZ, alpha, depth)
                applyThrowFrame(
                    blurView,
                    x - (travelX * CARD_COLLECTION_THROW_BLUR_LAG_FRACTION),
                    y - (travelY * CARD_COLLECTION_THROW_BLUR_LAG_FRACTION),
                    scale * CARD_COLLECTION_THROW_BLUR_SCALE,
                    rotationX * CARD_COLLECTION_THROW_BLUR_ROTATION_FRACTION,
                    rotationY * CARD_COLLECTION_THROW_BLUR_ROTATION_FRACTION,
                    rotationZ * CARD_COLLECTION_THROW_BLUR_ROTATION_FRACTION,
                    alpha * CARD_COLLECTION_THROW_BLUR_ALPHA * flightProgress,
                    depth - CARD_COLLECTION_THROW_BLUR_DEPTH_OFFSET
                )
            }
            addListener(object : AnimatorListenerAdapter() {
                private var cleanedUp = false

                override fun onAnimationEnd(animation: Animator) {
                    cleanup()
                }

                override fun onAnimationCancel(animation: Animator) {
                    cleanup()
                }

                private fun cleanup() {
                    if (cleanedUp) return
                    cleanedUp = true
                    root.removeView(throwView)
                    root.removeView(blurView)
                    snapshot.recycle()
                }
            })
        }
        animator.start()
    }

    private fun applyThrowFrame(
        view: View,
        x: Float,
        y: Float,
        scale: Float,
        rotationX: Float,
        rotationY: Float,
        rotationZ: Float,
        alpha: Float,
        translationZ: Float
    ) {
        view.x = x
        view.y = y
        view.scaleX = scale
        view.scaleY = scale
        view.rotationX = rotationX
        view.rotationY = rotationY
        view.rotation = rotationZ
        view.alpha = alpha.coerceIn(0f, 1f)
        view.translationZ = translationZ
    }

    private fun smoothStep(value: Float): Float {
        val t = value.coerceIn(0f, 1f)
        return t * t * (3f - 2f * t)
    }

    private fun toggleCardCollection(flow: CardFlow, cardId: Long) {
        if (flow.cards.none { it.id == cardId }) {
            Log.w(TAG, "Ignoring collection for missing card $cardId in Flow ${flow.id}")
            return
        }
        val controller = flowControllers[flow.id]
        val displayed = filterCardsForSearch(flow.cards, flowSearchQueryNormalized)
        controller?.displayedPosition()?.restoreTo(flow, displayed)
        val position = flow.toggleCollectionPreservingPosition(cardId, displayed)
        refreshFlow(flow, positionToRestore = position)
        saveState()
    }

    private fun toggleShuffleCards() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        val isCurrentlyShuffled = flowShuffleStates.containsKey(flow.id)
        if (!isCurrentlyShuffled && flow.cards.size < 2) {
            snackbar(getString(R.string.snackbar_not_enough_cards_to_shuffle))
            updateShuffleMenuState()
            return
        }

        val controller = currentController()
        controller?.captureState(flow)

        if (!isCurrentlyShuffled) {
            val originalOrder = flow.cards.map { it.id }.toMutableList()
            val shuffled = flow.cards.toMutableList().also { it.shuffle() }
            flow.cards.clear()
            flow.cards.addAll(shuffled)
            val state = FlowShuffleState(originalOrder)
            flowShuffleStates[flow.id] = state
            state.syncWith(flow)
        } else {
            val state = flowShuffleStates.remove(flow.id)
            if (state != null) {
                val orderMap = state.originalOrder.withIndex().associate { (index, id) -> id to index }
                flow.cards.sortWith(
                    compareBy<CardItem> { orderMap[it.id] ?: Int.MAX_VALUE }
                        .thenByDescending { it.updatedAt }
                )
            }
        }

        applyCardBackgrounds(flow)

        if (controller != null) {
            controller.updateDisplayedCards(
                flow = flow,
                query = flowSearchQueryNormalized,
                shouldRestoreState = flowSearchQueryNormalized.isEmpty(),
                shouldScrollToTop = flowSearchQueryNormalized.isNotEmpty()
            )
        } else {
            val index = flows.indexOfFirst { it.id == flow.id }
            if (index >= 0) flowAdapter.notifyItemChanged(index)
        }

        updateShuffleMenuState()
        saveState()
    }

    private fun centerSelectedChip(position: Int) {
        if (position !in 0 until flowChipGroup.childCount) return
        val chip = flowChipGroup.getChildAt(position) ?: return
        flowChipScroll.post {
            if (chip.parent == null) return@post
            val scrollWidth = flowChipScroll.width
            val chipWidth = chip.width
            if (scrollWidth == 0 || chipWidth == 0) {
                flowChipScroll.post { centerSelectedChip(position) }
                return@post
            }
            val chipCenter = chip.left + chipWidth / 2
            val target = chipCenter - scrollWidth / 2
            val maxScroll = max(0, flowChipGroup.width - scrollWidth)
            flowChipScroll.smoothScrollTo(target.coerceIn(0, maxScroll), 0)
        }
    }


    private fun showFlowLibraryDialog() {
        if (flows.isEmpty()) return
        val titles = flows.mapIndexed { index, flow ->
            val cardCountLabel = resources.getQuantityString(
                R.plurals.flow_library_card_count,
                flow.cards.size,
                flow.cards.size
            )
            val selectedMarker = if (index == selectedFlowIndex) "  • ${getString(R.string.flow_library_current)}" else ""
            "${flow.name}  ·  $cardCountLabel$selectedMarker"
        }.toTypedArray()

        AlertDialog.Builder(this)
            .setTitle(R.string.flow_library_title)
            .setItems(titles) { _, which ->
                val target = which.coerceIn(0, flows.lastIndex)
                flowMotion.navigateTo(target)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showAddFlowDialog() {
        val suggestedName = defaultFlowName()
        val input = EditText(this).apply {
            setText(suggestedName)
            setSelection(text.length)
            hint = getString(R.string.dialog_flow_name_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        val container = FrameLayout(this).apply {
            val padding = (24 * resources.displayMetrics.density).roundToInt()
            setPadding(padding, padding / 2, padding, padding / 2)
            addView(input, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_add_flow_title)
            .setView(container)
            .setPositiveButton(R.string.dialog_create) { _, _ ->
                val name = input.text.toString().trim().ifBlank { defaultFlowName() }
                addFlow(name)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun addFlow(name: String) {
        val flow = CardFlow(id = nextFlowId++, name = name)
        flows += flow
        updateFlowBarVisibility()
        flowAdapter.notifyItemInserted(flows.lastIndex)
        selectedFlowIndex = flows.lastIndex
        renderFlowChips(selectedFlowIndex)
        flowMotion.navigateTo(flows.lastIndex)
        updateToolbarSubtitle()
        saveState()
        snackbar(getString(R.string.snackbar_added_flow, name))
    }

    private fun showFlowActionsDialog(index: Int) {
        val flow = flows.getOrNull(index) ?: return
        if (flow.id == VIDEO_FLOW_ID) {
            AlertDialog.Builder(this)
                .setTitle(getString(R.string.video_flow_name))
                .setItems(
                    arrayOf(
                        getString(R.string.menu_pick_video_folder),
                        getString(R.string.menu_refresh_video_folder)
                    )
                ) { _, which ->
                    when (which) {
                        0 -> pickVideoFolder.launch(null)
                        1 -> refreshVideoFlow(showSnackbar = true)
                    }
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
            return
        }
        val options = arrayOf(
            getString(R.string.dialog_flow_option_rename),
            getString(R.string.dialog_delete)
        )
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_flow_actions_title, flow.name))
            .setItems(options) { _, which ->
                when (which) {
                    0 -> showRenameFlowDialog(index)
                    1 -> showDeleteFlowDialog(index)
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun showRenameFlowDialog(index: Int) {
        val flow = flows.getOrNull(index) ?: return
        val input = EditText(this).apply {
            setText(flow.name)
            setSelection(text.length)
            hint = getString(R.string.dialog_flow_name_hint)
            inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        }
        val container = FrameLayout(this).apply {
            val padding = (24 * resources.displayMetrics.density).roundToInt()
            setPadding(padding, padding / 2, padding, padding / 2)
            addView(input, FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
            ))
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_rename_flow_title)
            .setView(container)
            .setPositiveButton(R.string.dialog_save) { _, _ ->
                val name = input.text.toString().trim().ifBlank { flow.name }
                renameFlow(index, name)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun renameFlow(index: Int, name: String) {
        val flow = flows.getOrNull(index) ?: return
        if (flow.name == name) return
        flow.name = name
        renderFlowChips(selectedFlowIndex)
        updateToolbarSubtitle()
        saveState()
        snackbar(getString(R.string.snackbar_renamed_flow, name))
    }

    private fun showDeleteFlowDialog(index: Int) {
        if (flows.size <= 1) {
            snackbar(getString(R.string.snackbar_cannot_delete_last_flow))
            return
        }
        val flow = flows.getOrNull(index) ?: return
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_delete_flow_title, flow.name))
            .setMessage(getString(R.string.dialog_delete_flow_message, flow.name))
            .setPositiveButton(R.string.dialog_delete) { _, _ -> removeFlow(index) }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun removeFlow(index: Int) {
        if (index !in flows.indices) return
        if (flows.size <= 1) {
            snackbar(getString(R.string.snackbar_cannot_delete_last_flow))
            return
        }
        val currentItem = selectedFlowIndex.coerceIn(0, max(0, flows.lastIndex))
        val removed = flows.removeAt(index)
        updateFlowBarVisibility()
        flowShuffleStates.remove(removed.id)
        removed.cards.forEach(::disposeCardResources)
        flowControllers.remove(removed.id)
        flowAdapter.notifyItemRemoved(index)
        val remainingLastIndex = flows.lastIndex
        if (remainingLastIndex < 0) {
            selectedFlowIndex = 0
            renderFlowChips(0)
            updateToolbarSubtitle()
            updateShuffleMenuState()
            saveState()
            return
        }
        val target = when {

            currentItem > remainingLastIndex -> remainingLastIndex
            index <= currentItem && currentItem > 0 -> currentItem - 1
            else -> currentItem.coerceIn(0, remainingLastIndex)
        }
        val safeTarget = target.coerceIn(0, remainingLastIndex)
        selectedFlowIndex = safeTarget
        renderFlowChips(safeTarget)
        flowMotion.navigateTo(safeTarget, false)
        updateToolbarSubtitle()
        updateShuffleMenuState()
        saveState()
        snackbar(getString(R.string.snackbar_deleted_flow, removed.name))
    }

    private fun currentFlow(): CardFlow? = flows.getOrNull(selectedFlowIndex)

    private fun currentController(): FlowPageController? {
        val flow = currentFlow() ?: return null
        return flowControllers[flow.id]
    }

    private fun scrollActiveFlowToFirstCard(): Boolean {
        val flow = currentFlow() ?: return false
        return currentController()?.scrollToFirstCard(flow) == true
    }

    private fun createLayoutManager(viewportWidthPx: Int = resources.displayMetrics.widthPixels): RightRailFlowLayoutManager {
        val metrics = resources.displayMetrics
        val density = metrics.density
        val horizontalInsetPx = (32 * density).roundToInt()
        val minSidePx = (180 * density).roundToInt()
        val availableWidth = (viewportWidthPx - horizontalInsetPx).coerceAtLeast(minSidePx)
        val horizontal = resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        val focusSide = if (horizontal) {
            (availableWidth * .58f).coerceIn(minOf(260 * density, availableWidth.toFloat()),
                minOf(640 * density, availableWidth.toFloat())).roundToInt()
        } else availableWidth
        val baseSide = focusSide
        val pitch = (if (horizontal) {
            (focusSide * .60f).coerceIn(160 * density, 320 * density)
        } else (availableWidth * .28f).coerceIn(92 * density, 124 * density))
            .times(resources.configuration.fontScale.coerceAtLeast(1f)).roundToInt()
        return RightRailFlowLayoutManager(
            baseSidePx = baseSide,
            focusSidePx = focusSide,
            itemPitchPx = pitch,
            rightInsetPx = (8 * density).roundToInt(),
            orientation = if (horizontal) RecyclerView.HORIZONTAL else RecyclerView.VERTICAL
        )
    }

    private fun flowPaneViewportWidth(): Int {
        val fullWidth = resources.displayMetrics.widthPixels
        val useTwoPanes = isTwoFlowLandscapeEnabled &&
            resources.configuration.orientation == Configuration.ORIENTATION_LANDSCAPE
        return if (useTwoPanes) (fullWidth / 2).coerceAtLeast(1) else fullWidth
    }

    private fun prepareFlowCards(flow: CardFlow) {
        if (isFlowShuffled(flow.id)) {
            flowShuffleStates[flow.id]?.syncWith(flow)
        }
        applyCardBackgrounds(flow)
    }

    private fun filterCardsForSearch(cards: List<CardItem>, query: String): List<CardItem> {
        val trimmed = query.trim()
        if (trimmed.isEmpty()) return cards.toList()
        return cards.filter { card ->
            card.title.contains(trimmed, ignoreCase = true) ||
                card.snippet.contains(trimmed, ignoreCase = true) ||
                (card.backSnippet?.contains(trimmed, ignoreCase = true) == true) ||
                card.recognizedText?.contains(trimmed, ignoreCase = true) == true
        }
    }

    private fun refreshFlow(
        flow: CardFlow,
        scrollToTop: Boolean = false,
        positionToRestore: CardFlowPosition? = null
    ) {
        prepareFlowCards(flow)
        val controller = flowControllers[flow.id]
        if (scrollToTop && flowSearchQueryNormalized.isEmpty()) {
            flow.lastViewedCardIndex = 0
            flow.lastViewedCardId = flow.cards.firstOrNull()?.id
            flow.lastViewedCardFocused = false
        }
        if (controller != null) {
            val shouldRestoreState = flowSearchQueryNormalized.isEmpty() && !scrollToTop
            val shouldScrollToTop = scrollToTop || flowSearchQueryNormalized.isNotEmpty()
            controller.updateDisplayedCards(
                flow = flow,
                query = flowSearchQueryNormalized,
                shouldRestoreState = shouldRestoreState,
                shouldScrollToTop = shouldScrollToTop,
                positionToRestore = positionToRestore
            )
        } else {
            val index = flows.indexOfFirst { it.id == flow.id }
            if (index >= 0) flowAdapter.notifyItemChanged(index)
        }
        if (flow == currentFlow()) {
            updateShuffleMenuState()
        }
    }

    private fun refreshAllFlows(scrollToTopCurrent: Boolean = false) {
        flows.forEach { flow ->
            val shouldScroll = scrollToTopCurrent && flow == currentFlow()
            refreshFlow(flow, shouldScroll)
        }
    }

    private fun isFlowShuffled(flowId: Long): Boolean = flowShuffleStates.containsKey(flowId)

    private fun applyCardBackgrounds(flow: CardFlow) {
        val fallback: BgImage = BgImage.Res(R.drawable.bg_placeholder)
        val backgrounds = if (selectedImages.isNotEmpty()) selectedImages else listOf(fallback)
        flow.cards.forEach { card ->
            val chosenBg = if (selectedImages.isEmpty()) {
                fallback
            } else {
                val seed = card.id * 31L + flow.id
                val random = Random(seed)
                backgrounds[random.nextInt(backgrounds.size)]
            }
            if (card.image == null && card.handwriting == null) {
                card.bg = chosenBg
            } else if (card.image != null) {
                card.bg = null
            }
        }
    }

    private fun cardsInOriginalOrder(flow: CardFlow, state: FlowShuffleState): List<CardItem> {
        val cardsById = flow.cards.associateBy { it.id }
        val ordered = state.originalOrder.mapNotNull { cardsById[it] }
        if (ordered.size == flow.cards.size) return ordered
        val knownIds = state.originalOrder.toHashSet()
        val remaining = flow.cards.filterNot { knownIds.contains(it.id) }
        return ordered + remaining
    }

    private fun persistControllerState(flowId: Long) {
        val flow = flows.firstOrNull { it.id == flowId } ?: return
        flowControllers[flowId]?.captureState(flow)
    }

    private fun captureVisibleFlowStates() {
        flowControllers.forEach { (id, controller) ->
            val flow = flows.firstOrNull { it.id == id } ?: return@forEach
            controller.captureState(flow)
        }
    }

    private fun ensureSeedCards(flow: CardFlow): Boolean {
        if (flow.cards.isNotEmpty()) return false
        val variants = listOf(
            "Ping me when you’re free.",
            "Grows toward center. Two neighbors overlap a bit.",
            "This is a slightly longer body so you can see the card stretch beyond a couple of lines.",
            "Here’s a longer description to show adaptive height. Tap to focus; tap again to defocus.",
            "Long body to approach the 2/3 screen-height cap.",
            "EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height.EXTREMELY LONG CONTENT — intentionally capped by parent height."
        )
        repeat(30) { i ->
            flow.cards += CardItem(
                id = nextCardId++,
                title = "",
                snippet = variants[i % variants.size],
                bg = BgImage.Res(R.drawable.bg_placeholder),
                updatedAt = System.currentTimeMillis() - (i * 90L * 60L * 1000L)
            )
        }
        flow.lastViewedCardIndex = 0
        flow.lastViewedCardId = flow.cards.firstOrNull()?.id
        flow.lastViewedCardFocused = false
        return true
    }

    private fun showAddCardDialog() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        showCardEditor(
            initialTitle = "",
            initialSnippet = "",
            initialBackSnippet = null,
            initialTextColor = Color.WHITE,
            isNew = true,
            onSave = { title, snippet, backSnippet, textColor ->
                val finalTitle = title.trim()
                val finalSnippet = snippet.trim().ifBlank { "Tap to edit this card." }
                val card = CardItem(
                    id = nextCardId++,
                    title = finalTitle,
                    snippet = finalSnippet,
                    backSnippet = backSnippet,
                    textColor = textColor,
                    updatedAt = System.currentTimeMillis()
                )
                flow.cards.add(0, card)
                flowShuffleStates[flow.id]?.originalOrder?.add(0, card.id)
                refreshFlow(flow, scrollToTop = true)
                saveState()
                snackbar("Added card")
            }
        )
    }

    private fun showAddImageCardDialog() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        startImageCardPicker(ImageCardRequest.Create(flow.id))
    }

    private fun showImportTextCardsDialog() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        val view = layoutInflater.inflate(R.layout.dialog_import_text_cards, null)
        val input = view.findViewById<EditText>(R.id.inputTextCardJson)
        view.findViewById<TextView>(R.id.textTextCardImportTarget).text =
            getString(R.string.dialog_import_text_cards_message, flow.name)
        val dialog = AlertDialog.Builder(this)
            .setTitle(R.string.dialog_import_text_cards_title)
            .setView(view)
            .setPositiveButton(R.string.dialog_import_text_cards_action, null)
            .setNegativeButton(android.R.string.cancel, null)
            .create()
        var importJob: Job? = null
        fun reportError(error: Exception) {
            Log.w(TAG, "Failed to parse pasted text cards", error)
            val reason = error.localizedMessage ?: error.javaClass.simpleName
            input.error = getString(R.string.dialog_import_text_cards_error, reason)
        }
        dialog.setOnDismissListener { importJob?.cancel() }
        dialog.setOnShowListener {
            val importButton = dialog.getButton(AlertDialog.BUTTON_POSITIVE)
            dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
                importJob?.cancel()
                dialog.dismiss()
            }
            importButton.setOnClickListener {
                val text = input.text.toString()
                input.error = null
                input.isEnabled = false
                importButton.isEnabled = false
                importJob = lifecycleScope.launch {
                    val importedCards = try {
                        withContext(Dispatchers.Default) { parseTextCardImport(text) }
                    } catch (error: CancellationException) {
                        throw error
                    } catch (error: IOException) {
                        reportError(error)
                        return@launch
                    } catch (error: IllegalArgumentException) {
                        reportError(error)
                        return@launch
                    } catch (error: IllegalStateException) {
                        reportError(error)
                        return@launch
                    } catch (error: JSONException) {
                        reportError(error)
                        return@launch
                    } finally {
                        input.isEnabled = true
                        importButton.isEnabled = true
                        if (input.error != null) input.requestFocus()
                    }
                    if (!dialog.isShowing) return@launch
                    val targetFlow = flows.firstOrNull { it.id == flow.id }
                    if (targetFlow == null) {
                        snackbar(getString(R.string.snackbar_flow_not_found_for_import))
                        dialog.dismiss()
                        return@launch
                    }
                    val now = System.currentTimeMillis()
                    val cards = importedCards.map { imported ->
                        CardItem(
                            id = nextCardId++,
                            title = "",
                            snippet = imported.front,
                            backSnippet = imported.back,
                            textColor = Color.WHITE,
                            updatedAt = now
                        )
                    }
                    targetFlow.cards.addAll(0, cards)
                    flowShuffleStates[targetFlow.id]?.originalOrder?.addAll(0, cards.map { it.id })
                    refreshFlow(targetFlow, scrollToTop = true)
                    saveState()
                    importJob = null
                    dialog.dismiss()
                    snackbar(resources.getQuantityString(
                        R.plurals.snackbar_imported_text_cards, cards.size, cards.size, targetFlow.name
                    ))
                }
            }
        }
        dialog.show()
    }

    private fun parseTextCardImport(text: String): List<ImportedTextCard> {
        require(text.isNotBlank()) { getString(R.string.text_card_import_empty_input) }
        val root = JsonReader(StringReader(text)).use { reader ->
            require(reader.peek() == JsonToken.BEGIN_OBJECT) {
                getString(R.string.text_card_import_object_required)
            }
            val value = readJsonObject(reader)
            require(reader.peek() == JsonToken.END_DOCUMENT) {
                getString(R.string.text_card_import_trailing_data)
            }
            value
        }
        require(root.opt("version") == 1L) { getString(R.string.text_card_import_version_invalid) }
        require(!root.has("title") || root.opt("title") is String) {
            getString(R.string.text_card_import_title_invalid)
        }
        val cards = root.optJSONArray("cards")
        require(cards != null && cards.length() > 0) {
            getString(R.string.text_card_import_cards_required)
        }
        return (0 until cards.length()).map { index ->
            val card = cards.optJSONObject(index)
            val front = card?.opt("front") as? String
            val back = card?.opt("back") as? String
            require(!front.isNullOrBlank()) {
                getString(R.string.text_card_import_front_invalid, index + 1)
            }
            require(back != null) {
                getString(R.string.text_card_import_back_invalid, index + 1)
            }
            ImportedTextCard(front, back.takeIf { it.isNotBlank() })
        }
    }

    private fun showAddPdfCardDialog() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        pendingPdfImportFlowId = flow.id
        openPdfCard.launch(arrayOf("application/pdf"))
    }

    private fun showAddHandwritingDialog() {
        val flow = currentFlow()
        if (flow == null) {
            snackbar(getString(R.string.snackbar_add_flow_first))
            return
        }
        val defaults = defaultHandwritingOptions()
        showHandwritingDialog(
            titleRes = R.string.dialog_add_handwriting_title,
            existing = null,
            initialOptions = defaults,
            face = HandwritingFace.FRONT,
            onSave = { savedContent ->
                val content = savedContent ?: run {
                    snackbar(getString(R.string.snackbar_handwriting_required))
                    return@showHandwritingDialog
                }
                val card = CardItem(
                    id = nextCardId++,
                    title = "",
                    snippet = "",
                    handwriting = HandwritingContent(content.path, content.options, editLayerPath = content.editLayerPath, placedImage = content.placedImage),
                    updatedAt = System.currentTimeMillis()
                )
                flow.cards.add(0, card)
                flowShuffleStates[flow.id]?.originalOrder?.add(0, card.id)
                refreshFlow(flow, scrollToTop = true)
                saveState()
                snackbar(getString(R.string.snackbar_added_handwriting))
            }
        )
    }

    private fun editCard(
        flow: CardFlow,
        tappedCard: CardItem,
        face: HandwritingFace = HandwritingFace.FRONT
    ) {
        flowControllers[flow.id]?.captureState(flow)
        val card = flow.cards.firstOrNull { it.id == tappedCard.id } ?: return
        val handwritingContent = card.handwriting
        when {
            card.image != null -> {
                editImageCard(flow, card, face)
            }
            handwritingContent != null -> {
            showHandwritingDialog(
                titleRes = R.string.dialog_edit_handwriting_title,
                existing = if (face == HandwritingFace.BACK) handwritingContent.back else handwritingContent.side(HandwritingFace.FRONT),
                initialOptions = if (face == HandwritingFace.BACK) {
                    handwritingContent.back?.options ?: handwritingContent.options
                } else handwritingContent.options,
                face = face,
                onSave = { savedContent ->
                    if (face == HandwritingFace.BACK) {
                        if (savedContent == null) {
                            card.handwriting?.back?.path?.let { deleteHandwritingFile(it) }
                            card.handwriting?.back = null
                        } else {
                            val frontOptions = card.handwriting?.options ?: savedContent.options
                            val normalizedOptions = synchronizeBackPaper(frontOptions, savedContent.options)
                            if (card.handwriting == null) {
                                card.handwriting = HandwritingContent(savedContent.path, normalizedOptions, editLayerPath = savedContent.editLayerPath, placedImage = savedContent.placedImage)
                            }
                            card.handwriting?.back = HandwritingSide(savedContent.path, normalizedOptions, savedContent.editLayerPath, savedContent.placedImage)
                        }
                    } else {
                        val content = savedContent ?: run {
                            snackbar(getString(R.string.snackbar_handwriting_required))
                            return@showHandwritingDialog
                        }
                        if (card.handwriting == null) {
                            card.handwriting = HandwritingContent(content.path, content.options, editLayerPath = content.editLayerPath, placedImage = content.placedImage)
                        } else {
                            card.handwriting?.path = content.path
                            card.handwriting?.options = content.options
                            card.handwriting?.editLayerPath = content.editLayerPath
                            card.handwriting?.placedImage = content.placedImage
                            card.handwriting?.back?.let { backSide ->
                                backSide.options = synchronizeBackPaper(content.options, backSide.options)
                            }
                        }
                    }
                    card.updatedAt = System.currentTimeMillis()
                    refreshFlow(flow, scrollToTop = false)
                    saveState()
                    snackbar("Card updated")
                },
                onDelete = {
                    deleteCard(flow, card)
                }
            )
            }
            else -> {
            showCardEditor(
                initialTitle = card.title,
                initialSnippet = card.snippet,
                initialBackSnippet = card.backSnippet,
                initialTextColor = card.textColor,
                isNew = false,
                face = face,
                onSave = { newTitle, newSnippet, newBackSnippet, newColor ->
                    card.title = newTitle.trim()
                    val snippetValue = newSnippet.trim()
                    if (snippetValue.isNotEmpty()) card.snippet = snippetValue
                    card.backSnippet = newBackSnippet
                    card.textColor = newColor
                    card.updatedAt = System.currentTimeMillis()
                    refreshFlow(flow, scrollToTop = false)
                    saveState()
                    snackbar("Card updated")
                }, onDelete = {
                    deleteCard(flow, card)
                })
            }
        }
    }

    private fun showReceiptOptions(adapterCard: CardItem, face: HandwritingFace) {
        val flow = flows.firstOrNull { candidate -> candidate.cards.any { it.id == adapterCard.id } } ?: return
        // CardsAdapter intentionally exposes defensive copies. Always resolve the flow-owned card
        // before editing so the attachment survives submitList/refreshFlow.
        val card = flow.cards.firstOrNull { it.id == adapterCard.id } ?: return
        if (card.handwriting != null) return
        val receiptOnFace = card.thermalReceipt?.takeIf { it.face == face }
        if (receiptOnFace == null) {
            chooseReceiptHeight(card.thermalReceipt?.heightPercent ?: 125) { height ->
                editReceipt(flow, card, face, height)
            }
            return
        }
        val actions = arrayOf(
            getString(R.string.receipt_edit),
            getString(R.string.receipt_resize),
            getString(R.string.receipt_remove)
        )
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_receipt_title)
            .setItems(actions) { _, which ->
                when (which) {
                    0 -> editReceipt(flow, card, face, receiptOnFace.heightPercent)
                    1 -> chooseReceiptHeight(card.thermalReceipt?.heightPercent ?: 125) { height ->
                        editReceipt(flow, card, face, height)
                    }
                    2 -> {
                        card.thermalReceipt?.side?.path?.let(::deleteHandwritingFile)
                        card.thermalReceipt = null
                        card.updatedAt = System.currentTimeMillis()
                        refreshFlow(flow, scrollToTop = false)
                        saveState()
                    }
                }
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun chooseReceiptHeight(current: Int, onChosen: (Int) -> Unit) {
        val heights = intArrayOf(75, 125, 175)
        val labels = arrayOf(
            getString(R.string.receipt_size_narrow),
            getString(R.string.receipt_size_regular),
            getString(R.string.receipt_size_wide)
        )
        val selected = heights.indexOf(current).takeIf { it >= 0 } ?: 1
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_receipt_size_title)
            .setSingleChoiceItems(labels, selected) { dialog, which ->
                dialog.dismiss()
                onChosen(heights[which])
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun editReceipt(
        flow: CardFlow,
        card: CardItem,
        face: HandwritingFace,
        heightPercent: Int
    ) {
        val existing = card.thermalReceipt?.takeIf { it.face == face }?.side
        // The handwriting dialog persists the last selected pen, colors, brush size, and paper
        // style. Keep those defaults for a new receipt and override only the receipt geometry;
        // forcing thermal colors and PLAIN paper here made every new receipt appear to forget the
        // user's most recently saved editor settings.
        val defaults = defaultHandwritingOptions().copy(
            canvasWidth = 900,
            canvasHeight = 900 * heightPercent.coerceIn(50, 200) / 100,
            format = HandwritingFormat.PNG
        )
        showHandwritingDialog(
            titleRes = R.string.dialog_receipt_title,
            existing = existing,
            initialOptions = existing?.options?.let { options ->
                options.copy(
                    canvasHeight = options.canvasWidth * heightPercent.coerceIn(50, 200) / 100
                )
            } ?: defaults,
            face = HandwritingFace.FRONT,
            onSave = { saved ->
                if (saved != null) {
                    card.thermalReceipt?.side?.path
                        ?.takeIf { it != saved.path }
                        ?.let(::deleteHandwritingFile)
                    // Use the dimensions actually saved by the handwriting editor. This keeps the
                    // bill below the card pixel-for-pixel consistent with the editor canvas.
                    card.thermalReceipt = ThermalReceipt(saved, receiptHeightPercent(saved), face)
                    card.updatedAt = System.currentTimeMillis()
                    refreshFlow(flow, scrollToTop = false)
                    saveState()
                }
            }
        )
    }

    private fun editImageCard(flow: CardFlow, card: CardItem, face: HandwritingFace) {
        if (face == HandwritingFace.BACK) {
            editImageCardBack(flow, card)
        } else {
            showImageCardOptions(flow, card)
        }
    }

    private fun editImageCardBack(flow: CardFlow, card: CardItem) {
        val existing = card.imageHandwriting
        val initialOptions = existing?.options ?: defaultHandwritingOptions()
        showHandwritingDialog(
            titleRes = R.string.dialog_edit_handwriting_title,
            existing = existing,
            initialOptions = initialOptions,
            face = HandwritingFace.BACK,
            onSave = { savedContent ->
                val content = savedContent ?: run {
                    snackbar(getString(R.string.snackbar_handwriting_required))
                    return@showHandwritingDialog
                }
                if (card.imageHandwriting?.path != content.path) {
                    card.imageHandwriting?.path?.let { deleteHandwritingFile(it) }
                }
                card.imageHandwriting = HandwritingSide(content.path, content.options)
                card.updatedAt = System.currentTimeMillis()
                refreshFlow(flow, scrollToTop = false)
                saveState()
                snackbar(getString(R.string.image_card_handwriting_saved))
            }
        )
    }

    private fun showImageCardOptions(flow: CardFlow, card: CardItem) {
        val actions = mutableListOf<Pair<CharSequence, () -> Unit>>()
        actions += getString(R.string.image_card_option_replace) to {
            startImageCardPicker(ImageCardRequest.Replace(flow.id, card.id))
        }
        if (card.image != null) {
            actions += getString(R.string.image_card_option_annotate) to {
                annotateImageCard(flow, card)
            }
        }
        actions += getString(R.string.image_card_option_edit_back) to {
            editImageCardBack(flow, card)
        }
        if (card.imageHandwriting != null) {
            actions += getString(R.string.image_card_option_remove_back) to {
                removeImageCardBack(flow, card)
            }
        }
        actions += getString(R.string.image_card_option_delete) to {
            deleteCard(flow, card)
        }
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_edit_image_card_title)
            .setItems(actions.map { it.first }.toTypedArray()) { _, which ->
                actions.getOrNull(which)?.second?.invoke()
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun annotateImageCard(flow: CardFlow, card: CardItem) {
        val image = card.image ?: return
        val bitmap = loadEditableCardBitmap(image)
        if (bitmap == null) {
            snackbar(getString(R.string.image_card_annotation_load_failed))
            return
        }
        val format = mimeTypeToHandwritingFormat(image.mimeType)
        val lockedSize = bitmap.width to bitmap.height
        val defaults = defaultHandwritingOptions()
        val initialOptions = defaults.copy(
            backgroundColor = Color.TRANSPARENT,
            canvasWidth = lockedSize.first,
            canvasHeight = lockedSize.second,
            paperStyle = HandwritingPaperStyle.PLAIN,
            format = format
        )
        showHandwritingDialog(
            titleRes = R.string.dialog_annotate_image_title,
            existing = null,
            initialOptions = initialOptions,
            face = HandwritingFace.FRONT,
            onSave = { },
            extras = HandwritingDialogExtras(
                baseBitmap = bitmap,
                lockedCanvasSize = lockedSize,
                disableCanvasPalette = true,
                lockedPaperColor = Color.TRANSPARENT,
                lockedPaperStyle = HandwritingPaperStyle.PLAIN,
                lockedFormat = format,
                onSaveBitmap = { annotatedBitmap, options ->
                    val updatedImage = card.image?.let {
                        saveAnnotatedImage(it, annotatedBitmap, options.format, card.id)
                    } ?: run {
                        snackbar(getString(R.string.image_card_annotation_failed))
                        return@HandwritingDialogExtras false
                    }
                    card.image = updatedImage
                    card.updatedAt = System.currentTimeMillis()
                    refreshFlow(flow, scrollToTop = false)
                    saveState()
                    snackbar(getString(R.string.image_card_annotation_saved))
                    true
                }
            )
        )
    }

    private fun removeImageCardBack(flow: CardFlow, card: CardItem) {
        card.imageHandwriting?.path?.let { deleteHandwritingFile(it) }
        card.thermalReceipt?.side?.path?.let { deleteHandwritingFile(it) }
        card.imageHandwriting = null
        card.updatedAt = System.currentTimeMillis()
        refreshFlow(flow, scrollToTop = false)
        saveState()
        snackbar(getString(R.string.image_card_handwriting_removed))
    }

    private fun deleteCard(flow: CardFlow, card: CardItem) {
        flowControllers[flow.id]?.captureState(flow)
        flowSearchReturnState?.onCardRemoved(flow, card.id)
        val position = flow.removeCardPreservingPosition(
            card.id,
            filterCardsForSearch(flow.cards, flowSearchQueryNormalized)
        )
        disposeCardResources(card)
        refreshFlow(flow, positionToRestore = position)
        saveState()
        snackbar(getString(R.string.snackbar_deleted_card))
    }

    private fun maybeDispatchStartupStickyNoteNotification() {
        if (hasDispatchedStartupStickyNote) {
            Log.d(TAG, "StickyNote: startup dispatch skipped (already dispatched)")
            return
        }
        val target = chooseRandomStickyNoteTarget()
        if (target == null) {
            Log.d(TAG, "StickyNote: startup dispatch skipped (no available targets)")
            return
        }
        Log.d(TAG, "StickyNote: startup dispatch -> flowId=${target.flowId}, cardId=${target.cardId}, noteId=${target.noteId}")
        dispatchStickyNoteNotification(target)
    }

    private fun dispatchStickyNoteNotification(target: StickyNoteTarget) {
        Log.d(TAG, "StickyNote: dispatch requested -> flowId=${target.flowId}, cardId=${target.cardId}, noteId=${target.noteId}, sdk=${Build.VERSION.SDK_INT}")
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            Log.d(TAG, "StickyNote: notification permission missing, requesting POST_NOTIFICATIONS")
            pendingStickyNoteNotificationTarget = target
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                REQUEST_CODE_POST_NOTIFICATIONS
            )
            return
        }
        showStickyNoteNotification(target)
        hasDispatchedStartupStickyNote = true
        pendingStickyNoteNotificationTarget = null
        Log.d(TAG, "StickyNote: dispatch completed -> noteId=${target.noteId}")
    }

    private fun restartStickyNoteNotificationSchedule() {
        stickyNoteNotificationJob?.cancel()
        stickyNoteNotificationJob = null
        val perHour = notificationFrequencyPerHour
        if (perHour <= 0) {
            Log.d(TAG, "StickyNote: schedule disabled (notificationFrequencyPerHour=$perHour)")
            return
        }
        val intervalMillis = max(1_000L, 3_600_000L / perHour)
        Log.d(TAG, "StickyNote: schedule started -> perHour=$perHour, intervalMillis=$intervalMillis")
        stickyNoteNotificationJob = lifecycleScope.launch {
            while (isActive) {
                val target = chooseRandomStickyNoteTarget()
                if (target == null) {
                    Log.d(TAG, "StickyNote: schedule tick skipped (no available targets)")
                } else {
                    Log.d(TAG, "StickyNote: schedule tick dispatch -> flowId=${target.flowId}, cardId=${target.cardId}, noteId=${target.noteId}")
                    dispatchStickyNoteNotification(target)
                }
                delay(intervalMillis)
            }
        }
    }

    private fun chooseRandomStickyNoteTarget(): StickyNoteTarget? {
        val targets = flows.flatMap { flow ->
            flow.cards.flatMap { card ->
                card.stickyNotes.map { note ->
                    StickyNoteTarget(
                        flowId = flow.id,
                        cardId = card.id,
                        noteId = note.id,
                        frontText = note.frontText.ifBlank {
                            getString(R.string.sticky_note_notification_empty_front)
                        }
                    )
                }
            }
        }
        if (targets.isEmpty()) return null
        val chosen = targets.random()
        Log.d(TAG, "StickyNote: chooseRandom target selected from ${targets.size} options -> flowId=${chosen.flowId}, cardId=${chosen.cardId}, noteId=${chosen.noteId}")
        return chosen
    }


    //private var stickyNoteNotificationSequence = 0

    private fun showStickyNoteNotification(target: StickyNoteTarget) {
        Log.d(TAG, "StickyNote: preparing notification -> flowId=${target.flowId}, cardId=${target.cardId}, noteId=${target.noteId}")
        createStickyNoteChannelIfNeeded()

        val contentText = target.frontText.ifBlank {
            getString(R.string.sticky_note_notification_empty_front)
        }

        val clickIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TOP or
                    Intent.FLAG_ACTIVITY_SINGLE_TOP

            putExtra(EXTRA_TARGET_FLOW_ID, target.flowId)
            putExtra(EXTRA_TARGET_CARD_ID, target.cardId)
            putExtra(EXTRA_TARGET_STICKY_NOTE_ID, target.noteId)
            putExtra(EXTRA_TARGET_STICKY_NOTE_SHOW_BACK, true)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            target.noteId.hashCode(),
            clickIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification:Notification = NotificationCompat.Builder(this, STICKY_NOTE_NOTIFICATION_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_sticky_note)
            .setContentTitle(getString(R.string.sticky_note_notification_title))
            .setContentText(contentText)
            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)

            // Android 8+ heads-up is mainly controlled by channel IMPORTANCE_HIGH,
            // but these help categorization + user expectations.
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setVisibility(NotificationCompat.VISIBILITY_PRIVATE)

            // Optional: adds a timestamp
            .setShowWhen(true)
            .build()

        val notificationId = nextStickyNoteNotificationId()
        NotificationManagerCompat.from(this)
            .notify(notificationId, notification)
        Log.d(TAG, "StickyNote: notification posted -> notificationId=$notificationId, noteId=${target.noteId}")
    }

    private fun nextStickyNoteNotificationId(): Int {
        val maxIncrement = Int.MAX_VALUE - STICKY_NOTE_NOTIFICATION_BASE_ID
        stickyNoteNotificationSequence =
            if (stickyNoteNotificationSequence >= maxIncrement) 0 else stickyNoteNotificationSequence + 1
        return STICKY_NOTE_NOTIFICATION_BASE_ID + stickyNoteNotificationSequence
    }

    private fun createStickyNoteChannelIfNeeded() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            Log.d(TAG, "StickyNote: notification channel not required on sdk=${Build.VERSION.SDK_INT}")
            return
        }

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // If it already exists, do nothing.
        if (nm.getNotificationChannel(STICKY_NOTE_NOTIFICATION_CHANNEL_ID) != null) {
            Log.d(TAG, "StickyNote: notification channel already exists")
            return
        }

        val channelName = getString(R.string.sticky_note_notification_channel_name)
        val channelDesc = getString(R.string.sticky_note_notification_channel_description)

        val channel = NotificationChannel(
            STICKY_NOTE_NOTIFICATION_CHANNEL_ID,
            channelName,
            NotificationManager.IMPORTANCE_HIGH // <-- this enables heads-up pop-up
        ).apply {
            description = channelDesc
            enableLights(true)
            lightColor = Color.YELLOW
            enableVibration(true)
            setShowBadge(true)

            // Optional: if you want sound, keep default sound behavior
            // setSound(...) // leave as default unless you need custom
        }

        nm.createNotificationChannel(channel)
        Log.d(TAG, "StickyNote: notification channel created -> id=$STICKY_NOTE_NOTIFICATION_CHANNEL_ID")
    }
//    private fun showStickyNoteNotification(target: StickyNoteTarget) {
//        createStickyNoteChannel()
//        val contentText = target.frontText.ifBlank {
//            getString(R.string.sticky_note_notification_empty_front)
//        }
//        val clickIntent = Intent(this, MainActivity::class.java).apply {
//            flags =
//                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
//            putExtra(EXTRA_TARGET_FLOW_ID, target.flowId)
//            putExtra(EXTRA_TARGET_CARD_ID, target.cardId)
//            putExtra(EXTRA_TARGET_STICKY_NOTE_ID, target.noteId)
//            putExtra(EXTRA_TARGET_STICKY_NOTE_SHOW_BACK, true)
//        }
//        val pendingIntent = PendingIntent.getActivity(
//            this,
//            target.noteId.hashCode(),
//            clickIntent,
//            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
//        )
//        val notification = NotificationCompat.Builder(this, STICKY_NOTE_NOTIFICATION_CHANNEL_ID)
//            .setSmallIcon(R.drawable.ic_sticky_note)
//            .setContentTitle(getString(R.string.sticky_note_notification_title))
//            .setContentText(contentText)
//            .setStyle(NotificationCompat.BigTextStyle().bigText(contentText))
//            .setAutoCancel(true)
//            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
//            .setContentIntent(pendingIntent)
//            .build()
//        NotificationManagerCompat.from(this).notify(nextStickyNoteNotificationId(), notification)
//    }
//
//    private fun nextStickyNoteNotificationId(): Int {
//        val maxIncrement = Int.MAX_VALUE - STICKY_NOTE_NOTIFICATION_BASE_ID
//        stickyNoteNotificationSequence =
//            if (stickyNoteNotificationSequence >= maxIncrement) 0 else stickyNoteNotificationSequence + 1
//        return STICKY_NOTE_NOTIFICATION_BASE_ID + stickyNoteNotificationSequence
//    }
//

//    private fun createStickyNoteChannel() {
//        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
//        val channel = NotificationChannel(
//            STICKY_NOTE_NOTIFICATION_CHANNEL_ID,
//            getString(R.string.sticky_note_notification_channel_name),
//            NotificationManager.IMPORTANCE_DEFAULT
//        ).apply {
//            description = getString(R.string.sticky_note_notification_channel_description)
//        }
//        val manager = getSystemService(NotificationManager::class.java)
//        manager?.createNotificationChannel(channel)
//    }

    private fun addTextCardFromSticky(flow: CardFlow, note: StickyNote) {
        val frontText = note.frontText.ifBlank { note.backText }.orEmpty()
        val backText = note.backText.takeIf { it.isNotBlank() }
        val card = CardItem(
            id = nextCardId++,
            title = "",
            snippet = frontText,
            backSnippet = backText,
            textColor = Color.WHITE,
            updatedAt = System.currentTimeMillis()
        )
        flow.cards.add(0, card)
        flowShuffleStates[flow.id]?.originalOrder?.add(0, card.id)
        applyCardBackgrounds(flow)
        refreshFlow(flow, scrollToTop = false)
        saveState()
    }

    private fun showStickyNotesDialog(
        flow: CardFlow,
        card: CardItem,
        focusedNoteId: Long? = null,
        showBackOfFocused: Boolean = false
    ) {
        val view = layoutInflater.inflate(R.layout.dialog_sticky_notes, null)
        val stack = view.findViewById<FrameLayout>(R.id.stickyNoteStack)
        val empty = view.findViewById<TextView>(R.id.stickyEmptyState)
        val wallpaper = view.findViewById<FrameLayout>(R.id.stickyWallpaper)
        val addButton = view.findViewById<MaterialButton>(R.id.buttonAddSticky)
        val generateButton = view.findViewById<MaterialButton>(R.id.buttonGenerateSticky)
        val dialog = Dialog(
            this,
            com.google.android.material.R.style.ThemeOverlay_Material3_MaterialAlertDialog
        )
        dialog.setContentView(view)
        dialog.setCanceledOnTouchOutside(true)
        dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
        dialog.setOnShowListener {
            val targetWidth = (resources.displayMetrics.widthPixels * 0.9f).toInt()
            dialog.window?.setLayout(targetWidth, ViewGroup.LayoutParams.WRAP_CONTENT)
        }
        val controller = StickyNoteBoardController(
            flow,
            card,
            stack,
            wallpaper,
            empty,
            focusedNoteId,
            showBackOfFocused
        )
        controller.render()
        addButton.setOnClickListener { controller.showEditor() }
        generateButton.setOnClickListener { controller.showAutoGenerator() }
        dialog.setOnDismissListener {
            refreshFlow(flow, scrollToTop = false)
            saveState()
        }
        dialog.show()
    }

    private fun showStickyNoteEditor(
        existing: StickyNote?,
        onSave: (StickyNote) -> Unit,
        onDelete: (() -> Unit)? = null
    ) {
        val view = layoutInflater.inflate(R.layout.dialog_edit_sticky_note, null)
        val inputFront = view.findViewById<EditText>(R.id.inputStickyFront)
        val inputBack = view.findViewById<EditText>(R.id.inputStickyBack)
        val colorGroup = view.findViewById<ChipGroup>(R.id.groupStickyColors)
        inputFront.setText(existing?.frontText ?: "")
        inputBack.setText(existing?.backText ?: "")
        var selectedColor = existing?.color ?: stickyNotePalette.first()
        stickyNotePalette.forEachIndexed { index, color ->
            val chip = Chip(ContextThemeWrapper(this, com.google.android.material.R.style.Widget_MaterialComponents_Chip_Choice))
            chip.id = View.generateViewId()
            chip.isCheckable = true
            chip.text = ""
            chip.chipBackgroundColor = ColorStateList.valueOf(color)
            chip.chipStrokeWidth = resources.displayMetrics.density * 1
            chip.chipStrokeColor = ColorStateList.valueOf(Color.parseColor("#33000000"))
            chip.setOnClickListener {
                selectedColor = color
                colorGroup.check(chip.id)
            }
            colorGroup.addView(chip)
            if (selectedColor == color || (existing == null && index == 0)) {
                colorGroup.check(chip.id)
            }
        }
        val title = if (existing == null) R.string.dialog_sticky_new_title else R.string.dialog_sticky_edit_title
        val builder = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(view)
            .setPositiveButton(R.string.dialog_sticky_save) { _, _ ->
                val front = inputFront.text.toString().trim()
                val back = inputBack.text.toString().trim()
                val rotation = existing?.rotation ?: Random.nextDouble(-12.0, 12.0).toFloat()
                val note = existing?.apply {
                    frontText = front
                    backText = back
                    color = selectedColor
                    this.rotation = rotation
                } ?: StickyNote(
                    id = System.currentTimeMillis() + Random.nextInt(1000),
                    frontText = front,
                    backText = back,
                    color = selectedColor,
                    rotation = rotation
                )
                onSave(note)
            }
            .setNegativeButton(android.R.string.cancel, null)
        if (onDelete != null && existing != null) {
            builder.setNeutralButton(R.string.dialog_sticky_delete) { _, _ -> onDelete() }
        }
        builder.show()
    }

    private inner class StickyNoteBoardController(
        private val flow: CardFlow,
        private val card: CardItem,
        private val stack: FrameLayout,
        private val wallpaper: FrameLayout,
        private val emptyView: TextView,
        private val initialTopNoteId: Long? = null,
        private val showInitialBack: Boolean = false
    ) {
        private val showingBack = mutableSetOf<Long>()
        private var hasAppliedInitialFocus = false

        fun render() {
            stack.removeAllViews()
            emptyView.isVisible = card.stickyNotes.isEmpty()
            val total = card.stickyNotes.size
            applyInitialFocusIfNeeded()
            card.stickyNotes.asReversed().forEachIndexed { depth, note ->
                val noteView = createNoteView(note, total - depth - 1)
                stack.addView(noteView)
            }
        }

        private fun applyInitialFocusIfNeeded() {
            if (hasAppliedInitialFocus || initialTopNoteId == null) return
            val target = card.stickyNotes.firstOrNull { it.id == initialTopNoteId }
            if (target != null) {
                card.stickyNotes.remove(target)
                card.stickyNotes.add(0, target)
                if (showInitialBack) {
                    showingBack.add(target.id)
                }
            }
            hasAppliedInitialFocus = true
        }

        fun showEditor(note: StickyNote? = null) {
            showStickyNoteEditor(note, onSave = { saved ->
                if (note == null) {
                    card.stickyNotes.add(0, saved)
                    addTextCardFromSticky(flow, saved)
                } else {
                    val idx = card.stickyNotes.indexOfFirst { it.id == saved.id }
                    if (idx >= 0) card.stickyNotes[idx] = saved
                }
                render()
            }, onDelete = {
                note?.let { deleteNote(it) }
            })
        }

        fun showAutoGenerator() {
            val bulkView = layoutInflater.inflate(R.layout.dialog_sticky_bulk, null)
            val bulkInput = bulkView.findViewById<EditText>(R.id.inputStickyBulk)
            AlertDialog.Builder(this@MainActivity)
                .setTitle(R.string.dialog_sticky_bulk_title)
                .setView(bulkView)
                .setPositiveButton(R.string.dialog_sticky_bulk_generate) { _, _ ->
                    val faces = parseBulkStickyInput(bulkInput.text.toString())
                    if (faces.isEmpty()) {
                        Toast.makeText(
                            this@MainActivity,
                            R.string.dialog_sticky_bulk_empty_error,
                            Toast.LENGTH_SHORT
                        ).show()
                        return@setPositiveButton
                    }
                    addGeneratedNotes(faces)
                }
                .setNegativeButton(android.R.string.cancel, null)
                .show()
        }

        private fun deleteNote(note: StickyNote) {
            card.stickyNotes.removeAll { it.id == note.id }
            showingBack.remove(note.id)
            render()
        }

        private fun parseBulkStickyInput(rawText: String): List<StickyNoteFaces> {
            val lines = rawText.lines()
                .map { it.trim() }
                .filter { it.isNotEmpty() }
            if (lines.isEmpty()) return emptyList()
            val faces = mutableListOf<StickyNoteFaces>()
            var idx = 0
            while (idx < lines.size) {
                val back = lines[idx]
                val front = lines.getOrNull(idx + 1) ?: ""
                faces.add(StickyNoteFaces(front = front, back = back))
                idx += 2
            }
            return faces
        }

        private fun addGeneratedNotes(faces: List<StickyNoteFaces>) {
            if (faces.isEmpty()) return
            val startSize = card.stickyNotes.size
            faces.forEachIndexed { offset, face ->
                val colorIndex = (startSize + offset) % stickyNotePalette.size
                val color = stickyNotePalette[colorIndex]
                val note = StickyNote(
                    id = System.currentTimeMillis() + Random.nextInt(1000) + offset,
                    frontText = face.front,
                    backText = face.back,
                    color = color,
                    rotation = Random.nextDouble(-12.0, 12.0).toFloat()
                )
                card.stickyNotes.add(0, note)
                addTextCardFromSticky(flow, note)
            }
            render()
        }

        private fun createNoteView(note: StickyNote, index: Int): View {
            val noteCard = layoutInflater.inflate(R.layout.view_sticky_note, stack, false) as MaterialCardView
            val maxWidth = (resources.displayMetrics.widthPixels * 0.75f).toInt()
            noteCard.layoutParams = FrameLayout.LayoutParams(maxWidth, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.CENTER)
            noteCard.setCardBackgroundColor(ColorStateList.valueOf(note.color))
            val baseRotation = if (index == 0) 0f else note.rotation
            noteCard.rotation = baseRotation
            val baseTranslationY = index * resources.displayMetrics.density * 4
            val baseTranslationX = index * resources.displayMetrics.density * 2
            noteCard.translationY = baseTranslationY
            noteCard.translationX = baseTranslationX
            noteCard.cameraDistance = resources.displayMetrics.density * 8000
            val textView = noteCard.findViewById<TextView>(R.id.stickyText)
            textView.text = currentTextFor(note)
            noteCard.doOnLayout {
                val contentWidth = (noteCard.width - noteCard.paddingLeft - noteCard.paddingRight)
                    .coerceAtLeast(0)
                val frontHeight = measureNoteHeight(textView, note.frontText, contentWidth)
                val backHeight = measureNoteHeight(textView, note.backText, contentWidth)
                val targetHeight = max(frontHeight, backHeight)
                textView.minHeight = targetHeight
                if (textView.height < targetHeight) {
                    textView.layoutParams = textView.layoutParams.apply { height = targetHeight }
                    textView.requestLayout()
                }
            }
            var swiped = false
            var downRawX = 0f
            var downRawY = 0f
            var dragBounds = RectF(0f, 0f, 0f, 0f)
            val gestureDetector = GestureDetectorCompat(this@MainActivity, object : GestureDetector.SimpleOnGestureListener() {
                override fun onDown(e: MotionEvent): Boolean = true

                override fun onSingleTapConfirmed(e: MotionEvent): Boolean {
                    toggleFace(note, textView, noteCard)
                    return true
                }

                override fun onFling(
                    e1: MotionEvent?,
                    e2: MotionEvent,
                    velocityX: Float,
                    velocityY: Float
                ): Boolean {
                    if (abs(velocityX) > abs(velocityY) && abs(velocityX) > 400) {
                        val direction = if (velocityX >= 0) 1f else -1f
                        swiped = true
                        advanceStack(note, noteCard, direction, baseTranslationX, baseTranslationY, baseRotation)
                        return true
                    }
                    return false
                }

                override fun onLongPress(e: MotionEvent) {
                    showEditor(note)
                }
            })
            var startTx = 0f
            var startTy = 0f
            noteCard.setOnTouchListener { v, event ->
                gestureDetector.onTouchEvent(event)
                when (event.actionMasked) {

                    MotionEvent.ACTION_DOWN -> {
                        downRawX = event.rawX
                        downRawY = event.rawY
                        startTx = noteCard.translationX
                        startTy = noteCard.translationY
                        dragBounds = wallpaperBounds(noteCard)
                    }

                    MotionEvent.ACTION_MOVE -> {
                        val dx = event.rawX - downRawX
                        val dy = event.rawY - downRawY
                        noteCard.translationX = (startTx + dx).coerceIn(dragBounds.left, dragBounds.right)
                        noteCard.translationY = (startTy + dy).coerceIn(dragBounds.top, dragBounds.bottom)
                    }
//                    MotionEvent.ACTION_DOWN -> {
//                        downRawX = event.rawX
//                        downRawY = event.rawY
//                        dragBounds = wallpaperBounds(noteCard)
//                    }
//                    MotionEvent.ACTION_MOVE -> {
//                        val dx = event.rawX - downRawX
//                        val dy = event.rawY - downRawY
//                        val minX = baseTranslationX + min(dragBounds.left, dragBounds.right)
//                        val maxX = baseTranslationX + max(dragBounds.left, dragBounds.right)
//                        val minY = baseTranslationY + min(dragBounds.top, dragBounds.bottom)
//                        val maxY = baseTranslationY + max(dragBounds.top, dragBounds.bottom)
//                        noteCard.translationX = (baseTranslationX + dx).coerceIn(minX, maxX)
//                        noteCard.translationY = (baseTranslationY + dy).coerceIn(minY, maxY)
//                    }
                    MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                        if (swiped) {
                            swiped = false
                            return@setOnTouchListener true
                        }
                        val dx = noteCard.translationX - baseTranslationX
                        val threshold = (stack.width.takeIf { it > 0 } ?: v.width) * 0.25f
                        if (abs(dx) > threshold) {
                            val direction = if (dx >= 0) 1f else -1f
                            advanceStack(note, noteCard, direction, baseTranslationX, baseTranslationY, baseRotation)
                        } else {
                            noteCard.animate()
                                .translationX(baseTranslationX)
                                .translationY(baseTranslationY)
                                .rotation(baseRotation)
                                .setDuration(180)
                                .start()
                        }
                    }
                }
                true
            }
            return noteCard
        }

        private fun advanceStack(
            note: StickyNote,
            view: View,
            direction: Float = 1f,
            baseTranslationX: Float = 0f,
            baseTranslationY: Float = 0f,
            baseRotation: Float = note.rotation
        ) {
            if (card.stickyNotes.size <= 1) return
            view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            val travel = (stack.width.takeIf { it > 0 } ?: view.width).coerceAtLeast(1)
            view.animate()
                .translationX(travel * direction)
                .rotationBy(6f * direction)
                .alpha(0.5f)
                .setDuration(220)
                .withEndAction {
                    view.translationX = baseTranslationX
                    view.translationY = baseTranslationY
                    view.rotation = baseRotation
                    view.alpha = 1f
                    card.stickyNotes.remove(note)
                    card.stickyNotes.add(note)
                    render()
                }
                .start()
        }
        private fun toggleFace(note: StickyNote, textView: TextView, card: MaterialCardView) {
            val toBack = !showingBack.contains(note.id)

            card.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)

            // 让旋转围绕中心
            card.pivotX = card.width / 2f
            card.pivotY = card.height / 2f

            // 越小越“3D”（别太小，会畸变）
            val d = resources.displayMetrics.density
            card.cameraDistance = 4000f * d

            // 动画期间用硬件层更顺
            card.setLayerType(View.LAYER_TYPE_HARDWARE, null)

            val out = AnimatorSet().apply {
                playTogether(
                    ObjectAnimator.ofFloat(card, View.ROTATION_Y, 0f, 90f),
                    ObjectAnimator.ofFloat(card, View.SCALE_X, 1f, 0.98f),
                    ObjectAnimator.ofFloat(card, View.SCALE_Y, 1f, 0.98f),
                    ObjectAnimator.ofFloat(card, View.TRANSLATION_Z, 0f, 16f * d),
                )
                duration = 140
                interpolator = android.view.animation.AccelerateInterpolator()
            }

            val inn = AnimatorSet().apply {
                card.rotationY = -90f
                playTogether(
                    ObjectAnimator.ofFloat(card, View.ROTATION_Y, -90f, 0f),
                    ObjectAnimator.ofFloat(card, View.SCALE_X, 0.98f, 1f),
                    ObjectAnimator.ofFloat(card, View.SCALE_Y, 0.98f, 1f),
                    ObjectAnimator.ofFloat(card, View.TRANSLATION_Z, 16f * d, 0f),
                )
                duration = 160
                interpolator = android.view.animation.DecelerateInterpolator()
            }

            out.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    if (toBack) {
                        showingBack.add(note.id)
                        textView.text = note.backText
                    } else {
                        showingBack.remove(note.id)
                        textView.text = note.frontText
                    }
                    inn.start()
                }
            })

            inn.addListener(object : AnimatorListenerAdapter() {
                override fun onAnimationEnd(animation: Animator) {
                    card.setLayerType(View.LAYER_TYPE_NONE, null)
                }
            })

            out.start()
        }

//        private fun toggleFace(note: StickyNote, textView: TextView, container: View) {
//            val flippingToBack = !showingBack.contains(note.id)
//            val flipOut = ObjectAnimator.ofFloat(container, View.ROTATION_Y, 0f, 90f).setDuration(120)
//            val flipIn = ObjectAnimator.ofFloat(container, View.ROTATION_Y, -90f, 0f).setDuration(120)
//            flipOut.addListener(object : AnimatorListenerAdapter() {
//                override fun onAnimationEnd(animation: Animator) {
//                    if (flippingToBack) {
//                        showingBack.add(note.id)
//                        textView.text = note.backText
//                    } else {
//                        showingBack.remove(note.id)
//                        textView.text = note.frontText
//                    }
//                    flipIn.start()
//                }
//            })
//            AnimatorSet().apply {
//                play(flipOut)
//            }.start()
//            if (card.stickyNotes.isNotEmpty() && card.stickyNotes.first().id != note.id) {
//                card.stickyNotes.remove(note)
//                card.stickyNotes.add(0, note)
//                render()
//            }
//        }

        private fun currentTextFor(note: StickyNote): String =
            if (showingBack.contains(note.id)) note.backText else note.frontText

        private fun wallpaperBounds(noteCard: View): RectF {
            val stackView = noteCard.parent as View // stickyNoteStack
            val stackLoc = IntArray(2)
            val wallpaperLoc = IntArray(2)
            stackView.getLocationOnScreen(stackLoc)
            wallpaper.getLocationOnScreen(wallpaperLoc)

            val wLeft = (wallpaperLoc[0] - stackLoc[0]).toFloat()
            val wTop  = (wallpaperLoc[1] - stackLoc[1]).toFloat()

            // 不想贴边可以加一点 inset（比如 8dp）
            // 不想贴边可以加一点 inset（比如 8dp）
            val inset = 0f

            val minTx = (wLeft + inset) - noteCard.left
            val maxTx = (wLeft + wallpaper.width - inset - noteCard.width) - noteCard.left
            val minTy = (wTop + inset) - noteCard.top
            val maxTy = (wTop + wallpaper.height - inset - noteCard.height) - noteCard.top

            return RectF(minTx, minTy, maxTx, maxTy)
        }

//        private fun wallpaperBounds(noteCard: View): RectF {
//            val lp = noteCard.layoutParams as? ViewGroup.MarginLayoutParams
//            val marginLeft = lp?.marginStart ?: 0
//            val marginRight = lp?.marginEnd ?: 0
//            val marginTop = lp?.topMargin ?: 0
//            val marginBottom = lp?.bottomMargin ?: 0
//
//            val noteLoc = IntArray(2)
//            val wallpaperLoc = IntArray(2)
//            noteCard.getLocationOnScreen(noteLoc)
//            wallpaper.getLocationOnScreen(wallpaperLoc)
//
//            val noteLeft = noteLoc[0] - wallpaperLoc[0] - marginLeft
//            val noteTop = noteLoc[1] - wallpaperLoc[1] - marginTop
//            val noteRight = noteLeft + noteCard.width + marginLeft + marginRight
//            val noteBottom = noteTop + noteCard.height + marginTop + marginBottom
//
//            val leftRoom = wallpaper.paddingLeft - noteLeft
//            val topRoom = wallpaper.paddingTop - noteTop
//            val rightRoom = (wallpaper.width - wallpaper.paddingRight) - noteRight
//            val bottomRoom = (wallpaper.height - wallpaper.paddingBottom) - noteBottom
//            return RectF(leftRoom.toFloat(), topRoom.toFloat(), rightRoom.toFloat(), bottomRoom.toFloat())
//        }

        private fun measureNoteHeight(template: TextView, text: String, availableWidth: Int): Int {
            val clone = TextView(template.context)
            clone.layoutParams = template.layoutParams
            clone.typeface = template.typeface
            clone.textSize = template.textSize / template.resources.displayMetrics.scaledDensity
            clone.setPadding(template.paddingLeft, template.paddingTop, template.paddingRight, template.paddingBottom)
            clone.setLineSpacing(template.lineSpacingExtra, template.lineSpacingMultiplier)
            clone.text = text
            clone.setTextColor(template.currentTextColor)
            clone.maxLines = template.maxLines
            val widthSpec = View.MeasureSpec.makeMeasureSpec(availableWidth, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            clone.measure(widthSpec, heightSpec)
            return clone.measuredHeight
        }
    }

    private fun loadEditableCardBitmap(image: CardImage): Bitmap? = try {
        val boundsOptions = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        openImageInputStream(image)?.use { BitmapFactory.decodeStream(it, null, boundsOptions) }
        val width = boundsOptions.outWidth
        val height = boundsOptions.outHeight
        when {
            width <= 0 || height <= 0 -> null
            else -> {
                val metrics = resources.displayMetrics
                val targetEdge = max(metrics.widthPixels, metrics.heightPixels).coerceAtLeast(1024)
                val sample = computeSample(width, height, targetEdge)
                val decodeOptions = BitmapFactory.Options().apply {
                    inSampleSize = sample
                    inPreferredConfig = Bitmap.Config.ARGB_8888
                }
                openImageInputStream(image)?.use {
                    BitmapFactory.decodeStream(it, null, decodeOptions)
                }
            }
        }
    } catch (_: Exception) {
        null
    }

    private fun openImageUriStream(uri: Uri): InputStream? = when {
        uri.scheme.equals(ContentResolver.SCHEME_FILE, ignoreCase = true) -> {
            val path = uri.path ?: return null
            runCatching { FileInputStream(path) }.getOrNull()
        }
        else -> runCatching { contentResolver.openInputStream(uri) }.getOrNull()
    }

    private fun openImageInputStream(image: CardImage): InputStream? {
        val ownedPath = image.uri.path
        if (image.ownedByApp && ownedPath != null) {
            val ownedStream = runCatching { FileInputStream(ownedPath) }.getOrNull()
            if (ownedStream != null) return ownedStream
        }
        return openImageUriStream(image.uri)
    }

    private fun mimeTypeToHandwritingFormat(mimeType: String?): HandwritingFormat = when (mimeType?.lowercase(Locale.ROOT)) {
        "image/png" -> HandwritingFormat.PNG
        "image/webp" -> HandwritingFormat.WEBP
        else -> HandwritingFormat.JPEG
    }

    private fun HandwritingFormat.mimeType(): String = when (this) {
        HandwritingFormat.PNG -> "image/png"
        HandwritingFormat.JPEG -> "image/jpeg"
        HandwritingFormat.WEBP -> "image/webp"
    }

    private fun initializeTextToSpeech() {
        if (textToSpeech != null || textToSpeechInitializing) return
        textToSpeechReady = false
        textToSpeechInitializing = true
        textToSpeech = TextToSpeech(this) { status ->
            textToSpeechReady = status == TextToSpeech.SUCCESS
            textToSpeechInitializing = false
            if (textToSpeechReady) {
                val languageResult = textToSpeech?.setLanguage(Locale.getDefault())
                    ?: TextToSpeech.LANG_MISSING_DATA
                if (languageResult == TextToSpeech.LANG_MISSING_DATA ||
                    languageResult == TextToSpeech.LANG_NOT_SUPPORTED
                ) {
                    textToSpeechReady = false
                    pendingTextToSpeechRequests.clear()
                    textToSpeech?.shutdown()
                    textToSpeech = null
                    if (languageResult == TextToSpeech.LANG_MISSING_DATA) {
                        promptInstallTextToSpeechData()
                    } else {
                        snackbar(getString(R.string.snackbar_tts_unavailable))
                    }
                    return@TextToSpeech
                }
                playMostRecentPendingSpeech()
            } else {
                pendingTextToSpeechRequests.clear()
                textToSpeech?.shutdown()
                textToSpeech = null
                snackbar(getString(R.string.snackbar_tts_unavailable))
            }
        }
    }

    private fun playMostRecentPendingSpeech() {
        if (!textToSpeechReady || pendingTextToSpeechRequests.isEmpty()) return
        val text = pendingTextToSpeechRequests.removeLast()
        pendingTextToSpeechRequests.clear()
        speakTextNow(text)
    }

    private fun speakCardTitle(card: CardItem) {
        val text = card.title.trim()
        if (text.isEmpty()) return
        initializeTextToSpeech()
        if (textToSpeechReady) {
            speakTextNow(text)
            return
        }
        pendingTextToSpeechRequests.addLast(text)
        if (!textToSpeechInitializing && textToSpeech == null) {
            initializeTextToSpeech()
        }
        if (textToSpeechInitializing) {
            if (pendingTextToSpeechRequests.size == 1) {
                snackbar(getString(R.string.snackbar_tts_initializing))
            }
            return
        }
        // Initialization already failed, so notify the user and clear pending requests.
        pendingTextToSpeechRequests.clear()
        snackbar(getString(R.string.snackbar_tts_unavailable))
    }

    private fun speakTextNow(text: String) {
        if (!textToSpeechReady) return
        val params = Bundle().apply {
            putFloat(TextToSpeech.Engine.KEY_PARAM_VOLUME, 1f)
        }
        val utteranceId = "card_title_${'$'}{SystemClock.elapsedRealtime()}"
        textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, params, utteranceId)
    }

    private fun promptInstallTextToSpeechData() {
        val installIntent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA)
        if (installIntent.resolveActivity(packageManager) != null) {
            snackbarWithAction(
                getString(R.string.snackbar_tts_missing_data),
                getString(R.string.snackbar_tts_missing_data_action)
            ) {
                startActivity(installIntent)
            }
        } else {
            snackbar(getString(R.string.snackbar_tts_install_error))
        }
    }

    private fun showCardEditor(
        initialTitle: String,
        initialSnippet: String,
        initialBackSnippet: String?,
        initialTextColor: Int,
        isNew: Boolean,
        face: HandwritingFace = HandwritingFace.FRONT,
        onSave: (title: String, snippet: String, backSnippet: String?, textColor: Int) -> Unit,
        onDelete: (() -> Unit)? = null
    ) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_edit_card, null, false)
        val titleInput = dialogView.findViewById<EditText>(R.id.inputTitle)
        val snippetInput = dialogView.findViewById<EditText>(R.id.inputSnippet)
        val backSnippetInput = dialogView.findViewById<EditText>(R.id.inputBackSnippet)
        val textColorGroup = dialogView.findViewById<ChipGroup>(R.id.groupTextColors)
        titleInput.setText(initialTitle)
        snippetInput.setText(initialSnippet)
        backSnippetInput.setText(initialBackSnippet.orEmpty())

        data class NamedColor(val color: Int, val label: String)

        val density = resources.displayMetrics.density
        val textColorOptions = listOf(
            NamedColor(Color.WHITE, getString(R.string.text_color_white)),
            NamedColor(Color.BLACK, getString(R.string.text_color_black)),
            NamedColor(Color.parseColor("#FF3B30"), getString(R.string.text_color_red)),
            NamedColor(Color.parseColor("#FF9500"), getString(R.string.text_color_orange)),
            NamedColor(Color.parseColor("#FFD60A"), getString(R.string.text_color_yellow)),
            NamedColor(Color.parseColor("#34C759"), getString(R.string.text_color_green)),
            NamedColor(Color.parseColor("#0A84FF"), getString(R.string.text_color_blue)),
            NamedColor(Color.parseColor("#FF2D55"), getString(R.string.text_color_pink))
        )

        var selectedTextColor = initialTextColor
        val chipTheme = com.google.android.material.R.style.Widget_MaterialComponents_Chip_Choice
        val chipContext = ContextThemeWrapper(this, chipTheme)
        textColorGroup.removeAllViews()
        textColorOptions.forEach { option ->
            val chip = Chip(chipContext).apply {
                id = View.generateViewId()
                text = option.label
                isCheckable = true
                isClickable = true
                isFocusable = true
                isCheckedIconVisible = true
                tag = option
                val onColor = if (ColorUtils.calculateLuminance(option.color) < 0.5f) Color.WHITE else Color.BLACK
                chipBackgroundColor = ColorStateList.valueOf(option.color)
                checkedIconTint = ColorStateList.valueOf(onColor)
                val strokeAlpha = (0.28f * 255).roundToInt()
                chipStrokeColor = ColorStateList.valueOf(ColorUtils.setAlphaComponent(onColor, strokeAlpha))
                chipStrokeWidth = (1.5f * density)
                rippleColor = ColorStateList.valueOf(
                    ColorUtils.setAlphaComponent(onColor, (0.16f * 255).roundToInt())
                )
                setTextColor(onColor)
                isChecked = option.color == initialTextColor
            }
            textColorGroup.addView(chip)
        }

        if (textColorGroup.checkedChipId == View.NO_ID) {
            val fallbackChip = textColorGroup.getChildAt(0) as? Chip
            fallbackChip?.let { chip ->
                chip.isChecked = true
                selectedTextColor = (chip.tag as? NamedColor)?.color ?: initialTextColor
            }
        }

        textColorGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val chipId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val chip = group.findViewById<Chip>(chipId)
            val option = chip?.tag as? NamedColor ?: return@setOnCheckedStateChangeListener
            selectedTextColor = option.color
        }

        val builder = AlertDialog.Builder(this)
            .setTitle(if (isNew) getString(R.string.dialog_add_card_title) else getString(R.string.dialog_edit_card_title))
            .setView(dialogView)
            .setPositiveButton(R.string.dialog_save) { _, _ ->
                onSave(
                    titleInput.text.toString(),
                    snippetInput.text.toString(),
                    backSnippetInput.text.toString().trim().takeIf { it.isNotEmpty() },
                    selectedTextColor
                )
            }
            .setNegativeButton(android.R.string.cancel, null)
        if (onDelete != null) {
            builder.setNeutralButton(R.string.dialog_delete) { _, _ -> onDelete() }
        }
        val dialog = builder.create()
        dialog.setOnShowListener {
            if (!isNew) {
                val input = if (face == HandwritingFace.BACK) backSnippetInput else snippetInput
                input.requestFocus()
                input.setSelection(input.text.length)
            }
        }
        dialog.show()
    }

    private fun showHandwritingDialog(
        titleRes: Int,
        existing: HandwritingSide?,
        initialOptions: HandwritingOptions,
        face: HandwritingFace,
        onSave: (HandwritingSide?) -> Unit,
        onDelete: (() -> Unit)? = null,
        extras: HandwritingDialogExtras = HandwritingDialogExtras()
    ) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_handwriting, null, false)
        val handwritingView = dialogView.findViewById<HandwritingView>(R.id.handwritingView)
        val handwritingCard = dialogView.findViewById<MaterialCardView>(R.id.cardHandwritingCanvas)
        val undoButton = dialogView.findViewById<MaterialButton>(R.id.buttonUndoHandwriting)
        val clearButton = dialogView.findViewById<MaterialButton>(R.id.buttonClearHandwriting)
        val insertPictureButton = dialogView.findViewById<MaterialButton>(R.id.buttonInsertPictureHandwriting)
        val cancelButton = dialogView.findViewById<MaterialButton>(R.id.buttonCancelHandwriting)
        val doneButton = dialogView.findViewById<MaterialButton>(R.id.buttonDoneHandwriting)
        val deleteButton = dialogView.findViewById<MaterialButton>(R.id.buttonDeleteHandwriting)
        val toolToggleGroup = dialogView.findViewById<MaterialButtonToggleGroup>(R.id.groupPaletteToggles)
        val penButton = dialogView.findViewById<MaterialButton>(R.id.buttonPenOptions)
        val eraserButton = dialogView.findViewById<MaterialButton>(R.id.buttonEraserOptions)
        val textButton = dialogView.findViewById<MaterialButton>(R.id.buttonTextInsert)
        val lassoButton = dialogView.findViewById<MaterialButton>(R.id.buttonLassoSelect)
        val canvasButton = dialogView.findViewById<MaterialButton>(R.id.buttonCanvasOptions)
        canvasButton.isGone = extras.disableCanvasPalette
        val paletteView = LayoutInflater.from(this).inflate(R.layout.view_handwriting_palette, null, false)
        val paletteCard = paletteView.findViewById<MaterialCardView>(R.id.cardHandwritingOptions)
        val paletteScroll = paletteView.findViewById<NestedScrollView>(R.id.scrollPaletteOptions)
        val penOptionsContainer = paletteView.findViewById<ViewGroup>(R.id.containerPenOptions)
        val eraserOptionsContainer = paletteView.findViewById<ViewGroup>(R.id.containerEraserOptions)
        val canvasOptionsContainer = paletteView.findViewById<ViewGroup>(R.id.containerCanvasOptions)
        val brushColorGroup = paletteView.findViewById<ChipGroup>(R.id.groupBrushColors)
        val penTypeGroup = paletteView.findViewById<ChipGroup>(R.id.groupPenTypes)
        val brushSizeValue = paletteView.findViewById<TextView>(R.id.textBrushSizeValue)
        val brushSizeSlider = paletteView.findViewById<Slider>(R.id.sliderBrushSize)
        val eraserSizeValue = paletteView.findViewById<TextView>(R.id.textEraserSizeValue)
        val eraserSizeSlider = paletteView.findViewById<Slider>(R.id.sliderEraserSize)
        val eraserTypeGroup = paletteView.findViewById<ChipGroup>(R.id.groupEraserTypes)
        val paperStyleGroup = paletteView.findViewById<ChipGroup>(R.id.groupPaperStyles)
        val paperColorGroup = paletteView.findViewById<ChipGroup>(R.id.groupPaperColors)
        val canvasSizeGroup = paletteView.findViewById<ChipGroup>(R.id.groupCanvasSizes)
        val formatGroup = paletteView.findViewById<ChipGroup>(R.id.groupExportFormats)

        val (maxCanvasWidth, maxCanvasHeight) = cardCanvasBounds()
        data class CanvasSizeOption(val key: String, val label: String, val width: Int, val height: Int)
        data class NamedColor(val color: Int, val label: String)
        data class PaperStyleOption(val style: HandwritingPaperStyle, val label: String, val iconRes: Int)

        fun computeSizeForRatio(key: String, labelRes: Int, ratio: Float): CanvasSizeOption {
            val (width, height) = computeCanvasSizeForRatio(ratio, maxCanvasWidth, maxCanvasHeight)
            return CanvasSizeOption(key, getString(labelRes), width, height)
        }

        val sizeOptions = mutableListOf(
            CanvasSizeOption(
                key = "full",
                label = getString(R.string.handwriting_size_full),
                width = maxCanvasWidth,
                height = maxCanvasHeight
            ),
            computeSizeForRatio("square", R.string.handwriting_size_square, 1f),
            computeSizeForRatio("landscape", R.string.handwriting_size_landscape, 0.75f),
            computeSizeForRatio("portrait", R.string.handwriting_size_portrait, 4f / 3f)
        ).distinctBy { it.width to it.height }.toMutableList()

        val matchingInitialSize = sizeOptions.firstOrNull {
            it.width == initialOptions.canvasWidth && it.height == initialOptions.canvasHeight
        }
        var selectedSize = matchingInitialSize ?: CanvasSizeOption(
            key = "custom",
            label = getString(R.string.handwriting_size_custom, initialOptions.canvasWidth, initialOptions.canvasHeight),
            width = initialOptions.canvasWidth,
            height = initialOptions.canvasHeight
        ).also {
            // Receipt canvases commonly use tall custom ratios. They must be represented as a
            // real option or the editor silently falls back to the unrelated full-page size.
            sizeOptions.add(0, it)
        }

        extras.lockedCanvasSize?.let { (lockedWidth, lockedHeight) ->
            val locked = CanvasSizeOption(
                key = "locked",
                label = getString(R.string.handwriting_size_custom, lockedWidth, lockedHeight),
                width = lockedWidth,
                height = lockedHeight
            )
            sizeOptions.clear()
            sizeOptions.add(locked)
            selectedSize = locked
        }

        val formatOptions = HandwritingFormat.values().toMutableList()
        fun formatLabel(format: HandwritingFormat): String = when (format) {
            HandwritingFormat.PNG -> getString(R.string.handwriting_format_png)
            HandwritingFormat.JPEG -> getString(R.string.handwriting_format_jpeg)
            HandwritingFormat.WEBP -> getString(R.string.handwriting_format_webp)
        }
        var selectedFormat = existing?.options?.format ?: initialOptions.format
        extras.lockedFormat?.let { locked ->
            formatOptions.clear()
            formatOptions.add(locked)
            selectedFormat = locked
        }
        if (formatOptions.isEmpty()) {
            formatOptions.add(HandwritingFormat.PNG)
        }
        if (selectedFormat !in formatOptions) selectedFormat = formatOptions.first()

        val paperColorOptions = mutableListOf(
            NamedColor(Color.WHITE, getString(R.string.handwriting_color_white)),
            NamedColor(Color.parseColor("#FFF4E0"), getString(R.string.handwriting_color_cream)),
            NamedColor(Color.parseColor("#FFF1CC"), getString(R.string.handwriting_color_parchment)),
            NamedColor(Color.parseColor("#F7E7CE"), getString(R.string.handwriting_color_linen)),
            NamedColor(Color.parseColor("#FCE4D6"), getString(R.string.handwriting_color_blush)),
            NamedColor(Color.parseColor("#ECEFF1"), getString(R.string.handwriting_color_fog)),
            NamedColor(Color.parseColor("#E3F2FD"), getString(R.string.handwriting_color_sky)),
            NamedColor(Color.parseColor("#E0F7FA"), getString(R.string.handwriting_color_aqua)),
            NamedColor(Color.parseColor("#E8F5E9"), getString(R.string.handwriting_color_mint)),
            NamedColor(Color.parseColor("#FFFDE7"), getString(R.string.handwriting_color_lemon)),
            NamedColor(Color.parseColor("#F3E5F5"), getString(R.string.handwriting_color_lavender)),
            NamedColor(Color.parseColor("#101820"), getString(R.string.handwriting_color_midnight))
        )
        if (paperColorOptions.none { it.color == initialOptions.backgroundColor }) {
            paperColorOptions.add(0, NamedColor(initialOptions.backgroundColor, getString(R.string.handwriting_color_custom)))
        }
        var selectedPaperColor = paperColorOptions.firstOrNull { it.color == initialOptions.backgroundColor }
            ?: paperColorOptions.first()
        extras.lockedPaperColor?.let { color ->
            val locked = NamedColor(color, getString(R.string.handwriting_color_custom))
            selectedPaperColor = locked
            paperColorOptions.clear()
            paperColorOptions.add(locked)
        }

        val brushColorOptions = mutableListOf(
            NamedColor(Color.BLACK, getString(R.string.handwriting_color_black)),
            NamedColor(Color.parseColor("#424242"), getString(R.string.handwriting_color_graphite)),
            NamedColor(Color.parseColor("#0D47A1"), getString(R.string.handwriting_color_navy)),
            NamedColor(Color.parseColor("#2962FF"), getString(R.string.handwriting_color_cobalt)),
            NamedColor(Color.parseColor("#00897B"), getString(R.string.handwriting_color_teal)),
            NamedColor(Color.parseColor("#2E7D32"), getString(R.string.handwriting_color_green)),
            NamedColor(Color.parseColor("#F9A825"), getString(R.string.handwriting_color_amber)),
            NamedColor(Color.parseColor("#C62828"), getString(R.string.handwriting_color_red)),
            NamedColor(Color.parseColor("#AD1457"), getString(R.string.handwriting_color_magenta)),
            NamedColor(Color.parseColor("#6A1B9A"), getString(R.string.handwriting_color_violet)),
            NamedColor(Color.parseColor("#4E342E"), getString(R.string.handwriting_color_brown)),
            NamedColor(Color.parseColor("#FF6F00"), getString(R.string.handwriting_color_orange)),
            NamedColor(Color.parseColor("#263238"), getString(R.string.handwriting_color_ink))
        )
        if (brushColorOptions.none { it.color == initialOptions.brushColor }) {
            brushColorOptions.add(0, NamedColor(initialOptions.brushColor, getString(R.string.handwriting_color_custom)))
        }
        var selectedBrushColor = brushColorOptions.firstOrNull { it.color == initialOptions.brushColor }
            ?: brushColorOptions.first()

        val paperStyleOptions = listOf(
            PaperStyleOption(HandwritingPaperStyle.PLAIN, getString(R.string.handwriting_paper_plain), R.drawable.ic_handwriting_paper_plain),
            PaperStyleOption(HandwritingPaperStyle.RULED, getString(R.string.handwriting_paper_ruled), R.drawable.ic_handwriting_paper_ruled),
            PaperStyleOption(HandwritingPaperStyle.GRID, getString(R.string.handwriting_paper_grid), R.drawable.ic_handwriting_paper_grid),
            PaperStyleOption(HandwritingPaperStyle.DOTTED, getString(R.string.handwriting_paper_dotted), R.drawable.ic_handwriting_paper_grid),
            PaperStyleOption(HandwritingPaperStyle.NOTEBOOK, getString(R.string.handwriting_paper_notebook), R.drawable.ic_handwriting_paper_ruled),
            PaperStyleOption(HandwritingPaperStyle.CORNELL, getString(R.string.handwriting_paper_cornell), R.drawable.ic_handwriting_paper_ruled),
            PaperStyleOption(HandwritingPaperStyle.VINTAGE, getString(R.string.handwriting_paper_vintage), R.drawable.ic_handwriting_paper_ruled)
        )
        var selectedPaperStyle = initialOptions.paperStyle.takeIf { option ->
            paperStyleOptions.any { it.style == option }
        } ?: HandwritingPaperStyle.PLAIN
        extras.lockedPaperStyle?.let { locked -> selectedPaperStyle = locked }

        val penTypeOptions = listOf(
            HandwritingPenType.ROUND to getString(R.string.handwriting_pen_type_round),
            HandwritingPenType.MARKER to getString(R.string.handwriting_pen_type_marker),
            HandwritingPenType.CALLIGRAPHY to getString(R.string.handwriting_pen_type_calligraphy),
            HandwritingPenType.HIGHLIGHTER to getString(R.string.handwriting_pen_type_highlighter),
            HandwritingPenType.PENCIL to getString(R.string.handwriting_pen_type_pencil),
            HandwritingPenType.FOUNTAIN to getString(R.string.handwriting_pen_type_fountain),
            HandwritingPenType.GEL to getString(R.string.handwriting_pen_type_gel)
        )
        var selectedPenType = initialOptions.penType.takeIf { pen -> penTypeOptions.any { it.first == pen } }
            ?: HandwritingPenType.ROUND

        brushSizeSlider.valueFrom = MIN_HANDWRITING_BRUSH_SIZE_DP
        brushSizeSlider.valueTo = MAX_HANDWRITING_BRUSH_SIZE_DP
        brushSizeSlider.stepSize = 0.25f

        val minBrush = brushSizeSlider.valueFrom
        val maxBrush = brushSizeSlider.valueTo
        var selectedBrushSize = initialOptions.brushSizeDp.coerceIn(minBrush, maxBrush)

        fun updateBrushSizeLabel() {
            brushSizeValue.text = getString(R.string.handwriting_brush_size_value, selectedBrushSize)
        }

        val eraserTypeOptions = listOf(
            HandwritingEraserType.ROUND to getString(R.string.handwriting_eraser_type_round),
            HandwritingEraserType.BLOCK to getString(R.string.handwriting_eraser_type_block)
        )
        var selectedEraserType = initialOptions.eraserType.takeIf { type ->
            eraserTypeOptions.any { it.first == type }
        } ?: HandwritingEraserType.ROUND

        eraserSizeSlider.valueFrom = MIN_HANDWRITING_ERASER_SIZE_DP
        eraserSizeSlider.valueTo = MAX_HANDWRITING_ERASER_SIZE_DP
        eraserSizeSlider.stepSize = 0.5f

        val minEraser = eraserSizeSlider.valueFrom
        val maxEraser = eraserSizeSlider.valueTo
        var selectedEraserSize = initialOptions.eraserSizeDp.coerceIn(minEraser, maxEraser)

        fun updateEraserSizeLabel() {
            eraserSizeValue.text = getString(R.string.handwriting_eraser_size_value, selectedEraserSize)
        }

        var selectedPalette = loadHandwritingPaletteSection()
        if (extras.disableCanvasPalette && selectedPalette == HandwritingPaletteSection.CANVAS) {
            selectedPalette = HandwritingPaletteSection.PEN
        }
        var selectedDrawingTool = when (selectedPalette) {
            HandwritingPaletteSection.PEN -> HandwritingDrawingTool.PEN
            HandwritingPaletteSection.ERASER -> HandwritingDrawingTool.ERASER
            HandwritingPaletteSection.CANVAS -> loadHandwritingDrawingTool()
        }

        fun applyCanvasCardDisplaySize(contentWidthPx: Int, contentHeightPx: Int) {
            if (contentWidthPx <= 0 || contentHeightPx <= 0) return
            val widthScale = maxCanvasWidth.toFloat() / contentWidthPx.toFloat()
            val heightScale = maxCanvasHeight.toFloat() / contentHeightPx.toFloat()
            val scale = listOf(widthScale, heightScale)
                .filter { it.isFinite() && it > 0f }
                .minOrNull()
                ?: 1f
            val targetWidth = (contentWidthPx * scale).roundToInt().coerceAtLeast(1)
            val targetHeight = (contentHeightPx * scale).roundToInt().coerceAtLeast(1)
            handwritingCard.updateLayoutParams<ViewGroup.LayoutParams> {
                if (width != targetWidth) {
                    width = targetWidth
                }
            }
            handwritingView.minimumHeight = targetHeight
        }

        fun createChoiceChip(
            text: String,
            iconRes: Int? = null,
            iconTint: Int? = null,
            showLabel: Boolean = true,
            fillColor: Int? = null
        ): Chip {
            val themedContext = ContextThemeWrapper(
                this,
                com.google.android.material.R.style.Widget_MaterialComponents_Chip_Choice
            )
            return Chip(themedContext).apply {
                id = View.generateViewId()
                this.text = if (showLabel) text else ""
                isCheckable = true
                isClickable = true
                isFocusable = true
                isCheckedIconVisible = true
                chipMinHeight = 40f * resources.displayMetrics.density
                chipCornerRadius = 20f * resources.displayMetrics.density
                chipBackgroundColor = ColorStateList(
                    arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                    intArrayOf(Color.parseColor("#21B88652"), Color.TRANSPARENT)
                )
                chipStrokeColor = ColorStateList.valueOf(ColorUtils.setAlphaComponent(Color.parseColor("#B88652"), 0x22))
                chipStrokeWidth = 1f * resources.displayMetrics.density
                rippleColor = ColorStateList.valueOf(ColorUtils.setAlphaComponent(Color.parseColor("#8A6040"), 0x16))
                setTextColor(Color.parseColor("#5F4837"))
                checkedIconTint = ColorStateList.valueOf(Color.parseColor("#8A6040"))
                if (iconRes != null) {
                    setChipIconResource(iconRes)
                    isChipIconVisible = true
                    iconTint?.let { tintColor -> chipIconTint = ColorStateList.valueOf(tintColor) }
                }
                if (!showLabel) {
                    contentDescription = text
                }
                fillColor?.let { colorInt ->
                    val density = themedContext.resources.displayMetrics.density
                    val onColor = if (ColorUtils.calculateLuminance(colorInt) < 0.5f) {
                        Color.WHITE
                    } else {
                        Color.BLACK
                    }
                    chipBackgroundColor = ColorStateList.valueOf(colorInt)
                    checkedIconTint = ColorStateList.valueOf(onColor)
                    val uncheckedStroke = ColorUtils.setAlphaComponent(onColor, (0.28f * 255).roundToInt())
                    val checkedStroke = ColorUtils.setAlphaComponent(onColor, (0.54f * 255).roundToInt())
                    chipStrokeColor = ColorStateList(
                        arrayOf(intArrayOf(android.R.attr.state_checked), intArrayOf()),
                        intArrayOf(checkedStroke, uncheckedStroke)
                    )
                    chipStrokeWidth = (1.5f * density)
                    rippleColor = ColorStateList.valueOf(
                        ColorUtils.setAlphaComponent(onColor, (0.16f * 255).roundToInt())
                    )
                    setTextColor(onColor)
                    isChipIconVisible = false
                }
            }
        }

        brushColorGroup.removeAllViews()
        brushColorOptions.forEach { option ->
            val chip = createChoiceChip(
                option.label,
                showLabel = false,
                fillColor = option.color
            ).apply {
                tag = option
                isChecked = option == selectedBrushColor
            }
            brushColorGroup.addView(chip)
        }

        penTypeGroup.removeAllViews()
        penTypeOptions.forEach { (penType, label) ->
            val chip = createChoiceChip(label).apply {
                tag = penType
                isChecked = penType == selectedPenType
            }
            penTypeGroup.addView(chip)
        }

        eraserTypeGroup.removeAllViews()
        eraserTypeOptions.forEach { (eraserType, label) ->
            val chip = createChoiceChip(label).apply {
                tag = eraserType
                isChecked = eraserType == selectedEraserType
            }
            eraserTypeGroup.addView(chip)
        }

        paperStyleGroup.removeAllViews()
        paperStyleOptions.forEach { option ->
            val chip = createChoiceChip(option.label, option.iconRes).apply {
                tag = option
                isChecked = option.style == selectedPaperStyle
            }
            paperStyleGroup.addView(chip)
        }

        paperColorGroup.removeAllViews()
        paperColorOptions.forEach { option ->
            val chip = createChoiceChip(
                option.label,
                showLabel = false,
                fillColor = option.color
            ).apply {
                tag = option
                isChecked = option == selectedPaperColor
            }
            paperColorGroup.addView(chip)
        }

        canvasSizeGroup.removeAllViews()
        sizeOptions.forEach { option ->
            val chip = createChoiceChip(option.label).apply {
                tag = option
                isChecked = option == selectedSize
            }
            canvasSizeGroup.addView(chip)
        }

        formatGroup.removeAllViews()
        formatOptions.forEach { option ->
            val chip = createChoiceChip(formatLabel(option)).apply {
                tag = option
                isChecked = option == selectedFormat
            }
            formatGroup.addView(chip)
        }

        val density = resources.displayMetrics.density
        val toolbarIconColor = Color.parseColor("#8A6040")
        val toolbarSelectedColor = Color.parseColor("#21B88652")
        val toolbarDisabledColor = ColorUtils.setAlphaComponent(toolbarIconColor, 0x55)

        fun styleToolbarButton(button: MaterialButton, selected: Boolean = false) {
            button.isAllCaps = false
            button.cornerRadius = (20 * density).roundToInt()
            button.insetTop = 0
            button.insetBottom = 0
            button.backgroundTintList = ColorStateList.valueOf(if (selected) toolbarSelectedColor else Color.TRANSPARENT)
            button.iconTint = ColorStateList.valueOf(if (button.isEnabled) toolbarIconColor else toolbarDisabledColor)
            button.strokeColor = ColorStateList.valueOf(Color.TRANSPARENT)
            button.strokeWidth = 0
            button.rippleColor = ColorStateList.valueOf(ColorUtils.setAlphaComponent(toolbarIconColor, 0x16))
        }

        val palettePopup = PopupWindow(
            paletteView,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,
            true
        ).apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            isOutsideTouchable = true
            isFocusable = true
            elevation = 6f * density
        }

        fun measurePaletteHeight(width: Int): Int {
            if (width <= 0) return 0
            val widthSpec = View.MeasureSpec.makeMeasureSpec(width, View.MeasureSpec.EXACTLY)
            val heightSpec = View.MeasureSpec.makeMeasureSpec(0, View.MeasureSpec.UNSPECIFIED)
            paletteCard.measure(widthSpec, heightSpec)
            return paletteCard.measuredHeight
        }

        fun updateHistoryButtons() {
            undoButton.isEnabled = handwritingView.canUndo()
            clearButton.isEnabled = handwritingView.hasDrawing()
            styleToolbarButton(undoButton)
            styleToolbarButton(clearButton)
            styleToolbarButton(insertPictureButton, handwritingView.isImagePlacementActive())
        }

        applyCanvasCardDisplaySize(selectedSize.width, selectedSize.height)
        handwritingView.setCanvasSize(selectedSize.width, selectedSize.height)
        handwritingView.setCanvasBackgroundColor(selectedPaperColor.color)
        handwritingView.setPaperStyle(selectedPaperStyle)
        handwritingView.setBrushColor(selectedBrushColor.color)
        handwritingView.setBrushSizeDp(selectedBrushSize)
        handwritingView.setPenType(selectedPenType)
        handwritingView.setEraserType(selectedEraserType)
        handwritingView.setEraserSizeDp(selectedEraserSize)
        handwritingView.setOnContentChangedListener { updateHistoryButtons() }
        val baseBitmap = extras.baseBitmap
        if (baseBitmap != null) {
            handwritingView.setBitmap(baseBitmap)
        } else {
            val editPath = existing?.editLayerPath ?: existing?.path
            editPath?.let { path ->
                loadHandwritingBitmap(path)?.let { handwritingView.setBitmap(it) }
            }
            existing?.placedImage?.let { placed ->
                loadHandwritingBitmap(placed.path)?.let { bitmap ->
                    handwritingView.restorePlacedImage(
                        bitmap,
                        RectF(placed.left, placed.top, placed.right, placed.bottom)
                    )
                }
            }
        }

        undoButton.setOnClickListener {
            if (handwritingView.undo()) updateHistoryButtons()
        }
        clearButton.setOnClickListener {
            if (!handwritingView.deleteLassoSelection()) {
                handwritingView.clear()
            }
            updateHistoryButtons()
        }
        insertPictureButton.setOnClickListener {
            if (handwritingView.hasPlacedImage() && handwritingView.selectPlacedImage()) {
                if (palettePopup.isShowing) palettePopup.dismiss()
                updateHistoryButtons()
                return@setOnClickListener
            }
            pendingHandwritingImageInsert = { bitmap ->
                handwritingView.placeImage(bitmap)
                if (palettePopup.isShowing) palettePopup.dismiss()
                updateHistoryButtons()
            }
            openHandwritingInsertImage.launch(arrayOf("image/*"))
        }

        brushColorGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val option = group.findViewById<Chip>(checkedId)?.tag as? NamedColor ?: return@setOnCheckedStateChangeListener
            selectedBrushColor = option
            handwritingView.setBrushColor(option.color)
        }

        penTypeGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val option = group.findViewById<Chip>(checkedId)?.tag as? HandwritingPenType ?: return@setOnCheckedStateChangeListener
            selectedPenType = option
            handwritingView.setPenType(option)
        }

        eraserTypeGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
            val option = group.findViewById<Chip>(checkedId)?.tag as? HandwritingEraserType
                ?: return@setOnCheckedStateChangeListener
            selectedEraserType = option
            handwritingView.setEraserType(option)
        }

        if (!extras.disableCanvasPalette) {
            paperStyleGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
                val option = group.findViewById<Chip>(checkedId)?.tag as? PaperStyleOption
                    ?: return@setOnCheckedStateChangeListener
                selectedPaperStyle = option.style
                handwritingView.setPaperStyle(option.style)
            }

            paperColorGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
                val option = group.findViewById<Chip>(checkedId)?.tag as? NamedColor
                    ?: return@setOnCheckedStateChangeListener
                selectedPaperColor = option
                handwritingView.setCanvasBackgroundColor(option.color)
            }

            canvasSizeGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
                val option = group.findViewById<Chip>(checkedId)?.tag as? CanvasSizeOption
                    ?: return@setOnCheckedStateChangeListener
                selectedSize = option
                applyCanvasCardDisplaySize(option.width, option.height)
                handwritingView.setCanvasSize(option.width, option.height)
            }

            formatGroup.setOnCheckedStateChangeListener { group, checkedIds ->
                val checkedId = checkedIds.firstOrNull() ?: return@setOnCheckedStateChangeListener
                val option = group.findViewById<Chip>(checkedId)?.tag as? HandwritingFormat
                    ?: return@setOnCheckedStateChangeListener
                selectedFormat = option
            }
        }

        brushSizeSlider.value = selectedBrushSize
        updateBrushSizeLabel()
        brushSizeSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                selectedBrushSize = value
                handwritingView.setBrushSizeDp(value)
                updateBrushSizeLabel()
            }
        }

        eraserSizeSlider.value = selectedEraserSize
        updateEraserSizeLabel()
        eraserSizeSlider.addOnChangeListener { _, value, fromUser ->
            if (fromUser) {
                selectedEraserSize = value
                handwritingView.setEraserSizeDp(value)
                updateEraserSizeLabel()
            }
        }

        var visiblePalette: HandwritingPaletteSection? = null

        fun updateToolButtons() {
            styleToolbarButton(penButton, selectedDrawingTool == HandwritingDrawingTool.PEN)
            styleToolbarButton(eraserButton, selectedDrawingTool == HandwritingDrawingTool.ERASER)
            styleToolbarButton(textButton, selectedDrawingTool == HandwritingDrawingTool.TEXT)
            styleToolbarButton(lassoButton, selectedDrawingTool == HandwritingDrawingTool.LASSO)
            styleToolbarButton(canvasButton, visiblePalette == HandwritingPaletteSection.CANVAS)
            styleToolbarButton(insertPictureButton, handwritingView.isImagePlacementActive())
            val checkedId = when (visiblePalette) {
                HandwritingPaletteSection.PEN -> penButton.id
                HandwritingPaletteSection.ERASER -> eraserButton.id
                HandwritingPaletteSection.CANVAS -> if (extras.disableCanvasPalette) View.NO_ID else canvasButton.id
                else -> when (selectedDrawingTool) {
                    HandwritingDrawingTool.TEXT -> textButton.id
                    HandwritingDrawingTool.LASSO -> lassoButton.id
                    else -> View.NO_ID
                }
            }
            if (checkedId == View.NO_ID) {
                toolToggleGroup.clearChecked()
            } else if (toolToggleGroup.checkedButtonId != checkedId) {
                toolToggleGroup.check(checkedId)
            }
        }

        fun setDrawingTool(tool: HandwritingDrawingTool) {
            selectedDrawingTool = tool
            handwritingView.setDrawingTool(tool)
            updateToolButtons()
        }

        fun computePaletteWidth(): Int {
            val minWidth = (280 * density).roundToInt()
            val cardWidth = handwritingCard.width
            val dialogWidth = dialogView.width
            val fallback = if (dialogWidth > 0) dialogWidth - (32 * density).roundToInt() else minWidth
            return when {
                cardWidth > 0 -> cardWidth
                fallback > 0 -> fallback
                else -> minWidth
            }.coerceAtLeast(minWidth)
        }

        fun showPalette(section: HandwritingPaletteSection, anchor: View) {
            if (section == HandwritingPaletteSection.CANVAS && extras.disableCanvasPalette) return
            visiblePalette = section
            selectedPalette = section
            paletteCard.isVisible = true
            penOptionsContainer.isVisible = section == HandwritingPaletteSection.PEN
            eraserOptionsContainer.isVisible = section == HandwritingPaletteSection.ERASER
            canvasOptionsContainer.isVisible = section == HandwritingPaletteSection.CANVAS
            val yOffset = (8 * density).roundToInt()
            val safeMargin = (12 * density).roundToInt()
            val windowRect = Rect()
            dialogView.getWindowVisibleDisplayFrame(windowRect)
            if (windowRect.width() <= 0 || windowRect.height() <= 0) {
                val metrics = resources.displayMetrics
                windowRect.set(0, 0, metrics.widthPixels, metrics.heightPixels)
            }
            val maxPopupWidth = windowRect.width() - safeMargin * 2
            val computedWidth = computePaletteWidth()
            val popupWidth = if (maxPopupWidth > 0) {
                computedWidth.coerceAtMost(maxPopupWidth)
            } else {
                computedWidth
            }
            if (palettePopup.width != popupWidth) {
                palettePopup.width = popupWidth
            }
            val desiredHeight = measurePaletteHeight(popupWidth)
            val maxPopupHeight = windowRect.height() - safeMargin * 2
            val popupHeight = if (maxPopupHeight > 0) {
                desiredHeight.coerceAtMost(maxPopupHeight)
            } else {
                desiredHeight
            }
            palettePopup.height = popupHeight
            val anchorLocation = IntArray(2)
            anchor.getLocationOnScreen(anchorLocation)
            val anchorLeft = anchorLocation[0]
            val anchorTop = anchorLocation[1]
            val anchorBottom = anchorTop + anchor.height
            val anchorCenterX = anchorLeft + anchor.width / 2
            val horizontalMin = windowRect.left + safeMargin
            val horizontalMax = windowRect.right - popupWidth - safeMargin
            val popupX = if (horizontalMin <= horizontalMax) {
                (anchorCenterX - popupWidth / 2).coerceIn(horizontalMin, horizontalMax)
            } else {
                horizontalMin
            }
            val availableBelow = windowRect.bottom - anchorBottom - yOffset
            val availableAbove = anchorTop - windowRect.top - yOffset
            val shouldShowAbove = popupHeight > availableBelow && availableAbove > availableBelow
            val verticalMin = windowRect.top + safeMargin
            val verticalMax = windowRect.bottom - popupHeight - safeMargin
            val popupY = if (verticalMin <= verticalMax) {
                val desiredY = if (shouldShowAbove) {
                    anchorTop - yOffset - popupHeight
                } else {
                    anchorBottom + yOffset
                }
                desiredY.coerceIn(verticalMin, verticalMax)
            } else {
                verticalMin
            }
            paletteScroll.scrollTo(0, 0)
            paletteScroll.isVerticalScrollBarEnabled = popupHeight < desiredHeight
            if (!palettePopup.isShowing) {
                palettePopup.showAtLocation(dialogView, Gravity.NO_GRAVITY, popupX, popupY)
            } else {
                palettePopup.update(popupX, popupY, popupWidth, popupHeight)
            }
            updateToolButtons()
        }

        fun hidePalette() {
            visiblePalette = null
            if (palettePopup.isShowing) {
                palettePopup.dismiss()
            } else {
                paletteCard.isGone = true
                penOptionsContainer.isGone = true
                eraserOptionsContainer.isGone = true
                canvasOptionsContainer.isGone = true
            }
            updateToolButtons()
        }

        palettePopup.setOnDismissListener {
            visiblePalette = null
            paletteCard.isGone = true
            penOptionsContainer.isGone = true
            eraserOptionsContainer.isGone = true
            canvasOptionsContainer.isGone = true
            updateToolButtons()
        }

        fun showHandwritingTextInput(targetX: Float, targetY: Float) {
            val guideLineHeightPx = (28 * density).roundToInt().coerceAtLeast(1)
            val keyboardCanvasWidth = (360 * density).roundToInt()
            val keyboardCanvasHeight = (180 * density).roundToInt()
            val bufferWidth = (1400 * density).roundToInt()
            val bufferHeight = (900 * density).roundToInt()
            val bufferBitmap = Bitmap.createBitmap(bufferWidth, bufferHeight, Bitmap.Config.ARGB_8888)
            val bufferCanvas = Canvas(bufferBitmap)
            bufferCanvas.drawColor(Color.TRANSPARENT, PorterDuff.Mode.SRC)
            val bufferPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.DITHER_FLAG)
            val accentColor = Color.parseColor("#6D4BD8")
            val softAccentColor = Color.parseColor("#F3EEFF")
            val borderColor = Color.parseColor("#E4E1EC")
            val textPrimaryColor = Color.parseColor("#171A2A")
            val textSecondaryColor = ColorUtils.setAlphaComponent(textPrimaryColor, 0xAA)
            val surfaceColor = Color.WHITE
            val controlHeight = (56 * density).roundToInt()

            fun roundedDrawable(
                @ColorInt fillColor: Int,
                @ColorInt strokeColor: Int = Color.TRANSPARENT,
                strokeDp: Float = 0f,
                radiusDp: Float = 18f
            ): GradientDrawable = GradientDrawable().apply {
                setColor(fillColor)
                cornerRadius = radiusDp * density
                if (strokeDp > 0f) {
                    setStroke((strokeDp * density).roundToInt().coerceAtLeast(1), strokeColor)
                }
            }

            fun sectionLabel(text: CharSequence): TextView = TextView(this).apply {
                this.text = text
                textSize = 15f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(textPrimaryColor)
            }

            var cursorX = 0f
            var cursorY = 0f
            val spaceWidth = guideLineHeightPx * 0.75f
            val bufferLineHeight = guideLineHeightPx * 1.4f
            var bufferBounds: RectF? = null
            var hasBufferedText = false
            var selectedInsertSizePx = prefs
                .getFloat(KEY_HANDWRITING_TEXT_INSERT_SIZE_PX, cardFontSizeSp)
                .coerceIn(8f, 48f)

            val insertionPreview = object : View(this) {
                private val previewBackgroundPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.parseColor("#FBFAFF")
                    style = Paint.Style.FILL
                }
                private val previewBorderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = borderColor
                    style = Paint.Style.STROKE
                    strokeWidth = 1.5f * density
                }
                private val previewMarkerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = accentColor
                    style = Paint.Style.STROKE
                    strokeWidth = 2f * density
                    strokeCap = Paint.Cap.ROUND
                }
                private val previewFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(accentColor, 0x22)
                    style = Paint.Style.FILL
                }
                private val previewFlowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = ColorUtils.setAlphaComponent(accentColor, 0x30)
                    style = Paint.Style.FILL
                }

                init {
                    contentDescription = getString(R.string.handwriting_text_insertion_preview)
                    layoutParams = LinearLayout.LayoutParams(
                        ViewGroup.LayoutParams.MATCH_PARENT,
                        (128 * density).roundToInt()
                    )
                }

                override fun onDraw(canvas: Canvas) {
                    super.onDraw(canvas)
                    val padding = 8f * density
                    val availableWidth = (width - padding * 2).coerceAtLeast(1f)
                    val availableHeight = (height - padding * 2).coerceAtLeast(1f)
                    val previewRect = RectF(padding, padding, padding + availableWidth, padding + availableHeight)
                    val radius = 10f * density
                    val viewportBitmap = handwritingView.exportInsertionViewportBitmap(
                        markerX = targetX,
                        markerY = targetY,
                        outputWidth = previewRect.width().roundToInt().coerceAtLeast(1),
                        outputHeight = previewRect.height().roundToInt().coerceAtLeast(1)
                    )
                    if (viewportBitmap != null) {
                        canvas.drawBitmap(viewportBitmap, null, previewRect, null)
                        viewportBitmap.recycle()
                    } else {
                        canvas.drawRoundRect(previewRect, radius, radius, previewBackgroundPaint)
                    }
                    canvas.drawRoundRect(previewRect, radius, radius, previewBorderPaint)
                    val bounds = bufferBounds
                    if (viewportBitmap != null && bounds != null && handwritingView.width > 0) {
                        val viewportScale = previewRect.width() / handwritingView.width.toFloat()
                        val viewportHeight = previewRect.height() / viewportScale
                        val viewportTop = (targetY - viewportHeight / 2f).coerceIn(
                            0f,
                            (handwritingView.height - viewportHeight).coerceAtLeast(0f)
                        )
                        val insertScale = selectedInsertSizePx / guideLineHeightPx.toFloat()
                        val paddingPx = (guideLineHeightPx * 0.2f).roundToInt().coerceAtLeast(2)
                        val src = Rect(
                            (bounds.left - paddingPx).roundToInt().coerceAtLeast(0),
                            (bounds.top - paddingPx).roundToInt().coerceAtLeast(0),
                            (bounds.right + paddingPx).roundToInt().coerceAtMost(bufferWidth),
                            (bounds.bottom + paddingPx).roundToInt().coerceAtMost(bufferHeight)
                        )
                        val destLeft = previewRect.left + targetX * viewportScale
                        val destTop = previewRect.top + (targetY - viewportTop) * viewportScale
                        val dest = RectF(
                            destLeft,
                            destTop,
                            destLeft + src.width() * insertScale * viewportScale,
                            destTop + src.height() * insertScale * viewportScale
                        )
                        canvas.save()
                        canvas.clipRect(previewRect)
                        canvas.drawBitmap(bufferBitmap, src, dest, bufferPaint)
                        canvas.restore()
                    }
                    if (viewportBitmap != null) return
                    val markerX = previewRect.left + 20f * density
                    val markerY = previewRect.centerY()
                    val markerRadius = 7f * density
                    val lineHeight = 10f * density
                    val lineGap = 4f * density
                    val flowRight = previewRect.right - 8f * density
                    val flowBottom = previewRect.bottom - 8f * density
                    var flowTop = previewRect.top + 10f * density
                    val flowLeft = markerX + markerRadius * 2.2f
                    repeat(3) { index ->
                        if (flowTop + lineHeight <= flowBottom && markerX < flowRight) {
                            val lineRight = if (index < 2) flowRight else flowLeft + (flowRight - flowLeft) * 0.62f
                            canvas.drawRoundRect(
                                RectF(flowLeft, flowTop, lineRight, flowTop + lineHeight),
                                lineHeight / 2f,
                                lineHeight / 2f,
                                previewFlowPaint
                            )
                            flowTop += lineHeight + lineGap
                        }
                    }
                    canvas.drawCircle(markerX, markerY, markerRadius * 1.8f, previewFillPaint)
                    canvas.drawCircle(markerX, markerY, markerRadius, previewMarkerPaint)
                    canvas.drawLine(markerX - markerRadius * 1.7f, markerY, markerX + markerRadius * 1.7f, markerY, previewMarkerPaint)
                    canvas.drawLine(markerX, markerY - markerRadius * 1.7f, markerX, markerY + markerRadius * 1.7f, previewMarkerPaint)
                }
            }
            val editor = HandwritingView(this).apply {
                setCanvasSize(keyboardCanvasWidth, keyboardCanvasHeight)
                setCanvasBackgroundColor(Color.WHITE)
                setPaperStyle(HandwritingPaperStyle.RULED)
                setBrushColor(selectedBrushColor.color)
                setBrushSizeDp(selectedBrushSize)
                setPenType(selectedPenType)
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    keyboardCanvasHeight
                )
            }
            val placeholder = TextView(this).apply {
                text = getString(R.string.handwriting_text_placeholder)
                textSize = 18f
                setTextColor(ColorUtils.setAlphaComponent(Color.BLACK, 0x66))
                setPadding((18 * density).roundToInt(), (14 * density).roundToInt(), 0, 0)
            }
            val editorFrame = FrameLayout(this).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    keyboardCanvasHeight
                )
                background = roundedDrawable(surfaceColor, borderColor, 1f, 14f)
                clipToOutline = true
                addView(editor)
                addView(placeholder)
            }
            val insertSizeValue = TextView(this)
            val insertSizeSlider = Slider(this).apply {
                valueFrom = 8f
                valueTo = 48f
                stepSize = 1f
                value = selectedInsertSizePx.coerceIn(valueFrom, valueTo)
            }
            fun updateInsertSizeLabel() {
                selectedInsertSizePx = insertSizeSlider.value
                insertSizeValue.text = getString(R.string.handwriting_text_insert_size_value_short, insertSizeSlider.value)
                prefs.edit().putFloat(KEY_HANDWRITING_TEXT_INSERT_SIZE_PX, selectedInsertSizePx).apply()
                insertionPreview.invalidate()
            }
            updateInsertSizeLabel()
            insertSizeSlider.addOnChangeListener { _, _, _ -> updateInsertSizeLabel() }
            val keyboardHint = TextView(this).apply {
                text = getString(R.string.handwriting_text_keyboard_hint)
                textSize = 13f
                setTextColor(textSecondaryColor)
                setPadding(0, 0, 0, (8 * density).roundToInt())
            }
            val flowHint = TextView(this).apply {
                text = getString(R.string.handwriting_text_flow_hint)
                textSize = 13f
                setTextColor(textSecondaryColor)
                setPadding(0, 0, 0, (8 * density).roundToInt())
            }
            val insertionPointLabel = TextView(this).apply {
                text = getString(R.string.handwriting_text_insertion_point, targetX, targetY)
                textSize = 12f
                setTextColor(accentColor)
                setPadding(0, 0, 0, (8 * density).roundToInt())
            }
            val autoCommitStatus = TextView(this).apply {
                text = getString(R.string.handwriting_text_auto_commit_waiting)
                textSize = 12f
                setTextColor(textSecondaryColor)
                setPadding(0, (8 * density).roundToInt(), 0, (8 * density).roundToInt())
            }
            val headerIcon = TextView(this).apply {
                text = "⌖"
                textSize = 26f
                gravity = Gravity.CENTER
                setTextColor(accentColor)
                background = roundedDrawable(softAccentColor, radiusDp = 26f)
            }
            val closeButton = MaterialButton(this).apply {
                text = "×"
                textSize = 30f
                isAllCaps = false
                minWidth = (48 * density).roundToInt()
                minHeight = (48 * density).roundToInt()
                backgroundTintList = ColorStateList.valueOf(Color.TRANSPARENT)
                setTextColor(textSecondaryColor)
                insetTop = 0
                insetBottom = 0
            }
            val headerText = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                addView(TextView(this@MainActivity).apply {
                    text = getString(R.string.handwriting_tool_text)
                    textSize = 20f
                    typeface = Typeface.DEFAULT_BOLD
                    setTextColor(textPrimaryColor)
                })
                addView(TextView(this@MainActivity).apply {
                    text = getString(R.string.handwriting_text_insert_subtitle)
                    textSize = 14f
                    setTextColor(textSecondaryColor)
                })
            }
            val header = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(headerIcon, LinearLayout.LayoutParams((48 * density).roundToInt(), (48 * density).roundToInt()))
                addView(headerText, LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    marginStart = (14 * density).roundToInt()
                })
                addView(closeButton, LinearLayout.LayoutParams((48 * density).roundToInt(), (48 * density).roundToInt()))
            }
            val previewLabel = sectionLabel(getString(R.string.handwriting_text_preview_label))
            val writeHeader = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(sectionLabel(getString(R.string.handwriting_text_write_label)), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                addView(TextView(this@MainActivity).apply {
                    text = getString(R.string.handwriting_text_guide_label)
                    textSize = 14f
                    setTextColor(textSecondaryColor)
                })
            }
            val sizeHeader = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                addView(sectionLabel(getString(R.string.handwriting_text_insert_size_label)), LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f))
                addView(insertSizeValue)
            }
            val canvasHint = TextView(this).apply {
                text = getString(R.string.handwriting_text_canvas_hint)
                textSize = 14f
                setTextColor(textSecondaryColor)
                setPadding(0, (8 * density).roundToInt(), 0, (12 * density).roundToInt())
            }
            val backToCanvasButton = MaterialButton(this).apply {
                text = getString(R.string.handwriting_text_write_on_canvas_action)
                isAllCaps = false
                textSize = 16f
                setTextColor(textPrimaryColor)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F4F2F7"))
                cornerRadius = (16 * density).roundToInt()
            }
            val cancelTextButton = MaterialButton(this).apply {
                text = getString(android.R.string.cancel)
                isAllCaps = false
                textSize = 16f
                setTextColor(textPrimaryColor)
                backgroundTintList = ColorStateList.valueOf(Color.parseColor("#F4F2F7"))
                cornerRadius = (16 * density).roundToInt()
            }
            val saveTextButton = MaterialButton(this).apply {
                text = getString(R.string.dialog_save)
                isAllCaps = false
                textSize = 16f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(accentColor)
                cornerRadius = (16 * density).roundToInt()
            }
            val clipboardText = (getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager)
                ?.primaryClip
                ?.takeIf { clip -> clip.itemCount > 0 }
                ?.getItemAt(0)
                ?.coerceToText(this)
                ?.toString()
                .orEmpty()
            val pasteTextInput = EditText(this).apply {
                setText(clipboardText)
                hint = getString(R.string.handwriting_text_paste_hint)
                minLines = 2
                maxLines = 4
                inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_MULTI_LINE or InputType.TYPE_TEXT_FLAG_CAP_SENTENCES
                setTextColor(textPrimaryColor)
                setHintTextColor(textSecondaryColor)
                background = roundedDrawable(Color.WHITE, borderColor, 1f, 14f)
                setPadding(
                    (14 * density).roundToInt(),
                    (10 * density).roundToInt(),
                    (14 * density).roundToInt(),
                    (10 * density).roundToInt()
                )
            }
            val pasteTextButton = MaterialButton(this).apply {
                text = getString(R.string.handwriting_text_paste_action)
                isAllCaps = false
                textSize = 16f
                setTextColor(Color.WHITE)
                backgroundTintList = ColorStateList.valueOf(accentColor)
                cornerRadius = (16 * density).roundToInt()
            }
            val recognizeTextButton = MaterialButton(this).apply {
                text = getString(R.string.handwriting_text_recognize_action)
                isAllCaps = false
                textSize = 16f
                setTextColor(accentColor)
                backgroundTintList = ColorStateList.valueOf(ColorUtils.setAlphaComponent(accentColor, 0x18))
                cornerRadius = (16 * density).roundToInt()
            }
            val footerActions = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                addView(cancelTextButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, controlHeight))
            }
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                background = roundedDrawable(surfaceColor, radiusDp = 24f)
                setPadding(
                    (24 * density).roundToInt(),
                    (20 * density).roundToInt(),
                    (24 * density).roundToInt(),
                    (20 * density).roundToInt()
                )
                addView(header)
                addView(insertionPointLabel)
                addView(canvasHint)
                addView(backToCanvasButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, controlHeight).apply {
                    bottomMargin = (12 * density).roundToInt()
                })
                addView(sizeHeader)
                addView(insertSizeSlider)
                addView(sectionLabel(getString(R.string.handwriting_text_paste_label)))
                addView(pasteTextInput, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT).apply {
                    bottomMargin = (8 * density).roundToInt()
                })
                addView(pasteTextButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, controlHeight).apply {
                    bottomMargin = (8 * density).roundToInt()
                })
                addView(recognizeTextButton, LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, controlHeight).apply {
                    bottomMargin = (12 * density).roundToInt()
                })
                addView(footerActions)
            }
            var commitRunnable: Runnable? = null
            var editorStrokeActive = false
            val inputDialog = AlertDialog.Builder(this)
                .setView(container)
                .create()
                .apply {
                    setOnShowListener {
                        window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
                        window?.setLayout(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.WRAP_CONTENT
                        )
                        fun updateBufferPreview() {
                            insertionPreview.invalidate()
                        }
                        fun updateEditorActions() {
                            val hasInput = editor.hasDrawing()
                            placeholder.isGone = hasInput
                            saveTextButton.isEnabled = hasInput || hasBufferedText
                            saveTextButton.alpha = if (hasInput || hasBufferedText) 1f else 0.45f
                        }
                        fun moveToNextLine() {
                            cursorX = 0f
                            cursorY += bufferLineHeight
                        }
                        fun cancelAutoCommit() {
                            commitRunnable?.let(editor::removeCallbacks)
                            commitRunnable = null
                        }
                        fun commitKeyboardStrokes(addTrailingSpace: Boolean): Boolean {
                            if (editorStrokeActive) return false
                            if (editor.contentBounds() == null) return false
                            val groupBitmap = editor.exportContentBitmapScaled(1f, 0) ?: return false
                            if (cursorX > 0f && cursorX + groupBitmap.width > bufferWidth) {
                                moveToNextLine()
                            }
                            if (cursorY + groupBitmap.height > bufferHeight) {
                                groupBitmap.recycle()
                                return false
                            }
                            bufferCanvas.drawBitmap(groupBitmap, cursorX, cursorY, bufferPaint)
                            val groupBounds = RectF(cursorX, cursorY, cursorX + groupBitmap.width, cursorY + groupBitmap.height)
                            bufferBounds = bufferBounds?.apply { union(groupBounds) } ?: groupBounds
                            cursorX = groupBounds.right + if (addTrailingSpace) spaceWidth else 0f
                            hasBufferedText = true
                            groupBitmap.recycle()
                            editor.clear()
                            updateBufferPreview()
                            updateEditorActions()
                            autoCommitStatus.text = getString(R.string.handwriting_text_auto_commit_buffered)
                            return true
                        }
                        fun scheduleAutoCommit() {
                            if (editorStrokeActive) return
                            cancelAutoCommit()
                            autoCommitStatus.text = getString(R.string.handwriting_text_auto_commit_pending)
                            commitRunnable = Runnable {
                                if (editorStrokeActive) {
                                    scheduleAutoCommit()
                                } else if (!commitKeyboardStrokes(addTrailingSpace = true)) {
                                    autoCommitStatus.text = getString(R.string.handwriting_text_auto_commit_waiting)
                                }
                            }.also { editor.postDelayed(it, 2_000L) }
                        }
                        editor.setOnStrokeActiveListener { active ->
                            editorStrokeActive = active
                            if (active) {
                                cancelAutoCommit()
                                autoCommitStatus.text = getString(R.string.handwriting_text_auto_commit_waiting)
                                updateBufferPreview()
                            } else if (editor.hasDrawing()) {
                                updateBufferPreview()
                                scheduleAutoCommit()
                            }
                        }
                        editor.setOnStrokePreviewChangedListener {
                            updateBufferPreview()
                        }
                        editor.setOnContentChangedListener {
                            updateEditorActions()
                            updateBufferPreview()
                            if (editor.hasDrawing() && !editorStrokeActive) scheduleAutoCommit()
                        }
                        updateEditorActions()
                        updateBufferPreview()
                        closeButton.setOnClickListener { dismiss() }
                        cancelTextButton.setOnClickListener { dismiss() }
                        backToCanvasButton.setOnClickListener { dismiss() }
                        pasteTextButton.setOnClickListener {
                            val typedText = pasteTextInput.text?.toString().orEmpty()
                            if (handwritingView.placeTextBlock(
                                    text = typedText,
                                    x = targetX,
                                    y = targetY,
                                    color = selectedBrushColor.color,
                                    textSizePx = insertSizeSlider.value.coerceAtLeast(8f)
                                )
                            ) {
                                updateHistoryButtons()
                                dismiss()
                            }
                        }
                        recognizeTextButton.setOnClickListener {
                            val ink = handwritingView.recognitionInk()
                            if (ink == null) {
                                snackbar(getString(R.string.handwriting_text_recognize_empty))
                                return@setOnClickListener
                            }
                            recognizeTextButton.isEnabled = false
                            recognizeTextButton.text = getString(R.string.handwriting_text_recognize_downloading)
                            lifecycleScope.launch {
                                val recognized = recognizeHandwritingInk(ink)
                                recognizeTextButton.isEnabled = true
                                recognizeTextButton.text = getString(R.string.handwriting_text_recognize_action)
                                if (recognized.isNullOrBlank()) {
                                    snackbar(getString(R.string.handwriting_text_recognize_failed))
                                } else {
                                    pasteTextInput.setText(recognized)
                                    pasteTextInput.setSelection(pasteTextInput.text?.length ?: 0)
                                }
                            }
                        }
                        saveTextButton.setOnClickListener {
                            cancelAutoCommit()
                            commitKeyboardStrokes(addTrailingSpace = false)
                            val bounds = bufferBounds
                            if (bounds == null || !hasBufferedText) {
                                updateEditorActions()
                                return@setOnClickListener
                            }
                            val insertSizePx = insertSizeSlider.value.coerceAtLeast(1f)
                            val scale = insertSizePx / guideLineHeightPx.toFloat()
                            val paddingPx = (guideLineHeightPx * 0.2f).roundToInt().coerceAtLeast(2)
                            val src = Rect(
                                (bounds.left - paddingPx).roundToInt().coerceAtLeast(0),
                                (bounds.top - paddingPx).roundToInt().coerceAtLeast(0),
                                (bounds.right + paddingPx).roundToInt().coerceAtMost(bufferWidth),
                                (bounds.bottom + paddingPx).roundToInt().coerceAtMost(bufferHeight)
                            )
                            val bitmap = Bitmap.createBitmap(
                                max(1, (src.width() * scale).roundToInt()),
                                max(1, (src.height() * scale).roundToInt()),
                                Bitmap.Config.ARGB_8888
                            )
                            Canvas(bitmap).drawBitmap(bufferBitmap, src, Rect(0, 0, bitmap.width, bitmap.height), bufferPaint)
                            val scaledBounds = RectF(
                                0f,
                                0f,
                                src.width() * scale,
                                src.height() * scale
                            )
                            handwritingView.insertBitmapAt(
                                bitmap = bitmap,
                                x = targetX,
                                y = targetY,
                                insertSizePx = insertSizePx,
                                lineHeightPx = insertSizePx * 1.4f,
                                bounds = scaledBounds,
                                scale = scale
                            )
                            bitmap.recycle()
                            updateHistoryButtons()
                            dismiss()
                        }
                    }
                    setOnDismissListener {
                        commitRunnable?.let(editor::removeCallbacks)
                        handwritingView.clearTextInsertionPreview()
                    }
                }
            inputDialog.show()
        }

        handwritingView.setOnTextInsertionTapListener { x, y ->
            showHandwritingTextInput(x, y)
        }

        setDrawingTool(selectedDrawingTool)
        hidePalette()

        penButton.setOnClickListener { view ->
            setDrawingTool(HandwritingDrawingTool.PEN)
            if (visiblePalette == HandwritingPaletteSection.PEN) {
                hidePalette()
            } else {
                showPalette(HandwritingPaletteSection.PEN, view)
            }
        }

        eraserButton.setOnClickListener { view ->
            setDrawingTool(HandwritingDrawingTool.ERASER)
            if (visiblePalette == HandwritingPaletteSection.ERASER) {
                hidePalette()
            } else {
                showPalette(HandwritingPaletteSection.ERASER, view)
            }
        }

        textButton.setOnClickListener {
            hidePalette()
            setDrawingTool(HandwritingDrawingTool.TEXT)
        }

        lassoButton.setOnClickListener {
            hidePalette()
            setDrawingTool(HandwritingDrawingTool.LASSO)
        }

        if (!extras.disableCanvasPalette) {
            canvasButton.setOnClickListener { view ->
                if (visiblePalette == HandwritingPaletteSection.CANVAS) {
                    hidePalette()
                } else {
                    showPalette(HandwritingPaletteSection.CANVAS, view)
                }
            }
        }
        updateHistoryButtons()

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .create()

        dialog.setOnShowListener {
            dialog.window?.setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            dialog.window?.setLayout(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
            )
            cancelButton.setOnClickListener { dialog.dismiss() }
            deleteButton.isVisible = onDelete != null
            onDelete?.let { deleteCallback ->
                deleteButton.setOnClickListener {
                    deleteCallback()
                    dialog.dismiss()
                }
            }
            doneButton.setOnClickListener {
                val exportBitmap = handwritingView.exportBitmap()
                if (exportBitmap == null) {
                    snackbar(getString(R.string.snackbar_handwriting_save_failed))
                    return@setOnClickListener
                }
                val options = HandwritingOptions(
                    backgroundColor = selectedPaperColor.color,
                    brushColor = selectedBrushColor.color,
                    brushSizeDp = selectedBrushSize,
                    canvasWidth = selectedSize.width,
                    canvasHeight = selectedSize.height,
                    format = selectedFormat,
                    paperStyle = selectedPaperStyle,
                    penType = selectedPenType,
                    eraserSizeDp = selectedEraserSize,
                    eraserType = selectedEraserType
                )
                val handledByExtras = extras.onSaveBitmap?.invoke(exportBitmap, options) == true
                if (handledByExtras) {
                    exportBitmap.recycle()
                    persistHandwritingDefaults(options, selectedPalette, selectedDrawingTool)
                    dialog.dismiss()
                    return@setOnClickListener
                }
                val editLayerBitmap = handwritingView.exportEditLayerBitmap()
                val placedImageSnapshot = handwritingView.placedImageSnapshot()
                val saved = saveHandwritingContent(exportBitmap, options, existing, editLayerBitmap, placedImageSnapshot)
                editLayerBitmap?.recycle()
                placedImageSnapshot?.bitmap?.recycle()
                exportBitmap.recycle()
                if (saved == null) {
                    snackbar(getString(R.string.snackbar_handwriting_save_failed))
                    return@setOnClickListener
                }
                persistHandwritingDefaults(options, selectedPalette, selectedDrawingTool)
                onSave(saved)
                dialog.dismiss()
            }
        }

        dialog.setOnDismissListener {
            pendingHandwritingImageInsert = null
            if (palettePopup.isShowing) {
                palettePopup.dismiss()
            }
        }

        dialog.show()
    }

    private fun launchPicker() {
        if (isPhotoPickerAvailable()) {
            pickImages.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            openDocs.launch(arrayOf("image/*"))
        }
    }

    private fun startImageCardPicker(request: ImageCardRequest) {
        pendingImageCardRequest = request
        if (isPhotoPickerAvailable()) {
            pickImageCard.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            openImageCard.launch(arrayOf("image/*"))
        }
    }

    private fun handlePdfCardResult(uri: Uri?) {
        val flowId = pendingPdfImportFlowId
        pendingPdfImportFlowId = null
        if (flowId == null) return
        if (uri == null) {
            snackbar(getString(R.string.snackbar_no_pdf_selected))
            return
        }
        persistReadPermission(uri)
        preparePdfImport(flowId, uri)
    }

    private fun preparePdfImport(flowId: Long, uri: Uri) {
        lifecycleScope.launch {
            val pageCountResult = withContext(Dispatchers.IO) { countPdfPages(uri) }
            val pageCount = pageCountResult.getOrElse {
                Log.w(TAG, "Failed to open PDF $uri", it)
                snackbar(getString(R.string.snackbar_pdf_import_failed))
                return@launch
            }
            if (pageCount <= 0) {
                snackbar(getString(R.string.snackbar_pdf_import_empty))
                return@launch
            }
            if (pageCount >= LARGE_PDF_PAGE_WARNING_THRESHOLD) {
                showLargePdfImportConfirmation(flowId, uri, pageCount)
            } else {
                addPdfPagesToFlow(flowId, uri, pageCount)
            }
        }
    }

    private fun showLargePdfImportConfirmation(flowId: Long, uri: Uri, pageCount: Int) {
        AlertDialog.Builder(this)
            .setTitle(getString(R.string.dialog_large_pdf_import_title))
            .setMessage(getString(R.string.dialog_large_pdf_import_message, pageCount))
            .setPositiveButton(R.string.dialog_large_pdf_import_positive) { _, _ ->
                addPdfPagesToFlow(flowId, uri, pageCount)
            }
            .setNegativeButton(android.R.string.cancel, null)
            .show()
    }

    private fun countPdfPages(uri: Uri): Result<Int> = runCatching {
        contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
            PdfRenderer(descriptor).use { renderer -> renderer.pageCount }
        } ?: 0
    }

    private fun handleImageCardResult(uri: Uri?) {
        val request = pendingImageCardRequest
        pendingImageCardRequest = null
        if (request == null) return
        if (uri == null) {
            snackbar(getString(R.string.snackbar_no_photo_selected))
            return
        }
        persistReadPermission(uri)
        when (request) {
            is ImageCardRequest.Create -> addImageCardToFlow(request.flowId, uri)
            is ImageCardRequest.Replace -> replaceImageOnCard(request.flowId, request.cardId, uri)
        }
    }

    private fun addImageCardToFlow(flowId: Long, uri: Uri) {
        val flow = flows.firstOrNull { it.id == flowId } ?: return
        val cardId = nextCardId++
        val image = buildCardImage(uri, cardId = cardId)
        if (image == null) {
            snackbar(getString(R.string.image_card_copy_failed))
            return
        }
        val card = CardItem(
            id = cardId,
            title = "",
            snippet = "",
            image = image,
            updatedAt = System.currentTimeMillis()
        )
        flow.cards.add(0, card)
        flowShuffleStates[flow.id]?.originalOrder?.add(0, card.id)
        refreshFlow(flow, scrollToTop = true)
        saveState()
        analyzeImageCardText(flow, card)
        snackbar(getString(R.string.snackbar_added_image_card))
    }

    private fun addPdfPagesToFlow(flowId: Long, uri: Uri, pageCount: Int) {
        val flow = flows.firstOrNull { it.id == flowId } ?: return
        val displayName = queryDisplayName(uri)
            ?.substringBeforeLast('.')
            ?.takeIf { it.isNotBlank() }
            ?: getString(R.string.pdf_card_default_title)

        lifecycleScope.launch {
            val progressUi = showOperationProgressDialog(
                title = getString(R.string.menu_add_pdf_card),
                message = getString(R.string.pdf_import_progress_pages_message, 0, pageCount),
                indeterminate = false
            )
            val result = try {
                withContext(Dispatchers.IO) {
                    renderPdfPagesToImages(uri, pageCount) { done, total ->
                        runOnUiThread {
                            updateOperationProgress(
                                progressUi,
                                message = getString(R.string.pdf_import_progress_pages_message, done, total),
                                current = done,
                                total = total
                            )
                        }
                    }
                }
            } finally {
                progressUi.dismiss()
            }

            val renderedPages = result.getOrElse {
                Log.w(TAG, "Failed to import PDF $uri", it)
                snackbar(getString(R.string.snackbar_pdf_import_failed))
                return@launch
            }
            if (renderedPages.isEmpty()) {
                snackbar(getString(R.string.snackbar_pdf_import_empty))
                return@launch
            }
            val now = System.currentTimeMillis()
            val cards = renderedPages.map { rendered ->
                CardItem(
                    id = nextCardId++,
                    title = getString(R.string.pdf_card_page_title, displayName, rendered.pageNumber),
                    snippet = "",
                    image = CardImage(Uri.fromFile(rendered.file), PDF_PAGE_IMAGE_MIME_TYPE, ownedByApp = true),
                    updatedAt = now
                )
            }
            flow.cards.addAll(0, cards)
            flowShuffleStates[flow.id]?.originalOrder?.addAll(0, cards.map { it.id })
            refreshFlow(flow, scrollToTop = true)
            saveState()
            analyzePdfImageCardsText(flow, cards)
            snackbar(resources.getQuantityString(R.plurals.snackbar_added_pdf_pages, cards.size, cards.size))
        }
    }

    private fun renderPdfPagesToImages(
        uri: Uri,
        expectedPageCount: Int,
        onProgress: (done: Int, total: Int) -> Unit
    ): Result<List<RenderedPdfPage>> = runCatching {
        val createdFiles = mutableListOf<File>()
        try {
            contentResolver.openFileDescriptor(uri, "r")?.use { descriptor ->
                PdfRenderer(descriptor).use { renderer ->
                    val total = renderer.pageCount
                    if (total <= 0) return@use emptyList<RenderedPdfPage>()
                    val progressTotal = max(expectedPageCount, total)
                    onProgress(0, progressTotal)
                    (0 until total).map { pageIndex ->
                        val file = File(filesDir, "pdf_page_${System.currentTimeMillis()}_${UUID.randomUUID()}.png")
                        createdFiles += file
                        renderer.openPage(pageIndex).use { page ->
                            renderPdfPageToFile(page, file)
                        }
                        onProgress(pageIndex + 1, progressTotal)
                        RenderedPdfPage(pageNumber = pageIndex + 1, file = file)
                    }
                }
            } ?: emptyList()
        } catch (e: Exception) {
            createdFiles.forEach { file -> runCatching { file.delete() } }
            throw e
        }
    }

    private fun renderPdfPageToFile(page: PdfRenderer.Page, file: File) {
        val scale = calculatePdfRenderScale(page.width, page.height)
        val bitmap = Bitmap.createBitmap(
            (page.width * scale).roundToInt().coerceAtLeast(1),
            (page.height * scale).roundToInt().coerceAtLeast(1),
            Bitmap.Config.ARGB_8888
        )
        try {
            bitmap.eraseColor(Color.WHITE)
            page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
            FileOutputStream(file).use { out ->
                if (!bitmap.compress(PDF_PAGE_IMAGE_COMPRESS_FORMAT, PDF_PAGE_IMAGE_COMPRESS_QUALITY, out)) {
                    error("Unable to encode PDF page")
                }
                out.flush()
                runCatching { out.fd.sync() }
            }
            BackgroundImageLoader.invalidate(Uri.fromFile(file))
        } catch (e: Exception) {
            runCatching { file.delete() }
            throw e
        } finally {
            bitmap.recycle()
        }
    }

    private fun calculatePdfRenderScale(width: Int, height: Int): Float {
        val maxDimension = max(width, height).coerceAtLeast(1)
        val fitScale = PDF_PAGE_IMAGE_MAX_DIMENSION_PX / maxDimension.toFloat()
        return min(PDF_PAGE_IMAGE_BASE_SCALE, fitScale).coerceAtLeast(1f)
    }

    private fun analyzePdfImageCardsText(flow: CardFlow, cards: List<CardItem>) {
        lifecycleScope.launch {
            var hasChanges = false
            cards.forEachIndexed { index, card ->
                val image = card.image ?: return@forEachIndexed
                val recognized = recognizeTextFromImage(image)
                if (!recognized.isNullOrBlank() && recognized != card.recognizedText) {
                    card.recognizedText = recognized
                    card.updatedAt = System.currentTimeMillis()
                    hasChanges = true
                }
                val completed = index + 1
                if (hasChanges && completed % PDF_OCR_SAVE_BATCH_SIZE == 0) {
                    refreshFlow(flow, scrollToTop = false)
                    saveState()
                    hasChanges = false
                }
            }
            if (hasChanges) {
                refreshFlow(flow, scrollToTop = false)
                saveState()
            }
            if (flowSearchQueryNormalized.isNotEmpty()) {
                updateFlowSearchResults(restoreStateWhenCleared = false)
            }
        }
    }

    private fun replaceImageOnCard(flowId: Long, cardId: Long, uri: Uri) {
        val flow = flows.firstOrNull { it.id == flowId } ?: return
        val card = flow.cards.firstOrNull { it.id == cardId } ?: return
        val image = buildCardImage(uri, card.image, cardId = card.id)
        if (image == null) {
            snackbar(getString(R.string.image_card_copy_failed))
            return
        }
        card.image = image
        card.recognizedText = null
        card.updatedAt = System.currentTimeMillis()
        refreshFlow(flow, scrollToTop = false)
        saveState()
        analyzeImageCardText(flow, card)
        snackbar(getString(R.string.snackbar_image_card_updated))
    }

    private fun buildCardImage(uri: Uri, existing: CardImage? = null, cardId: Long? = null): CardImage? {
        val mimeType = contentResolver.getType(uri)
        val extension = resolveImageExtension(mimeType)
        val targetFile = resolveCardImageFile(existing, extension, cardId)
        val copied = copyImageToOwnedFile(uri, targetFile)
        if (!copied) return null
        BackgroundImageLoader.invalidate(Uri.fromFile(targetFile))
        return CardImage(Uri.fromFile(targetFile), mimeType ?: existing?.mimeType, ownedByApp = true)
    }

    private fun analyzeImageCardText(
        flow: CardFlow,
        card: CardItem,
        refreshOnComplete: Boolean = true,
        persistOnComplete: Boolean = true
    ) {
        val image = card.image ?: return
        lifecycleScope.launch {
            val recognized = recognizeTextFromImage(image)
            if (recognized.isNullOrBlank() || recognized == card.recognizedText) return@launch
            card.recognizedText = recognized
            card.updatedAt = System.currentTimeMillis()
            if (refreshOnComplete) refreshFlow(flow, scrollToTop = false)
            if (persistOnComplete) saveState()
            if (flowSearchQueryNormalized.isNotEmpty()) {
                updateFlowSearchResults(restoreStateWhenCleared = false)
            }
        }
    }

    private suspend fun recognizeHandwritingInk(ink: Ink): String? = withContext(Dispatchers.IO) {
        val modelIdentifier = DigitalInkRecognitionModelIdentifier.fromLanguageTag("en-US") ?: return@withContext null
        val model = DigitalInkRecognitionModel.builder(modelIdentifier).build()
        val remoteModelManager = RemoteModelManager.getInstance()
        try {
            val downloaded = Tasks.await(remoteModelManager.isModelDownloaded(model))
            if (!downloaded) {
                Tasks.await(remoteModelManager.download(model, DownloadConditions.Builder().build()))
            }
            val recognizer = DigitalInkRecognition.getClient(
                DigitalInkRecognizerOptions.builder(model).build()
            )
            try {
                val result = Tasks.await(recognizer.recognize(ink))
                result.candidates.firstOrNull()?.text?.trim()?.takeIf { it.isNotEmpty() }
            } finally {
                recognizer.close()
            }
        } catch (e: Exception) {
            Log.w("MainActivity", "Failed to recognize handwriting ink", e)
            null
        }
    }

    private suspend fun recognizeTextFromImage(image: CardImage): String? = withContext(Dispatchers.IO) {
        val bitmap = openImageInputStream(image)?.use { input ->
            BitmapFactory.decodeStream(input)
        } ?: return@withContext null

        try {
            val inputImage = InputImage.fromBitmap(bitmap, 0)
            val result = Tasks.await(textRecognizer.process(inputImage))
            result.text.trim().takeIf { it.isNotEmpty() }
        } catch (e: Exception) {
            Log.w("MainActivity", "Failed to recognize text for ${image.uri}", e)
            null
        } finally {
            bitmap.recycle()
        }
    }

    private fun indexExistingImageCardText() {
        flows.forEach { flow ->
            flow.cards.filter { it.image != null && it.recognizedText.isNullOrBlank() }
                .forEach { card ->
                    analyzeImageCardText(
                        flow,
                        card,
                        refreshOnComplete = false,
                        persistOnComplete = true
                    )
                }
        }
    }

    private fun resolveImageExtension(mimeType: String?): String =
        MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            ?.takeIf { it.isNotBlank() }
            ?: when (mimeType?.lowercase(Locale.ROOT)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }

    private fun resolveCardImageFile(existing: CardImage?, extension: String, cardId: Long?): File {
        val ownedFile = existing?.takeIf { it.ownedByApp }?.uri?.path?.let(::File)
        if (ownedFile != null && ownedFile.parentFile == filesDir) {
            return ownedFile
        }
        if (cardId != null) {
            return File(filesDir, "image_card_${cardId}.$extension")
        }
        return File(filesDir, "image_card_${System.currentTimeMillis()}_${UUID.randomUUID()}.$extension")
    }

    private fun copyImageToFile(uri: Uri, dest: File): Boolean = runCatching {
        openImageUriStream(uri)?.use { input ->
            FileOutputStream(dest).use { output ->
                val written = input.copyTo(output)
                output.flush()
                runCatching { output.fd.sync() }
                written > 0
            }
        } ?: false
    }.getOrDefault(false)

    private fun copyImageToOwnedFile(uri: Uri, target: File): Boolean {
        val temp = File.createTempFile("image_card_copy_", ".tmp", cacheDir)
        val copied = copyImageToFile(uri, temp)
        val validCopy = copied && isValidImageFile(temp)
        val applied = validCopy && replaceFile(temp, target)
        if (!applied) {
            runCatching { temp.delete() }
        }
        return applied
    }

    private fun replaceFile(source: File, target: File): Boolean {
        if (source == target) return source.exists()
        val renamed = source.renameTo(target)
        if (renamed) return true
        return runCatching {
            source.copyTo(target, overwrite = true)
            source.delete()
            true
        }.getOrDefault(false)
    }

    private fun writeBitmapToFile(file: File, bitmap: Bitmap, format: HandwritingFormat): Boolean = runCatching {
        FileOutputStream(file).use { out ->
            val quality = when (format) {
                HandwritingFormat.PNG -> 100
                HandwritingFormat.JPEG -> 95
                HandwritingFormat.WEBP -> 100
            }
            if (!bitmap.compress(format.compressFormat, quality, out)) return@runCatching false
            out.flush()
            runCatching { out.fd.sync() }
            true
        }
    }.getOrElse {
        runCatching { file.delete() }
        false
    }

    private fun saveAnnotatedImage(
        existing: CardImage,
        bitmap: Bitmap,
        format: HandwritingFormat,
        cardId: Long
    ): CardImage? {
        val targetFile = resolveCardImageFile(existing, format.extension, cardId)
        val temp = File.createTempFile("image_card_annotation_", ".tmp", cacheDir)
        val wroteBytes = writeBitmapToFile(temp, bitmap, format)
        val validSave = wroteBytes && isValidImageFile(temp)
        val applied = validSave && replaceFile(temp, targetFile)
        if (!applied) {
            runCatching { temp.delete() }
            return null
        }
        BackgroundImageLoader.invalidate(Uri.fromFile(targetFile))
        return CardImage(Uri.fromFile(targetFile), format.mimeType(), ownedByApp = true)
    }

    private fun isValidImageFile(file: File): Boolean {
        if (!file.exists() || file.length() <= 0) return false
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        FileInputStream(file).use { BitmapFactory.decodeStream(it, null, bounds) }
        val width = bounds.outWidth
        val height = bounds.outHeight
        if (width <= 0 || height <= 0) return false
        val targetMaxEdge = max(width, height).coerceAtMost(4096)
        val sample = computeSample(width, height, targetMaxEdge)
        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = sample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val bitmap = FileInputStream(file).use { BitmapFactory.decodeStream(it, null, decodeOptions) } ?: return false
        val hasPixels = bitmap.width > 0 && bitmap.height > 0
        if (!bitmap.isRecycled) {
            bitmap.recycle()
        }
        return hasPixels
    }

    private fun deleteOwnedImage(image: CardImage?) {
        if (image?.ownedByApp != true) return
        val path = image.uri.path ?: return
        runCatching { File(path).delete() }
    }

    private fun launchAppBackgroundPicker() {
        if (isPhotoPickerAvailable()) {
            pickAppBackground.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
        } else {
            openAppBackground.launch(arrayOf("image/*"))
        }
    }

    private fun handleAppBackgroundUri(uri: Uri) {
        persistReadPermission(uri)
        setAppBackground(BgImage.UriRef(uri))
        drawerLayout.closeDrawer(GravityCompat.START)
    }

    private fun persistReadPermission(uri: Uri) {
        try {
            contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        } catch (_: SecurityException) {
            // Provider did not grant persistable permissions (e.g. Photo Picker on API 34+).
        } catch (_: IllegalArgumentException) {
            // Uri cannot persist permissions; ignore since the grant isn't required in that case.
        }
    }

    private fun setupAppBackgroundPresets(container: GridLayout) {
        FlowWallpaperPreset.entries.forEachIndexed { index, preset ->
            val view = layoutInflater.inflate(R.layout.item_wallpaper_preset, container, false) as MaterialCardView
            view.layoutParams = (view.layoutParams as GridLayout.LayoutParams).apply {
                width = 0
                columnSpec = GridLayout.spec(index % 3, 1f)
                rowSpec = GridLayout.spec(index / 3)
                setGravity(Gravity.FILL_HORIZONTAL)
                bottomMargin = (8f * resources.displayMetrics.density).roundToInt()
            }
            view.contentDescription = getString(preset.titleRes)
            view.findViewById<TextView>(R.id.wallpaperPresetName).setText(preset.titleRes)
            view.findViewById<ImageView>(R.id.wallpaperPresetImage).setImageDrawable(preset.drawable(this))
            view.setOnClickListener {
                setAppBackground(null, preset = preset)
            }
            appBackgroundPresetViews[preset] = view
            container.addView(view)
        }
    }

    private fun updateAppBackgroundPresetSelection() {
        val builtIn = appBackground == null || appBackground == BgImage.Res(R.drawable.bg_app_cosmic_flow)
        appBackgroundPresetViews.forEach { (preset, view) ->
            val selected = builtIn && preset == appBackgroundPreset
            view.isSelected = selected
            view.strokeWidth = ((if (selected) 2f else 1f) * resources.displayMetrics.density).roundToInt()
            view.strokeColor = if (selected) Color.rgb(38, 132, 190) else Color.argb(64, 128, 128, 128)
        }
    }

    private fun setAppBackground(
        image: BgImage?,
        announce: Boolean = true,
        persist: Boolean = true,
        preset: FlowWallpaperPreset = FlowWallpaperPreset.BLUE
    ) {
        appBackground = image
        appBackgroundPreset = preset
        val applied = applyAppBackground()
        if (announce) {
            val message = when {
                image == null && preset == FlowWallpaperPreset.BLUE -> getString(R.string.snackbar_app_background_reset)
                applied -> getString(R.string.snackbar_app_background_updated)
                else -> getString(R.string.snackbar_app_background_failed)
            }
            snackbar(message)
        }
        if (persist) saveState()
    }

    private fun applyAppBackground(): Boolean {
        val defaultRes = R.drawable.bg_app_cosmic_flow
        val bg = appBackground
        val builtIn = bg == null || bg == BgImage.Res(defaultRes)
        applyAppBackgroundChrome(builtIn)
        updateAppBackgroundPresetSelection()
        if (bg == null || bg == BgImage.Res(defaultRes)) {
            rootLayout.background = appBackgroundPreset.drawable(this)
            appBackgroundPreview.setImageDrawable(appBackgroundPreset.drawable(this))
            return true
        }
        when (bg) {
            is BgImage.Res -> {
                val drawable = ContextCompat.getDrawable(this, bg.id)
                if (drawable is BitmapDrawable) {
                    val wallpaper = WallpaperDrawable(drawable.bitmap)
                    rootLayout.background = wallpaper
                    appBackgroundPreview.setImageBitmap(wallpaper.bitmap)
                } else {
                    rootLayout.background = drawable
                    appBackgroundPreview.setImageResource(bg.id)
                }
                return true
            }
            is BgImage.UriRef -> {
                val metrics = resources.displayMetrics
                val target = max(metrics.widthPixels, metrics.heightPixels).coerceAtLeast(720)
                val wallpaper = try {
                    WallpaperDrawable.fromUri(this, bg.uri, target)
                } catch (error: java.io.IOException) {
                    Log.w("AppBackground", "Unable to decode selected wallpaper", error)
                    null
                } catch (error: SecurityException) {
                    Log.w("AppBackground", "Selected wallpaper is not accessible", error)
                    null
                } ?: run {
                    appBackground = null
                    appBackgroundPreset = FlowWallpaperPreset.BLUE
                    applyAppBackgroundChrome(true)
                    updateAppBackgroundPresetSelection()
                    rootLayout.setBackgroundResource(defaultRes)
                    appBackgroundPreview.setImageResource(defaultRes)
                    return false
                }
                rootLayout.background = wallpaper
                appBackgroundPreview.setImageBitmap(wallpaper.bitmap)
                return true
            }
        }
        return true
    }

    private fun applyAppBackgroundChrome(isDefault: Boolean) {
        val color = if (isDefault) Color.WHITE else Color.rgb(17, 17, 17)
        toolbar.setTitleTextColor(color)
        toolbar.setNavigationIconTint(color)
        WindowCompat.getInsetsController(window, rootLayout).apply {
            isAppearanceLightStatusBars = !isDefault
            isAppearanceLightNavigationBars = !isDefault
        }
    }

    private fun makeCircularPreview(img: BgImage, sizePx: Int): Bitmap? = try {
        val src = decodeBitmapSafe(img, targetMaxEdge = 512) ?: return null
        val w = src.width; val h = src.height
        val side = min(w, h)
        val left = (w - side) / 2
        val top = (h - side) / 2
        val square = Bitmap.createBitmap(src, left, top, side, side)
        if (square != src) src.recycle()

        val scaled = Bitmap.createScaledBitmap(square, sizePx, sizePx, true)
        if (scaled != square) square.recycle()

        val out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        out.applyCanvas {
            val r = sizePx / 2f
            val path = Path().apply { addCircle(r, r, r, Path.Direction.CW) }
            clipPath(path)
            drawBitmap(scaled, 0f, 0f, null)
            val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                color = 0x33FFFFFF
                strokeWidth = max(2f, sizePx / 24f)
            }
            drawCircle(r, r, r - p.strokeWidth / 2f, p)
        }
        if (!scaled.isRecycled) scaled.recycle()
        out
    } catch (_: OutOfMemoryError) {
        null
    } catch (_: Exception) {
        null
    }

    private fun decodeBitmapSafe(img: BgImage, targetMaxEdge: Int): Bitmap? = try {
        when (img) {
            is BgImage.Res -> {
                val o1 = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                BitmapFactory.decodeResource(resources, img.id, o1)
                val sample = computeSample(o1.outWidth, o1.outHeight, targetMaxEdge)
                val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeResource(resources, img.id, o2)
            }
            is BgImage.UriRef -> {
                val o1 = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                open(img.uri)?.use { BitmapFactory.decodeStream(it, null, o1) }
                val sample = computeSample(o1.outWidth, o1.outHeight, targetMaxEdge)
                val o2 = BitmapFactory.Options().apply { inSampleSize = sample }
                open(img.uri)?.use { BitmapFactory.decodeStream(it, null, o2) }
            }
        }
    } catch (_: FileNotFoundException) {
        null
    }

    private fun computeSample(w: Int, h: Int, targetMax: Int): Int {
        var s = 1; val maxEdge = max(w, h)
        while (maxEdge / s > targetMax) s *= 2
        return s.coerceAtLeast(1)
    }

    private fun open(uri: Uri): InputStream? = try {
        contentResolver.openInputStream(uri)
    } catch (_: Exception) { null }

    private fun saveHandwritingContent(
        bitmap: Bitmap,
        options: HandwritingOptions,
        existing: HandwritingSide?,
        editLayerBitmap: Bitmap? = null,
        placedImageSnapshot: HandwritingView.PlacedImageSnapshot? = null
    ): HandwritingSide? {
        val reuseExisting = existing?.takeIf { it.options.format == options.format }
        val filename = reuseExisting?.path ?: "handwriting_${System.currentTimeMillis()}.${options.format.extension}"
        val result = runCatching {
            openFileOutput(filename, MODE_PRIVATE).use { out ->
                val quality = when (options.format) {
                    HandwritingFormat.PNG -> 100
                    HandwritingFormat.JPEG -> 95
                    HandwritingFormat.WEBP -> 100
                }
                bitmap.compress(options.format.compressFormat, quality, out)
            }
            val editLayerPath = editLayerBitmap?.let { layer ->
                val editFilename = existing?.editLayerPath ?: "handwriting_edit_${System.currentTimeMillis()}.png"
                openFileOutput(editFilename, MODE_PRIVATE).use { out ->
                    layer.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                editFilename
            } ?: existing?.editLayerPath
            val placedImage = placedImageSnapshot?.let { snapshot ->
                val imageFilename = existing?.placedImage?.path ?: "handwriting_placed_${System.currentTimeMillis()}.png"
                openFileOutput(imageFilename, MODE_PRIVATE).use { out ->
                    snapshot.bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
                }
                HandwritingPlacedImage(
                    path = imageFilename,
                    left = snapshot.bounds.left,
                    top = snapshot.bounds.top,
                    right = snapshot.bounds.right,
                    bottom = snapshot.bounds.bottom
                )
            }
            HandwritingSide(filename, options, editLayerPath, placedImage)
        }.getOrElse {
            if (reuseExisting == null) {
                runCatching { deleteFile(filename) }
            }
            null
        }
        if (result != null) {
            HandwritingBitmapLoader.invalidate(result.path)
        }
        if (result != null && existing != null && reuseExisting == null) {
            if (existing.path != result.path) {
                deleteHandwritingFile(existing.path)
            }
        }
        return result
    }

    private fun loadHandwritingBitmap(path: String): Bitmap? =
        runCatching {
            openFileInput(path).use { BitmapFactory.decodeStream(it) }
        }.getOrNull()

    private fun deleteHandwritingFile(path: String) {
        HandwritingBitmapLoader.invalidate(path)
        runCatching { deleteFile(path) }
    }

    private fun deleteHandwritingFiles(content: HandwritingContent) {
        deleteHandwritingFile(content.path)
        content.back?.path?.let { deleteHandwritingFile(it) }
    }

    private fun disposeCardResources(card: CardItem) {
        card.handwriting?.let { deleteHandwritingFiles(it) }
        card.imageHandwriting?.path?.let { deleteHandwritingFile(it) }
        deleteOwnedImage(card.image)
    }

    private fun cardCanvasBounds(): Pair<Int, Int> {
        val metrics = resources.displayMetrics
        val density = metrics.density
        val horizontalInsetPx = (12 * density).roundToInt()
        val minSidePx = (360 * density).roundToInt()
        val availableWidth = (metrics.widthPixels - horizontalInsetPx).coerceAtLeast(minSidePx).coerceAtLeast(1)
        val maxHeight = (metrics.heightPixels * 0.84f).roundToInt().coerceAtLeast(1)
        return availableWidth to maxHeight
    }

    private fun computeCanvasSizeForRatio(ratio: Float, maxWidth: Int, maxHeight: Int): Pair<Int, Int> {
        var width = maxWidth
        var height = (width * ratio).roundToInt().coerceAtLeast(1)
        if (height > maxHeight) {
            val scale = maxHeight.toFloat() / height
            width = (width * scale).roundToInt().coerceAtLeast(1)
            height = maxHeight
        }
        return width to height
    }

    private fun clampCanvasSize(width: Int, height: Int): Pair<Int, Int> {
        val (maxWidth, maxHeight) = cardCanvasBounds()
        var w = width.coerceAtLeast(1)
        var h = height.coerceAtLeast(1)
        val widthScale = maxWidth.toFloat() / w
        val heightScale = maxHeight.toFloat() / h
        val scale = min(1f, min(widthScale, heightScale))
        if (scale < 1f) {
            w = (w * scale).roundToInt().coerceAtLeast(1)
            h = (h * scale).roundToInt().coerceAtLeast(1)
        }
        return w to h
    }

    private fun synchronizeBackPaper(
        front: HandwritingOptions,
        back: HandwritingOptions?
    ): HandwritingOptions {
        val base = back ?: front
        return base.copy(
            backgroundColor = front.backgroundColor,
            paperStyle = front.paperStyle,
            canvasWidth = front.canvasWidth,
            canvasHeight = front.canvasHeight,
            format = front.format
        )
    }

    private fun defaultHandwritingOptions(): HandwritingOptions {
        val (maxWidth, maxHeight) = cardCanvasBounds()
        val (fallbackWidth, fallbackHeight) = computeCanvasSizeForRatio(DEFAULT_CANVAS_RATIO, maxWidth, maxHeight)
        val storedBackground = parseColorString(prefs.getString(KEY_HANDWRITING_DEFAULT_BACKGROUND, null))
        val storedBrush = parseColorString(prefs.getString(KEY_HANDWRITING_DEFAULT_BRUSH, null))
        val storedBrushSize = prefs.getFloat(KEY_HANDWRITING_DEFAULT_BRUSH_SIZE_DP, Float.NaN)
        val storedEraserSize = prefs.getFloat(KEY_HANDWRITING_DEFAULT_ERASER_SIZE_DP, Float.NaN)
        val storedWidth = prefs.getInt(KEY_HANDWRITING_DEFAULT_CANVAS_WIDTH, -1).takeIf { it > 0 }
        val storedHeight = prefs.getInt(KEY_HANDWRITING_DEFAULT_CANVAS_HEIGHT, -1).takeIf { it > 0 }
        val baseWidth = storedWidth ?: fallbackWidth
        val baseHeight = storedHeight ?: fallbackHeight
        val (canvasWidth, canvasHeight) = clampCanvasSize(baseWidth, baseHeight)
        val brushSize = if (storedBrushSize.isNaN()) DEFAULT_HANDWRITING_BRUSH_SIZE_DP
        else storedBrushSize.coerceIn(MIN_HANDWRITING_BRUSH_SIZE_DP, MAX_HANDWRITING_BRUSH_SIZE_DP)
        val eraserSize = if (storedEraserSize.isNaN()) {
            DEFAULT_HANDWRITING_ERASER_SIZE_DP
        } else {
            storedEraserSize.coerceIn(MIN_HANDWRITING_ERASER_SIZE_DP, MAX_HANDWRITING_ERASER_SIZE_DP)
        }
        val formatName = prefs.getString(KEY_HANDWRITING_DEFAULT_FORMAT, null)
        val paperStyleName = prefs.getString(KEY_HANDWRITING_DEFAULT_PAPER_STYLE, null)
        val penTypeName = prefs.getString(KEY_HANDWRITING_DEFAULT_PEN_TYPE, null)
        val eraserTypeName = prefs.getString(KEY_HANDWRITING_DEFAULT_ERASER_TYPE, null)
        return HandwritingOptions(
            backgroundColor = storedBackground ?: DEFAULT_HANDWRITING_BACKGROUND,
            brushColor = storedBrush ?: DEFAULT_HANDWRITING_BRUSH,
            brushSizeDp = brushSize,
            canvasWidth = canvasWidth,
            canvasHeight = canvasHeight,
            format = HandwritingFormat.fromName(formatName) ?: HandwritingFormat.PNG,
            paperStyle = HandwritingPaperStyle.fromName(paperStyleName) ?: DEFAULT_HANDWRITING_PAPER_STYLE,
            penType = HandwritingPenType.fromName(penTypeName) ?: DEFAULT_HANDWRITING_PEN_TYPE,
            eraserSizeDp = eraserSize,
            eraserType = HandwritingEraserType.fromName(eraserTypeName) ?: DEFAULT_HANDWRITING_ERASER_TYPE
        )
    }

    private fun persistHandwritingDefaults(
        options: HandwritingOptions,
        palette: HandwritingPaletteSection,
        drawingTool: HandwritingDrawingTool
    ) {
        val (width, height) = clampCanvasSize(options.canvasWidth, options.canvasHeight)
        prefs.edit().apply {
            putString(KEY_HANDWRITING_DEFAULT_BACKGROUND, colorToString(options.backgroundColor))
            putString(KEY_HANDWRITING_DEFAULT_BRUSH, colorToString(options.brushColor))
            putFloat(
                KEY_HANDWRITING_DEFAULT_BRUSH_SIZE_DP,
                options.brushSizeDp.coerceIn(MIN_HANDWRITING_BRUSH_SIZE_DP, MAX_HANDWRITING_BRUSH_SIZE_DP)
            )
            putFloat(
                KEY_HANDWRITING_DEFAULT_ERASER_SIZE_DP,
                options.eraserSizeDp.coerceIn(MIN_HANDWRITING_ERASER_SIZE_DP, MAX_HANDWRITING_ERASER_SIZE_DP)
            )
            putInt(KEY_HANDWRITING_DEFAULT_CANVAS_WIDTH, width)
            putInt(KEY_HANDWRITING_DEFAULT_CANVAS_HEIGHT, height)
            putString(KEY_HANDWRITING_DEFAULT_FORMAT, options.format.name)
            putString(KEY_HANDWRITING_DEFAULT_PAPER_STYLE, options.paperStyle.name)
            putString(KEY_HANDWRITING_DEFAULT_PEN_TYPE, options.penType.name)
            putString(KEY_HANDWRITING_DEFAULT_ERASER_TYPE, options.eraserType.name)
            putString(KEY_HANDWRITING_LAST_PALETTE_SECTION, palette.name)
            putString(KEY_HANDWRITING_LAST_DRAWING_TOOL, drawingTool.name)
        }.apply()
    }

    private fun loadHandwritingPaletteSection(): HandwritingPaletteSection =
        HandwritingPaletteSection.fromName(prefs.getString(KEY_HANDWRITING_LAST_PALETTE_SECTION, null))
            ?: HandwritingPaletteSection.PEN

    private fun loadHandwritingDrawingTool(): HandwritingDrawingTool =
        HandwritingDrawingTool.fromName(prefs.getString(KEY_HANDWRITING_LAST_DRAWING_TOOL, null))
            ?: HandwritingDrawingTool.PEN

    private fun parseStickyNotes(cardObj: JSONObject): MutableList<StickyNote> {
        val notes = mutableListOf<StickyNote>()
        val notesArray = cardObj.optJSONArray("stickyNotes") ?: return notes
        for (i in 0 until notesArray.length()) {
            val noteObj = notesArray.optJSONObject(i) ?: continue
            val id = noteObj.optLong("id", System.currentTimeMillis())
            val color = parseColorString(noteObj.optString("color")) ?: Color.parseColor("#FFF8A6")
            val rotation = noteObj.optDouble("rotation", Random.nextDouble(-10.0, 10.0)).toFloat()
            notes += StickyNote(
                id = id,
                frontText = noteObj.optString("front"),
                backText = noteObj.optString("back"),
                color = color,
                rotation = rotation
            )
        }
        return notes
    }

    private fun parseHandwritingContent(cardObj: JSONObject): HandwritingContent? {
        val handwritingObj = cardObj.optJSONObject("handwriting")
        val baseOptions = defaultHandwritingOptions()
        if (handwritingObj != null) {
            val front = parseHandwritingSide(handwritingObj, baseOptions) ?: return null
            val back = handwritingObj.optJSONObject("back")?.let { parseHandwritingSide(it, baseOptions) }
            return HandwritingContent(
                path = front.path,
                options = front.options,
                back = back
            )
        }

        val legacyPath = cardObj.optString("handwritingPath", "").takeIf { it.isNotBlank() } ?: return null
        val extension = legacyPath.substringAfterLast('.', "")
        val format = HandwritingFormat.fromExtension(extension) ?: baseOptions.format
        val legacySize = sniffHandwritingDimensions(legacyPath)
        val (canvasWidth, canvasHeight) = legacySize?.let { clampCanvasSize(it.first, it.second) }
            ?: (baseOptions.canvasWidth to baseOptions.canvasHeight)
        return HandwritingContent(
            path = legacyPath,
            options = baseOptions.copy(
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                format = format
            )
        )
    }

    private fun parseCardImage(obj: JSONObject?): CardImage? {
        if (obj == null) return null
        val uriString = obj.optString("uri").takeIf { it.isNotBlank() } ?: return null
        val mimeType = obj.optString("mimeType").takeIf { it.isNotBlank() }
        val owned = obj.optBoolean("owned", false)
        return CardImage(Uri.parse(uriString), mimeType, owned)
    }

    private fun receiptHeightPercent(side: HandwritingSide): Int {
        val width = side.options.canvasWidth.coerceAtLeast(1)
        return ((side.options.canvasHeight.toLong() * 100L) / width)
            .coerceIn(50L, 200L)
            .toInt()
    }

    private fun parseReceiptFace(obj: JSONObject): HandwritingFace =
        runCatching { HandwritingFace.valueOf(obj.optString("face", HandwritingFace.FRONT.name)) }
            .getOrDefault(HandwritingFace.FRONT)

    private fun parseVideoCardData(obj: JSONObject?): VideoCardData? {
        if (obj == null) return null
        val sourceUri = obj.optString("sourceUri").takeIf { it.isNotBlank() } ?: return null
        val fileName = obj.optString("fileName").ifBlank { sourceUri.substringAfterLast('/') }
        val durationMs = obj.optLong("durationMs", 0L)
        val modifiedAt = obj.optLong("modifiedAt", 0L)
        val width = obj.optInt("width", 0)
        val height = obj.optInt("height", 0)
        val aspect = obj.optDouble("aspectRatio", if (height > 0) width.toDouble() / height.toDouble() else 16.0 / 9.0).toFloat()
        val fileSize = obj.optLong("fileSizeBytes", 0L)
        val folderLabel = obj.optString("folderLabel").takeIf { it.isNotBlank() }
        val coverPath = obj.optString("coverImagePath").takeIf { it.isNotBlank() }
        val coverTimestamp = if (obj.has("coverTimestampMs")) obj.optLong("coverTimestampMs", 0L) else null
        val fingerprint = obj.optString("sourceFingerprint")
        return VideoCardData(
            sourceUri = sourceUri,
            fileName = fileName,
            durationMs = durationMs,
            modifiedAt = modifiedAt,
            width = width,
            height = height,
            aspectRatio = aspect,
            fileSizeBytes = fileSize,
            folderLabel = folderLabel,
            coverImagePath = coverPath,
            coverTimestampMs = coverTimestamp,
            sourceFingerprint = fingerprint,
            isFavorite = obj.optBoolean("isFavorite", false),
            isHidden = obj.optBoolean("isHidden", false),
            isPinned = obj.optBoolean("isPinned", false),
            watchProgressMs = obj.optLong("watchProgressMs", 0L),
            isPlaying = obj.optBoolean("isPlaying", true)
        )
    }

    private fun parseHandwritingSide(
        obj: JSONObject,
        baseOptions: HandwritingOptions
    ): HandwritingSide? {
        val path = obj.optString("path")
        if (path.isNullOrBlank()) return null
        val optionsObj = obj.optJSONObject("options")
        val background = parseColorString(optionsObj?.optString("backgroundColor")) ?: baseOptions.backgroundColor
        val brushColor = parseColorString(optionsObj?.optString("brushColor")) ?: baseOptions.brushColor
        val brushSize = optionsObj?.optDouble("brushSizeDp", Double.NaN)?.takeIf { !it.isNaN() }?.toFloat()
            ?.coerceIn(MIN_HANDWRITING_BRUSH_SIZE_DP, MAX_HANDWRITING_BRUSH_SIZE_DP)
            ?: baseOptions.brushSizeDp
        val rawWidth = optionsObj?.optInt("canvasWidth", baseOptions.canvasWidth) ?: baseOptions.canvasWidth
        val rawHeight = optionsObj?.optInt("canvasHeight", baseOptions.canvasHeight) ?: baseOptions.canvasHeight
        val (canvasWidth, canvasHeight) = clampCanvasSize(rawWidth, rawHeight)
        val formatName = optionsObj?.optString("format")
        val format = HandwritingFormat.fromName(formatName) ?: baseOptions.format
        val paperStyleName = optionsObj?.optString("paperStyle")
        val paperStyle = HandwritingPaperStyle.fromName(paperStyleName) ?: baseOptions.paperStyle
        val penTypeName = optionsObj?.optString("penType")
        val penType = HandwritingPenType.fromName(penTypeName) ?: baseOptions.penType
        val eraserSize = optionsObj?.optDouble("eraserSizeDp", Double.NaN)?.takeIf { !it.isNaN() }?.toFloat()
            ?.coerceIn(MIN_HANDWRITING_ERASER_SIZE_DP, MAX_HANDWRITING_ERASER_SIZE_DP)
            ?: baseOptions.eraserSizeDp
        val eraserTypeName = optionsObj?.optString("eraserType")
        val eraserType = HandwritingEraserType.fromName(eraserTypeName) ?: baseOptions.eraserType
        return HandwritingSide(
            path = path,
            options = HandwritingOptions(
                backgroundColor = background,
                brushColor = brushColor,
                brushSizeDp = brushSize,
                canvasWidth = canvasWidth,
                canvasHeight = canvasHeight,
                format = format,
                paperStyle = paperStyle,
                penType = penType,
                eraserSizeDp = eraserSize,
                eraserType = eraserType
            )
        )
    }

    private fun parseColorString(value: String?): Int? = try {
        if (value.isNullOrBlank()) null else Color.parseColor(value)
    } catch (_: IllegalArgumentException) { null }

    private fun sniffHandwritingDimensions(path: String): Pair<Int, Int>? =
        runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openFileInput(path).use { BitmapFactory.decodeStream(it, null, opts) }
            if (opts.outWidth > 0 && opts.outHeight > 0) opts.outWidth to opts.outHeight else null
        }.getOrNull()

    private fun colorToString(color: Int): String = String.format("#%08X", color)

    private fun isPhotoPickerAvailable(): Boolean =
        if (Build.VERSION.SDK_INT >= 33) true
        else ActivityResultContracts.PickVisualMedia.isPhotoPickerAvailable(this)

    private fun snackbar(msg: String) {
        val snack = Snackbar.make(findViewById(R.id.content), msg, Snackbar.LENGTH_SHORT)
        if (flowBar.isVisible) snack.anchorView = flowBar
        snack.show()
    }

    private fun snackbarWithAction(msg: String, actionText: String, action: () -> Unit) {
        val snack = Snackbar.make(findViewById(R.id.content), msg, Snackbar.LENGTH_LONG)
        if (flowBar.isVisible) snack.anchorView = flowBar
        snack.setAction(actionText) { action() }
        snack.show()
    }

    private fun showOperationProgressDialog(
        title: String,
        message: String,
        indeterminate: Boolean
    ): OperationProgressDialog {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            val pad = (20 * resources.displayMetrics.density).roundToInt()
            setPadding(pad, pad, pad, pad)
        }
        val messageView = TextView(this).apply {
            text = message
            setPadding(0, 0, 0, (12 * resources.displayMetrics.density).roundToInt())
        }
        val progressBar = ProgressBar(
            this,
            null,
            if (indeterminate) android.R.attr.progressBarStyle else android.R.attr.progressBarStyleHorizontal
        ).apply {
            isIndeterminate = indeterminate
            max = 100
        }
        container.addView(messageView)
        container.addView(progressBar)
        val dialog = AlertDialog.Builder(this)
            .setTitle(title)
            .setView(container)
            .setCancelable(false)
            .create()
        dialog.show()
        return OperationProgressDialog(dialog, progressBar, messageView)
    }

    private fun updateOperationProgress(
        progress: OperationProgressDialog,
        message: String,
        current: Int,
        total: Int?
    ) {
        progress.messageView.text = message
        if (total == null || total <= 0) {
            progress.progressBar.isIndeterminate = true
            return
        }
        progress.progressBar.isIndeterminate = false
        progress.progressBar.max = total
        progress.progressBar.progress = current.coerceIn(0, total)
    }

    private fun launchExportCurrentFlow() {
        val flow = currentFlow()
        if (flow == null) {
            Log.w(EXPORT_LOG_TAG, "Flow export failed: no current flow selected")
            snackbar(getString(R.string.snackbar_no_flow_to_export))
            return
        }
        pendingExportFlowId = flow.id
        val defaultName = buildExportFileName(flow.name)
        pendingExportFileName = defaultName
        Log.d(EXPORT_LOG_TAG, "Launching flow export picker for flowId=${flow.id}, fileName=$defaultName")
        exportFlowLauncher.launch(defaultName)
    }

    private fun buildExportFileName(flowName: String? = null): String {
        val formatter = SimpleDateFormat(EXPORT_FILE_DATE_PATTERN, Locale.US)
        val timestamp = formatter.format(Date())
        val prefix = flowName?.takeIf { it.isNotBlank() }?.let {
            "timescape_flow_${sanitizeFileComponent(it)}"
        } ?: "timescape_notes"
        return "${prefix}_${timestamp}.json"
    }

    private fun sanitizeFileComponent(name: String): String {
        val normalized = name.trim().lowercase(Locale.US)
        val replaced = normalized.replace(Regex("[^a-z0-9_-]"), "_")
        val collapsed = replaced.replace(Regex("_+"), "_").trim('_')
        return collapsed.ifEmpty { "flow" }
    }

    private fun buildStickyNotesExportFileName(): String {
        val formatter = SimpleDateFormat(EXPORT_FILE_DATE_PATTERN, Locale.US)
        val timestamp = formatter.format(Date())
        return "timescape_sticky_notes_${timestamp}.json"
    }

    private fun startLanBridgeServer() {
        if (lanServer != null) {
            Log.d(TAG, "WatchSync: start requested, but LAN server already running on port=${lanServer?.port}")
            return
        }
        Log.d(TAG, "WatchSync: starting LAN bridge server")
        lanServer = TimescapeLanServer(
            context = this,
            exportPayloadProvider = { buildStickyNotesExportPayloadForLan() },
            appLabelProvider = { getString(R.string.app_name) }
        ).also { it.start() }
        Log.d(TAG, "WatchSync: LAN bridge server start completed, port=${lanServer?.port}")
        refreshWatchSyncUi()
    }

    private fun stopLanBridgeServer() {
        Log.d(TAG, "WatchSync: stopping LAN bridge server, currentPort=${lanServer?.port}")
        lanServer?.stop()
        lanServer = null
        Log.d(TAG, "WatchSync: LAN bridge server stopped")
        refreshWatchSyncUi()
    }

    private fun setWatchSyncEnabled(enabled: Boolean) {
        if (isWatchSyncEnabled == enabled) {
            Log.d(TAG, "WatchSync: toggle ignored, already enabled=$enabled")
            return
        }
        Log.d(TAG, "WatchSync: set enabled=$enabled (previous=$isWatchSyncEnabled)")
        isWatchSyncEnabled = enabled
        if (enabled) startLanBridgeServer() else stopLanBridgeServer()
    }

    private fun refreshWatchSyncUi() {
        drawerToggleWatchSyncButton.text = getString(
            if (isWatchSyncEnabled) R.string.drawer_watch_sync_disable
            else R.string.drawer_watch_sync_enable
        )
        if (!isWatchSyncEnabled) {
            drawerWatchSyncStatus.text = getString(R.string.drawer_watch_sync_status_disabled)
            drawerWatchSyncEndpoint.text = getString(R.string.drawer_watch_sync_endpoint_unavailable)
            drawerCopyWatchEndpointButton.isEnabled = false
            Log.d(TAG, "WatchSync: UI -> disabled")
            return
        }
        val endpoint = buildManualWatchEndpoint()
        if (endpoint == null) {
            drawerWatchSyncStatus.text = getString(R.string.drawer_watch_sync_status_unavailable)
            drawerWatchSyncEndpoint.text = getString(R.string.drawer_watch_sync_endpoint_unavailable)
            drawerCopyWatchEndpointButton.isEnabled = false
            Log.d(TAG, "WatchSync: UI -> enabled but endpoint unavailable (port=${lanServer?.port})")
            return
        }
        drawerWatchSyncStatus.text = getString(R.string.drawer_watch_sync_status_ready)
        drawerWatchSyncEndpoint.text = getString(R.string.drawer_watch_sync_endpoint_format, endpoint)
        drawerCopyWatchEndpointButton.isEnabled = true
        Log.d(TAG, "WatchSync: UI -> ready, endpoint=$endpoint")
    }

    private fun buildManualWatchEndpoint(): String? {
        val port = lanServer?.port ?: return null
        if (port <= 0) return null
        val host = findBestLanHostAddress() ?: return null
        val endpoint = "http://$host:$port"
        Log.d(TAG, "WatchSync: built manual endpoint=$endpoint")
        return endpoint
    }

    private fun findBestLanHostAddress(): String? {
        return runCatching {
            Collections.list(NetworkInterface.getNetworkInterfaces())
                .asSequence()
                .filter { it.isUp && !it.isLoopback }
                .flatMap { Collections.list(it.inetAddresses).asSequence() }
                .filterIsInstance<Inet4Address>()
                .firstOrNull { !it.isLoopbackAddress }
                ?.hostAddress
        }.getOrNull()
    }

    private fun buildStickyNotesExportPayloadForLan(): String {
        Log.d(TAG, "WatchSync: building sticky notes payload for LAN request")
        val latch = CountDownLatch(1)
        var payload = "{}"
        runOnUiThread {
            captureVisibleFlowStates()
            val exportPayload = buildStickyNotesExportPayload(flows.toList())
            payload = exportPayload.json
            Log.d(
                TAG,
                "WatchSync: payload prepared on UI thread with stickyNoteCount=${exportPayload.stickyNoteCount}"
            )
            latch.countDown()
        }
        if (!latch.await(LAN_EXPORT_TIMEOUT_MS, TimeUnit.MILLISECONDS)) {
            Log.w(TAG, "WatchSync: payload build timed out after ${LAN_EXPORT_TIMEOUT_MS}ms, returning empty payload")
            return JSONObject().put("stickyNotes", JSONArray()).put("totalStickyNotes", 0).toString()
        }
        Log.d(TAG, "WatchSync: payload build completed, jsonLength=${payload.length}")
        return payload
    }

    private fun exportNotes(uri: Uri, fileName: String) {
        exportFlows(uri, flows.toList(), fileName)
    }

    private fun exportSingleFlow(flow: CardFlow, uri: Uri, fileName: String) {
        Log.d(
            EXPORT_LOG_TAG,
            "Starting single flow export for flowId=${flow.id}, flowName=${flow.name}, uri=$uri, fileName=$fileName"
        )
        exportFlows(uri, listOf(flow), fileName)
    }

    private fun exportStickyNotes(uri: Uri, fileName: String) {
        captureVisibleFlowStates()
        lifecycleScope.launch {
            val payload = withContext(Dispatchers.IO) {
                runCatching {
                    val exportPayload = buildStickyNotesExportPayload(flows.toList())
                    contentResolver.openOutputStream(uri, "w")?.use { stream ->
                        OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                            writer.write(exportPayload.json)
                        }
                    } ?: error("Unable to open output stream")
                    exportPayload
                }
            }.getOrElse {
                snackbar(getString(R.string.snackbar_export_failed))
                return@launch
            }
            val stickyText = resources.getQuantityString(
                R.plurals.count_sticky_notes,
                payload.stickyNoteCount,
                payload.stickyNoteCount
            )
            snackbarWithAction(
                getString(R.string.snackbar_sticky_export_success, stickyText),
                getString(R.string.snackbar_action_share)
            ) {
                shareStickyNotesExportPayload(payload, fileName)
            }
        }
    }

    private fun exportFlows(uri: Uri, flowsToExport: List<CardFlow>, fileName: String) {
        if (flowsToExport.isEmpty()) {
            Log.w(EXPORT_LOG_TAG, "Export aborted: requested flow list is empty (uri=$uri, fileName=$fileName)")
            snackbar(getString(R.string.snackbar_no_flow_to_export))
            return
        }
        captureVisibleFlowStates()
        lifecycleScope.launch {
            val progressUi = showOperationProgressDialog(
                title = getString(R.string.menu_export_flow),
                message = getString(
                    R.string.export_progress_cards_message,
                    0,
                    flowsToExport.sumOf { it.cards.size }
                ),
                indeterminate = false
            )
            val payload = try {
                withContext(Dispatchers.IO) {
                    runCatching {
                        val exportStartedAt = SystemClock.elapsedRealtime()
                        val inputCardCount = flowsToExport.sumOf { flow -> flow.cards.size }
                        Log.d(
                            EXPORT_LOG_TAG,
                            "Starting flow export (uri=$uri, fileName=$fileName, flows=${flowsToExport.size}, cards=$inputCardCount)"
                        )
                        val exportPayload = contentResolver.openOutputStream(uri, "w")?.use { stream ->
                            OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                                JsonWriter(writer).use { jsonWriter ->
                                    jsonWriter.setIndent("  ")
                                    buildExportPayload(jsonWriter, flowsToExport) { done, total ->
                                        runOnUiThread {
                                            updateOperationProgress(
                                                progressUi,
                                                message = getString(R.string.export_progress_cards_message, done, total),
                                                current = done,
                                                total = total
                                            )
                                        }
                                    }
                                }
                            }
                        } ?: error("Unable to open output stream")
                        Log.d(
                            EXPORT_LOG_TAG,
                            "Wrote export payload to uri=$uri with ${exportPayload.flowCount} flows and ${exportPayload.cardCount} cards in ${SystemClock.elapsedRealtime() - exportStartedAt}ms"
                        )
                        exportPayload
                    }
                }.getOrElse {
                    Log.e(
                        EXPORT_LOG_TAG,
                        "Flow export failed while writing payload (uri=$uri, fileName=$fileName, flowCount=${flowsToExport.size})",
                        it
                    )
                    snackbar(getString(R.string.snackbar_export_failed))
                    return@launch
                }
            } finally {
                progressUi.dismiss()
            }
            val notesText = resources.getQuantityString(R.plurals.count_notes, payload.cardCount, payload.cardCount)
            val flowsText = resources.getQuantityString(R.plurals.count_flows, payload.flowCount, payload.flowCount)
            if (payload.warnings.isNotEmpty()) {
                showExportWarnings(payload.warnings) {
                    shareExportPayload(uri)
                }
                snackbarWithAction(
                    getString(R.string.snackbar_export_success_with_warnings, notesText, flowsText),
                    getString(R.string.snackbar_action_share)
                ) {
                    shareExportPayload(uri)
                }
            } else {
                snackbarWithAction(
                    getString(R.string.snackbar_export_success, notesText, flowsText),
                    getString(R.string.snackbar_action_share)
                ) {
                    shareExportPayload(uri)
                }
            }
        }
    }

    private fun shareExportPayload(exportUri: Uri) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/json"
            putExtra(Intent.EXTRA_STREAM, exportUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        startActivity(Intent.createChooser(shareIntent, getString(R.string.share_export_chooser_title)))
    }

    private fun shareStickyNotesExportPayload(payload: StickyNotesExportPayload, fileName: String) {
        lifecycleScope.launch {
            val exportUri = withContext(Dispatchers.IO) {
                runCatching {
                    val exportDir = File(cacheDir, "exports").apply { mkdirs() }
                    val exportFile = File(exportDir, fileName)
                    FileOutputStream(exportFile).use { stream ->
                        OutputStreamWriter(stream, StandardCharsets.UTF_8).use { writer ->
                            writer.write(payload.json)
                        }
                    }
                    FileProvider.getUriForFile(
                        this@MainActivity,
                        "${applicationContext.packageName}.fileprovider",
                        exportFile
                    )
                }.getOrNull()
            }
            if (exportUri == null) {
                snackbar(getString(R.string.snackbar_share_failed))
                return@launch
            }
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/json"
                putExtra(Intent.EXTRA_STREAM, exportUri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            startActivity(Intent.createChooser(shareIntent, getString(R.string.share_export_chooser_title)))
        }
    }

    private fun buildExportPayload(
        writer: JsonWriter,
        flowsToExport: List<CardFlow>,
        onCardProgress: ((done: Int, total: Int) -> Unit)? = null
    ): ExportPayload {
        val startedAt = SystemClock.elapsedRealtime()
        writer.beginObject()
        writer.name("version").value(NOTES_EXPORT_VERSION.toLong())
        writer.name("generatedAt").value(System.currentTimeMillis())
        writer.name("flows")
        writer.beginArray()
        val imageBackPayloads = mutableMapOf<String, String>()
        val duplicateImageBacks = mutableMapOf<String, MutableList<String>>()
        val warnings = mutableListOf<String>()
        var cardCount = 0
        val totalCards = flowsToExport.sumOf { flow ->
            val shuffleState = flowShuffleStates[flow.id]?.also { it.syncWith(flow) }
            (shuffleState?.let { cardsInOriginalOrder(flow, it) } ?: flow.cards).size
        }
        flowsToExport.forEachIndexed { flowIndex, flow ->
            val flowStartedAt = SystemClock.elapsedRealtime()
            writer.beginObject()
            writer.name("name").value(flow.name)
            writer.name("cards")
            writer.beginArray()
            val shuffleState = flowShuffleStates[flow.id]?.also { it.syncWith(flow) }
            val cardsForExport = shuffleState?.let { cardsInOriginalOrder(flow, it) } ?: flow.cards
            cardsForExport.forEachIndexed { cardIndex, card ->
                writer.beginObject()
                writer.name("title").value(card.title)
                writer.name("snippet").value(card.snippet)
                card.backSnippet?.let { writer.name("backSnippet").value(it) }
                card.recognizedText?.let { writer.name("recognizedText").value(it) }
                writer.name("textColor").value(colorToString(card.textColor))
                writer.name("updatedAt").value(card.updatedAt)
                CardCollectionState(card.isCollected, card.collectionOriginalIndex).writeTo(writer)
                val cardLabel = buildExportCardLabel(flow.name, flowIndex, cardIndex, card.title)
                card.handwriting?.let { handwriting ->
                    handwritingToJson(handwriting, warnings, cardLabel)?.let {
                        writer.name("handwriting")
                        writeJsonValue(writer, it)
                    }
                }
                card.image?.let { image ->
                    imageToExportJson(image)?.let {
                        writer.name("image")
                        writeJsonValue(writer, it)
                    }
                }
                card.imageHandwriting?.let { back ->
                    val missingBackWarning = getString(R.string.debug_export_missing_image_back, cardLabel)
                    handwritingSideToExportPayload(back, warnings, missingBackWarning)?.let { export ->
                        writer.name("imageHandwriting")
                        writeJsonValue(writer, export.json)
                        logExportedImageBack(cardLabel, export.data)
                        val duplicate = imageBackPayloads.putIfAbsent(export.data, cardLabel)
                        if (duplicate != null && duplicate != cardLabel) {
                            duplicateImageBacks.getOrPut(duplicate) { mutableListOf() }.add(cardLabel)
                        }
                    }
                }
                card.thermalReceipt?.let { receipt ->
                    handwritingSideToExportPayload(
                        receipt.side, warnings, "Missing thermal receipt for $cardLabel"
                    )?.let { export ->
                        export.json.put("heightPercent", receipt.heightPercent)
                        export.json.put("face", receipt.face.name)
                        writer.name("thermalReceipt")
                        writeJsonValue(writer, export.json)
                    }
                }
                if (card.stickyNotes.isNotEmpty()) {
                    writer.name("stickyNotes")
                    writer.beginArray()
                    card.stickyNotes.forEach { note ->
                        writer.beginObject()
                        writer.name("id").value(note.id)
                        writer.name("front").value(note.frontText)
                        writer.name("back").value(note.backText)
                        writer.name("color").value(colorToString(note.color))
                        writer.name("rotation").value(note.rotation.toDouble())
                        writer.endObject()
                    }
                    writer.endArray()
                }
                writer.endObject()
                cardCount++
                onCardProgress?.invoke(cardCount, totalCards)
            }
            writer.endArray()
            writer.endObject()
            Log.d(
                EXPORT_LOG_TAG,
                "Exported flow ${flowIndex + 1}/${flowsToExport.size} (${flow.name}) with ${cardsForExport.size} card(s) in ${SystemClock.elapsedRealtime() - flowStartedAt}ms"
            )
        }
        writer.endArray()
        duplicateImageBacks.forEach { (original, matches) ->
            val matchList = matches.joinToString(separator = "\n")
            addExportWarning(
                warnings,
                getString(R.string.debug_export_duplicate_image_back_grouped, original, matchList)
            )
        }
        if (warnings.isNotEmpty()) {
            Log.w(EXPORT_LOG_TAG, "Export generated ${warnings.size} warning(s)")
        }
        writer.endObject()
        Log.d(
            EXPORT_LOG_TAG,
            "Finished building export payload for ${flowsToExport.size} flow(s), $cardCount card(s) in ${SystemClock.elapsedRealtime() - startedAt}ms"
        )
        return ExportPayload(flowsToExport.size, cardCount, warnings)
    }

    private fun buildStickyNotesExportPayload(flowsToExport: List<CardFlow>): StickyNotesExportPayload {
        val root = JSONObject()
        root.put("version", STICKY_NOTES_EXPORT_VERSION)
        root.put("generatedAt", System.currentTimeMillis())
        val stickyNotes = JSONArray()
        var stickyCount = 0
        flowsToExport.forEach { flow ->
            flow.cards.forEach { card ->
                card.stickyNotes.forEach { note ->
                    stickyNotes.put(JSONObject().apply {
                        put("id", note.id)
                        put("flowId", flow.id)
                        put("flowName", flow.name)
                        put("cardId", card.id)
                        put("cardTitle", card.title)
                        put("color", colorToString(note.color))
                        put("rotation", note.rotation.toDouble())
                        put("front", JSONObject().apply {
                            put("label", "front")
                            put("text", note.frontText)
                        })
                        put("back", JSONObject().apply {
                            put("label", "back")
                            put("text", note.backText)
                        })
                    })
                    stickyCount++
                }
            }
        }
        root.put("stickyNotes", stickyNotes)
        root.put("totalStickyNotes", stickyCount)
        root.put("totalFlows", flowsToExport.size)
        return StickyNotesExportPayload(root.toString(2), stickyCount)
    }

    private fun writeJsonValue(writer: JsonWriter, value: Any?) {
        when (value) {
            null, JSONObject.NULL -> writer.nullValue()
            is JSONObject -> {
                writer.beginObject()
                val keys = value.keys()
                while (keys.hasNext()) {
                    val key = keys.next()
                    writer.name(key)
                    writeJsonValue(writer, value.opt(key))
                }
                writer.endObject()
            }
            is JSONArray -> {
                writer.beginArray()
                for (index in 0 until value.length()) {
                    writeJsonValue(writer, value.opt(index))
                }
                writer.endArray()
            }
            is String -> writer.value(value)
            is Boolean -> writer.value(value)
            is Int -> writer.value(value.toLong())
            is Long -> writer.value(value)
            is Float -> writer.value(value.toDouble())
            is Double -> writer.value(value)
            is Number -> writer.value(value.toDouble())
            else -> writer.value(value.toString())
        }
    }

    private fun handwritingOptionsToJson(options: HandwritingOptions): JSONObject = JSONObject().apply {
        put("backgroundColor", colorToString(options.backgroundColor))
        put("brushColor", colorToString(options.brushColor))
        put("brushSizeDp", options.brushSizeDp.toDouble())
        put("canvasWidth", options.canvasWidth)
        put("canvasHeight", options.canvasHeight)
        put("format", options.format.name)
        put("paperStyle", options.paperStyle.name)
        put("penType", options.penType.name)
        put("eraserSizeDp", options.eraserSizeDp.toDouble())
        put("eraserType", options.eraserType.name)
    }

    private fun handwritingSideToJson(side: HandwritingSide): JSONObject = JSONObject().apply {
        put("path", side.path)
        put("options", handwritingOptionsToJson(side.options))
    }

    private fun handwritingSideToExportPayload(
        side: HandwritingSide,
        warnings: MutableList<String>,
        missingWarning: String
    ): HandwritingExportPayload? {
        val bytes = readHandwritingBytes(side.path) ?: run {
            addExportWarning(warnings, missingWarning)
            Log.w(EXPORT_LOG_TAG, "Missing handwriting bytes for path=${side.path}; warning=$missingWarning")
            return null
        }
        val data = Base64.encodeToString(bytes, Base64.NO_WRAP)
        val json = JSONObject().apply {
            put("data", data)
            put("options", handwritingOptionsToJson(side.options))
        }
        return HandwritingExportPayload(json, data)
    }

    private fun cardImageToJson(image: CardImage): JSONObject = JSONObject().apply {
        put("uri", image.uri.toString())
        image.mimeType?.let { put("mimeType", it) }
        put("owned", image.ownedByApp)
    }

    private fun handwritingToJson(
        content: HandwritingContent,
        warnings: MutableList<String>,
        cardLabel: String
    ): JSONObject? {
        val bytes = readHandwritingBytes(content.path) ?: run {
            addExportWarning(warnings, getString(R.string.debug_export_missing_handwriting, cardLabel))
            return null
        }
        val optionsObj = handwritingOptionsToJson(content.options)
        val root = JSONObject().apply {
            put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("options", optionsObj)
        }
        content.back?.let { back ->
            val backBytes = readHandwritingBytes(back.path)
            if (backBytes != null) {
                val backOptions = handwritingOptionsToJson(back.options)
                val backObj = JSONObject().apply {
                    put("data", Base64.encodeToString(backBytes, Base64.NO_WRAP))
                    put("options", backOptions)
                }
                root.put("back", backObj)
                logExportedHandwritingBack(cardLabel, backObj)
            } else {
                addExportWarning(
                    warnings,
                    getString(R.string.debug_export_missing_handwriting_back, cardLabel)
                )
            }
        }
        return root
    }

    private fun handwritingSideToExportJson(side: HandwritingSide): JSONObject? {
        val bytes = readHandwritingBytes(side.path) ?: return null
        return JSONObject().apply {
            put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("options", handwritingOptionsToJson(side.options))
        }
    }

    private fun imageToExportJson(image: CardImage): JSONObject? {
        val bytes = readImageBytes(image.uri) ?: return null
        val mimeType = image.mimeType ?: contentResolver.getType(image.uri) ?: "image/jpeg"
        return JSONObject().apply {
            put("data", Base64.encodeToString(bytes, Base64.NO_WRAP))
            put("mimeType", mimeType)
        }
    }

    private fun readHandwritingBytes(path: String): ByteArray? =
        runCatching { openFileInput(path).use { it.readBytes() } }.getOrNull()

    private fun readImageBytes(uri: Uri): ByteArray? =
        runCatching { openImageUriStream(uri)?.use { it.readBytes() } }.getOrNull()

    private fun logExportedImageBack(cardLabel: String, data: String) {
        if (!Log.isLoggable(EXPORT_LOG_TAG, Log.VERBOSE)) return
        Log.v(
            EXPORT_LOG_TAG,
            "Exported image back handwriting for $cardLabel (base64Length=${data.length}, preview=${data.take(LOG_DATA_PREVIEW_CHARS)})"
        )
    }

    private fun logExportedHandwritingBack(cardLabel: String, backObj: JSONObject) {
        if (!Log.isLoggable(EXPORT_LOG_TAG, Log.VERBOSE)) return
        val data = backObj.optString("data")
        Log.v(
            EXPORT_LOG_TAG,
            "Exported handwriting back for $cardLabel (base64Length=${data.length}, preview=${data.take(LOG_DATA_PREVIEW_CHARS)})"
        )
    }

    private fun logImportedHandwriting(
        target: String,
        data: String,
        options: HandwritingOptions,
        isImageBack: Boolean
    ) {
        val typeLabel = if (isImageBack) "image back handwriting" else "handwriting"
        Log.d(
            IMPORT_LOG_TAG,
            "Imported $typeLabel for $target (base64Length=${data.length}, preview=${data.take(LOG_DATA_PREVIEW_CHARS)}, canvas=${options.canvasWidth}x${options.canvasHeight})"
        )
    }

    private fun logImportedImage(cardLabel: String, data: String, mimeType: String) {
        Log.d(
            IMPORT_LOG_TAG,
            "Imported image for $cardLabel (mimeType=$mimeType, base64Length=${data.length}, preview=${data.take(LOG_DATA_PREVIEW_CHARS)})"
        )
    }

    private fun logExportJson(payload: String) {
        if (payload.length > MAX_LOG_JSON_LENGTH) {
            Log.d(
                EXPORT_LOG_TAG,
                "Export payload JSON is large (${payload.length} chars); logging first $MAX_LOG_JSON_LENGTH chars only"
            )
        }
        val truncated = if (payload.length > MAX_LOG_JSON_LENGTH) {
            payload.take(MAX_LOG_JSON_LENGTH) + "…"
        } else {
            payload
        }
        Log.d(EXPORT_LOG_TAG, "Export payload JSON (${payload.length} chars):\n$truncated")
    }

    private fun logImportJson(root: JSONObject) {
        val formatted = root.toString(2)
        val truncated =
            if (formatted.length > MAX_LOG_JSON_LENGTH) formatted.take(MAX_LOG_JSON_LENGTH) + "…" else formatted
        Log.d(IMPORT_LOG_TAG, "Import payload JSON (${formatted.length} chars):\n$truncated")
    }

    private fun decodeBase64Payload(raw: String): ByteArray? {
        val normalized = raw.filterNot(Char::isWhitespace)
        return runCatching { Base64.decode(normalized, Base64.DEFAULT) }.getOrElse {
            runCatching { Base64.decode(normalized, Base64.NO_WRAP) }.getOrNull()
        }
    }

    private fun showImportWarnings(warnings: List<String>) {
        val formatted = formatWarningsForDialog(warnings)
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_import_warnings_title)
            .setMessage(getString(R.string.dialog_import_warnings_message, formatted))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun showExportWarnings(warnings: List<String>, onShare: (() -> Unit)? = null) {
        val formatted = formatWarningsForDialog(warnings)
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_export_warnings_title)
            .setMessage(getString(R.string.dialog_export_warnings_message, formatted))
            .setPositiveButton(android.R.string.ok, null)
            .apply {
                onShare?.let { share ->
                    setNeutralButton(R.string.snackbar_action_share) { _, _ -> share() }
                }
            }
            .show()
    }

    private fun formatWarningsForDialog(warnings: List<String>): String {
        val uniqueWarnings = warnings.distinct()
        return uniqueWarnings.joinToString(separator = "\n• ", prefix = "• ")
    }

    private fun showImportErrorDialog(error: Throwable) {
        val reason = error.localizedMessage ?: error.javaClass.simpleName
        AlertDialog.Builder(this)
            .setTitle(R.string.dialog_import_error_title)
            .setMessage(getString(R.string.dialog_import_error_message, reason))
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun addImportWarning(warnings: MutableList<String>, message: String) {
        warnings += message
        Log.w(TAG, message)
    }

    private fun addExportWarning(warnings: MutableList<String>, message: String) {
        warnings += message
        Log.w(TAG, message)
    }

    private fun buildExportCardLabel(flowName: String, flowIndex: Int, cardIndex: Int, title: String): String {
        val safeFlow = flowName.takeIf { it.isNotBlank() }
            ?: getString(R.string.untitled_flow_name, flowIndex + 1)
        return if (title.isNotBlank()) {
            getString(R.string.debug_export_card_label_with_title, flowIndex + 1, safeFlow, cardIndex + 1, title)
        } else {
            getString(R.string.debug_export_card_label, flowIndex + 1, safeFlow, cardIndex + 1)
        }
    }

    private fun buildImportCardLabel(flowName: String, flowIndex: Int, cardIndex: Int, title: String): String {
        val safeFlow = flowName.takeIf { it.isNotBlank() } ?: getString(R.string.untitled_flow_name, flowIndex + 1)
        val safeTitle = title.takeIf { it.isNotBlank() }
        val flowLabel = getString(R.string.debug_import_flow_label, flowIndex + 1, safeFlow)
        return if (safeTitle != null) {
            getString(R.string.debug_import_card_label_with_title, flowLabel, cardIndex + 1, safeTitle)
        } else {
            getString(R.string.debug_import_card_label, flowLabel, cardIndex + 1)
        }
    }

    private fun importNotes(uri: Uri) {
        lifecycleScope.launch {
            val progressUi = showOperationProgressDialog(
                title = getString(R.string.drawer_import_notes),
                message = getString(R.string.import_progress_counting_message),
                indeterminate = false
            )
            val payload = try {
                withContext(Dispatchers.IO) {
                    val totalCards = countImportCards(uri)
                    runOnUiThread {
                        updateOperationProgress(
                            progressUi,
                            message = getString(R.string.import_progress_cards_message, 0, totalCards),
                            current = 0,
                            total = totalCards
                        )
                    }
                    runCatching {
                        readImportPayload(uri, totalCards) { done, total ->
                            runOnUiThread {
                                updateOperationProgress(
                                    progressUi,
                                    message = getString(R.string.import_progress_cards_message, done, total),
                                    current = done,
                                    total = total
                                )
                            }
                        }
                    }
                }.getOrElse {
                    showImportErrorDialog(it)
                    snackbar(getString(R.string.snackbar_import_failed))
                    return@launch
                }
            } finally {
                progressUi.dismiss()
            }
            if (payload.flows.isEmpty()) {
                snackbar(getString(R.string.snackbar_import_empty))
                return@launch
            }
            if (payload.warnings.isNotEmpty()) {
                showImportWarnings(payload.warnings)
            }
            val baseIndex = flows.size
            var insertedCards = 0
            payload.flows.forEachIndexed { index, importedFlow ->
                val flowId = nextFlowId++
                val flowName = importedFlow.name.takeIf { it.isNotBlank() }
                    ?: defaultFlowName()
                    val newCards = importedFlow.cards.map { importedCard ->
                        val cardId = nextCardId++
                        CardItem(
                            id = cardId,
                            title = importedCard.title,
                            snippet = importedCard.snippet,
                            backSnippet = importedCard.backSnippet,
                            recognizedText = importedCard.recognizedText,
                            textColor = importedCard.textColor,
                            updatedAt = importedCard.updatedAt,
                            image = importedCard.image,
                            handwriting = importedCard.handwriting,
                            imageHandwriting = importedCard.imageHandwriting,
                            stickyNotes = importedCard.stickyNotes.toMutableList(),
                            thermalReceipt = importedCard.thermalReceipt,
                            isCollected = importedCard.collection.isCollected,
                            collectionOriginalIndex = importedCard.collection.originalIndex
                        )
                }.let(::collectedCardsFirst).toMutableList()
                val newFlow = CardFlow(
                    id = flowId,
                    name = flowName,
                    cards = newCards,
                    lastViewedCardId = newCards.firstOrNull()?.id,
                    lastViewedCardIndex = 0,
                    lastViewedCardFocused = false
                )
                insertedCards += newCards.size
                prepareFlowCards(newFlow)
                flows += newFlow
            }
            val insertedFlows = payload.flows.size
            flowAdapter.notifyItemRangeInserted(baseIndex, insertedFlows)
            renderFlowChips(selectedFlowIndex.coerceIn(0, flows.lastIndex))
            updateToolbarSubtitle()
            updateShuffleMenuState()
            indexExistingImageCardText()
            saveState()
            val notesText = resources.getQuantityString(R.plurals.count_notes, insertedCards, insertedCards)
            val flowsText = resources.getQuantityString(R.plurals.count_flows, insertedFlows, insertedFlows)
            snackbar(getString(R.string.snackbar_import_success, notesText, flowsText))
        }
    }

    private fun readImportPayload(
        uri: Uri,
        totalCards: Int,
        onCardProgress: ((done: Int, total: Int) -> Unit)? = null
    ): ImportPayload {
        val createdFiles = mutableListOf<CreatedFile>()
        val warnings = mutableListOf<String>()
        val imageBackPayloads = mutableMapOf<String, String>()
        return try {
            val startedAt = SystemClock.elapsedRealtime()
            val sourceSizeBytes = contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: -1L
            Log.d(
                IMPORT_LOG_TAG,
                "Starting import parse (uri=$uri, sizeBytes=$sourceSizeBytes)"
            )
            val importedFlows = mutableListOf<ImportedFlow>()
            var importedCardTotal = 0
            var parsedCards = 0
            contentResolver.openInputStream(uri)?.use { stream ->
                JsonReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                    reader.beginObject()
                    var flowIndex = 0
                    while (reader.hasNext()) {
                        when (reader.nextName()) {
                            "flows" -> {
                                reader.beginArray()
                                while (reader.hasNext()) {
                                    val flowStartedAt = SystemClock.elapsedRealtime()
                                    val flowObj = readJsonObject(reader)
                                    val flowName = flowObj.optString("name")
                                    val cardsArray = flowObj.optJSONArray("cards") ?: JSONArray()
                                    val cards = mutableListOf<ImportedCard>()
                                    for (cardIndex in 0 until cardsArray.length()) {
                                        val cardObj = cardsArray.optJSONObject(cardIndex) ?: continue
                                        val title = cardObj.optString("title")
                                        val snippet = cardObj.optString("snippet")
                                        val updatedAt = cardObj.optLong("updatedAt", System.currentTimeMillis())
                                        val textColor = parseColorString(cardObj.optString("textColor")) ?: Color.WHITE
                                        val cardLabel = buildImportCardLabel(flowName, flowIndex, cardIndex, title)
                                        val handwriting = decodeHandwritingFromExport(
                                            cardObj.optJSONObject("handwriting"),
                                            createdFiles,
                                            warnings,
                                            cardLabel
                                        )
                                        val image = decodeImageFromExport(
                                            cardObj.optJSONObject("image"),
                                            createdFiles,
                                            warnings,
                                            cardLabel
                                        )
                                        val imageHandwriting = cardObj.optJSONObject("imageHandwriting")?.let {
                                            decodeHandwritingSideFromExport(
                                                it,
                                                createdFiles,
                                                warnings,
                                                cardLabel,
                                                isImageBack = true,
                                                duplicateTracker = imageBackPayloads
                                            )
                                        }
                                        val thermalReceipt = cardObj.optJSONObject("thermalReceipt")?.let { receiptObj ->
                                            decodeHandwritingSideFromExport(
                                                receiptObj, createdFiles, warnings,
                                                "$cardLabel (thermal receipt)", isImageBack = false
                                            )?.let {
                                                ThermalReceipt(
                                                    it,
                                                    receiptObj.optInt("heightPercent", receiptHeightPercent(it)),
                                                    parseReceiptFace(receiptObj)
                                                )
                                            }
                                        }
                                        val stickyNotes = parseStickyNotes(cardObj)
                                        val recognizedText = cardObj.optString("recognizedText").takeIf { it.isNotBlank() }
                                        val backSnippet = cardObj.optString("backSnippet").takeIf { it.isNotBlank() }
                                        cards += ImportedCard(
                                            title,
                                            snippet,
                                            backSnippet,
                                            updatedAt,
                                            textColor,
                                            handwriting,
                                            image,
                                            imageHandwriting,
                                            recognizedText,
                                            stickyNotes,
                                            thermalReceipt,
                                            CardCollectionState.fromJson(cardObj)
                                        )
                                        parsedCards++
                                        onCardProgress?.invoke(parsedCards, totalCards)
                                    }
                                    importedCardTotal += cards.size
                                    importedFlows += ImportedFlow(flowName, cards)
                                    Log.d(
                                        IMPORT_LOG_TAG,
                                        "Parsed flow ${flowIndex + 1} (${flowName}) with ${cards.size} card(s) in ${SystemClock.elapsedRealtime() - flowStartedAt}ms"
                                    )
                                    flowIndex++
                                }
                                reader.endArray()
                            }
                            else -> reader.skipValue()
                        }
                    }
                    reader.endObject()
                }
            } ?: throw IllegalStateException("Unable to open input stream")
            Log.d(
                IMPORT_LOG_TAG,
                "Parsed import payload with ${importedFlows.size} flows and $importedCardTotal cards in ${SystemClock.elapsedRealtime() - startedAt}ms"
            )
            ImportPayload(importedFlows, importedCardTotal, warnings)
        } catch (e: Exception) {
            createdFiles.forEach { created ->
                when (created) {
                    is CreatedFile.Handwriting -> deleteHandwritingFile(created.path)
                    is CreatedFile.Image -> deleteFile(created.path)
                }
            }
            throw e
        }
    }

    private fun countImportCards(uri: Uri): Int {
        var count = 0
        contentResolver.openInputStream(uri)?.use { stream ->
            JsonReader(InputStreamReader(stream, StandardCharsets.UTF_8)).use { reader ->
                reader.beginObject()
                while (reader.hasNext()) {
                    when (reader.nextName()) {
                        "flows" -> {
                            reader.beginArray()
                            while (reader.hasNext()) {
                                reader.beginObject()
                                while (reader.hasNext()) {
                                    when (reader.nextName()) {
                                        "cards" -> {
                                            reader.beginArray()
                                            while (reader.hasNext()) {
                                                reader.skipValue()
                                                count++
                                            }
                                            reader.endArray()
                                        }
                                        else -> reader.skipValue()
                                    }
                                }
                                reader.endObject()
                            }
                            reader.endArray()
                        }
                        else -> reader.skipValue()
                    }
                }
                reader.endObject()
            }
        }
        return count
    }

    private fun readJsonObject(reader: JsonReader): JSONObject {
        val result = JSONObject()
        reader.beginObject()
        while (reader.hasNext()) {
            val key = reader.nextName()
            result.put(key, readJsonValue(reader))
        }
        reader.endObject()
        return result
    }

    private fun readJsonArray(reader: JsonReader): JSONArray {
        val result = JSONArray()
        reader.beginArray()
        while (reader.hasNext()) {
            result.put(readJsonValue(reader))
        }
        reader.endArray()
        return result
    }

    private fun readJsonValue(reader: JsonReader): Any? =
        when (reader.peek()) {
            JsonToken.BEGIN_OBJECT -> readJsonObject(reader)
            JsonToken.BEGIN_ARRAY -> readJsonArray(reader)
            JsonToken.STRING -> reader.nextString()
            JsonToken.BOOLEAN -> reader.nextBoolean()
            JsonToken.NUMBER -> {
                val asString = reader.nextString()
                asString.toLongOrNull() ?: asString.toDoubleOrNull() ?: asString
            }
            JsonToken.NULL -> {
                reader.nextNull()
                JSONObject.NULL
            }
            else -> {
                reader.skipValue()
                JSONObject.NULL
            }
        }

    private fun decodeHandwritingFromExport(
        handwritingObj: JSONObject?,
        createdFiles: MutableList<CreatedFile>,
        warnings: MutableList<String>,
        cardLabel: String
    ): HandwritingContent? {
        if (handwritingObj == null) return null
        val front = decodeHandwritingSideFromExport(handwritingObj, createdFiles, warnings, cardLabel, isImageBack = false)
            ?: return null
        val back = handwritingObj.optJSONObject("back")?.let {
            decodeHandwritingSideFromExport(it, createdFiles, warnings, cardLabel, isImageBack = false)
        }
        return HandwritingContent(front.path, front.options, back)
    }

    private fun decodeHandwritingSideFromExport(
        sideObj: JSONObject,
        createdFiles: MutableList<CreatedFile>,
        warnings: MutableList<String>,
        cardLabel: String,
        isImageBack: Boolean,
        duplicateTracker: MutableMap<String, String>? = null
    ): HandwritingSide? {
        val target = if (isImageBack) getString(R.string.debug_import_image_back, cardLabel) else cardLabel
        val data = sideObj.optString("data").takeIf { it.isNotBlank() }
        if (data == null) {
            addImportWarning(warnings, getString(R.string.debug_import_missing_handwriting, target))
            return null
        }
        duplicateTracker?.let { tracker ->
            val duplicate = tracker.putIfAbsent(data, target)
            if (duplicate != null && duplicate != target) {
                addImportWarning(warnings, getString(R.string.debug_import_duplicate_image_back, target, duplicate))
            }
        }
        val options = parseHandwritingOptionsFromExport(sideObj.optJSONObject("options")) ?: run {
            addImportWarning(warnings, getString(R.string.debug_import_handwriting_options, target))
            return null
        }
        val bytes = decodeBase64Payload(data)
        if (bytes == null) {
            addImportWarning(warnings, getString(R.string.debug_import_handwriting_base64, target))
            return null
        }
        val decodedSize = decodeHandwritingDimensions(bytes)
        if (decodedSize == null) {
            addImportWarning(
                warnings,
                getString(
                    R.string.debug_import_handwriting_dimensions,
                    target,
                    options.canvasWidth,
                    options.canvasHeight
                )
            )
            return null
        }
        val resolvedOptions = if (
            decodedSize.first != options.canvasWidth || decodedSize.second != options.canvasHeight
        ) {
            Log.w(
                IMPORT_LOG_TAG,
                "Handwriting canvas mismatch for $target: expected=${options.canvasWidth}x${options.canvasHeight}, actual=${decodedSize.first}x${decodedSize.second}; importing using actual size"
            )
            options.copy(canvasWidth = decodedSize.first, canvasHeight = decodedSize.second)
        } else {
            options
        }
        val filename = "handwriting_${System.currentTimeMillis()}_${UUID.randomUUID()}.${resolvedOptions.format.extension}"
        //val filename = "handwriting_${'$'}{System.currentTimeMillis()}_${'$'}{UUID.randomUUID()}.${'$'}{options.format.extension}"
        return runCatching {
            openFileOutput(filename, MODE_PRIVATE).use { it.write(bytes) }
            createdFiles += CreatedFile.Handwriting(filename)
            logImportedHandwriting(target, data, resolvedOptions, isImageBack)
            HandwritingSide(filename, resolvedOptions)
        }.getOrElse {
            deleteFile(filename)
            addImportWarning(warnings, getString(R.string.debug_import_handwriting_save, target, it.localizedMessage))
            null
        }
    }

    private fun decodeHandwritingDimensions(bytes: ByteArray): Pair<Int, Int>? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val minEdge = 2
        if (bounds.outWidth < minEdge || bounds.outHeight < minEdge) return null
        return bounds.outWidth to bounds.outHeight
    }

    private fun decodeImageFromExport(
        imageObj: JSONObject?,
        createdFiles: MutableList<CreatedFile>,
        warnings: MutableList<String>,
        cardLabel: String
    ): CardImage? {
        if (imageObj == null) return null
        val data = imageObj.optString("data").takeIf { it.isNotBlank() }
        if (data == null) {
            addImportWarning(warnings, getString(R.string.debug_import_missing_image, cardLabel))
            return null
        }
        val bytes = decodeBase64Payload(data)
        if (bytes == null) {
            addImportWarning(warnings, getString(R.string.debug_import_image_base64, cardLabel))
            return null
        }
        val mimeType = imageObj.optString("mimeType").takeIf { it.isNotBlank() } ?: "image/jpeg"
        val extension = MimeTypeMap.getSingleton().getExtensionFromMimeType(mimeType)
            ?: when (mimeType.lowercase(Locale.ROOT)) {
                "image/png" -> "png"
                "image/webp" -> "webp"
                else -> "jpg"
            }
        val filename = "image_card_${System.currentTimeMillis()}_${UUID.randomUUID()}.$extension"
        return runCatching {
            openFileOutput(filename, MODE_PRIVATE).use { it.write(bytes) }
            createdFiles += CreatedFile.Image(filename)
            val file = File(filesDir, filename)
            logImportedImage(cardLabel, data, mimeType)
            CardImage(Uri.fromFile(file), mimeType, ownedByApp = true)
        }.getOrElse {
            deleteFile(filename)
            addImportWarning(warnings, getString(R.string.debug_import_image_save, cardLabel, it.localizedMessage))
            null
        }
    }

    private fun parseHandwritingOptionsFromExport(optionsObj: JSONObject?): HandwritingOptions? {
        val defaults = defaultHandwritingOptions()
        if (optionsObj == null) return defaults
        val background = parseColorString(optionsObj.optString("backgroundColor")) ?: defaults.backgroundColor
        val brush = parseColorString(optionsObj.optString("brushColor")) ?: defaults.brushColor
        val brushSize = optionsObj.optDouble("brushSizeDp", defaults.brushSizeDp.toDouble()).toFloat()
        val eraserSize = optionsObj.optDouble("eraserSizeDp", defaults.eraserSizeDp.toDouble()).toFloat()
        val width = optionsObj.optInt("canvasWidth", defaults.canvasWidth).coerceAtLeast(1)
        val height = optionsObj.optInt("canvasHeight", defaults.canvasHeight).coerceAtLeast(1)
        val format = HandwritingFormat.fromName(optionsObj.optString("format")) ?: defaults.format
        val paperStyle = HandwritingPaperStyle.fromName(optionsObj.optString("paperStyle")) ?: defaults.paperStyle
        val penType = HandwritingPenType.fromName(optionsObj.optString("penType")) ?: defaults.penType
        val eraserType = HandwritingEraserType.fromName(optionsObj.optString("eraserType")) ?: defaults.eraserType
        return HandwritingOptions(
            backgroundColor = background,
            brushColor = brush,
            brushSizeDp = brushSize.coerceIn(MIN_HANDWRITING_BRUSH_SIZE_DP, MAX_HANDWRITING_BRUSH_SIZE_DP),
            canvasWidth = width,
            canvasHeight = height,
            format = format,
            paperStyle = paperStyle,
            penType = penType,
            eraserSizeDp = eraserSize.coerceIn(MIN_HANDWRITING_ERASER_SIZE_DP, MAX_HANDWRITING_ERASER_SIZE_DP),
            eraserType = eraserType
        )
    }

    private fun updateNotificationFrequency(value: Float, fromUser: Boolean) {
        val min = notificationFrequencySlider.valueFrom
        val max = notificationFrequencySlider.valueTo
        val clamped = value.coerceIn(min, max)
        val rounded = clamped.roundToInt().coerceIn(min.toInt(), max.toInt())
        val changed = notificationFrequencyPerHour != rounded
        notificationFrequencyPerHour = rounded
        updateNotificationFrequencyLabel()
        if (changed) {
            prefs.edit().putInt(KEY_NOTIFICATION_FREQUENCY_PER_HOUR, notificationFrequencyPerHour)
                .apply()
            restartStickyNoteNotificationSchedule()
        }
        if (!fromUser && notificationFrequencySlider.value != rounded.toFloat()) {
            notificationFrequencySlider.value = rounded.toFloat()
        }
    }

    private fun updateNotificationFrequencyLabel() {
        if (::notificationFrequencyValue.isInitialized) {
            notificationFrequencyValue.text = getString(
                R.string.drawer_notification_frequency_value,
                notificationFrequencyPerHour
            )
        }
    }

    private fun updateCardFontSize(value: Float, fromUser: Boolean) {
        val clamped = value.coerceIn(cardFontSizeSlider.valueFrom, cardFontSizeSlider.valueTo)
        val changed = abs(cardFontSizeSp - clamped) >= 0.01f
        cardFontSizeSp = clamped
        updateCardFontSizeLabel()
        if (changed) {
            applyCardFontSizeToAdapters()
            prefs.edit().putFloat(KEY_CARD_FONT_SIZE, cardFontSizeSp).apply()
        }
        if (!fromUser && cardFontSizeSlider.value != clamped) {
            cardFontSizeSlider.value = clamped
        }
    }

    private fun updateCardFontSizeLabel() {
        if (::cardFontSizeValue.isInitialized) {
            cardFontSizeValue.text = getString(R.string.drawer_card_font_size_value, cardFontSizeSp)
        }
    }

    private fun updateCardFontLabel() {
        if (::cardFontNameView.isInitialized) {
            val name = cardFontDisplayName?.takeIf { it.isNotBlank() }
            cardFontNameView.text = if (name != null) {
                getString(R.string.drawer_card_font_named, name)
            } else {
                getString(R.string.drawer_card_font_default)
            }
        }
    }

    private fun applyCardFontSizeToAdapters() {
        flowControllers.forEach { (_, controller) ->
            controller.adapter.setBodyTextSize(cardFontSizeSp)
        }
        searchResultsAdapter?.setBodyTextSize(cardFontSizeSp)
    }

    private fun applyCardTypefaceToAdapters() {
        flowControllers.forEach { (_, controller) ->
            controller.adapter.setBodyTypeface(cardTypeface)
        }
        searchResultsAdapter?.setBodyTypeface(cardTypeface)
    }

    private fun launchFontPicker() {
        pickFontLauncher.launch(
            arrayOf(
                "font/ttf",
                "font/otf",
                "application/x-font-ttf",
                "application/x-font-otf",
                "application/octet-stream"
            )
        )
    }

    private fun importCardFontFromUri(uri: Uri) {
        lifecycleScope.launch {
            val displayName = queryDisplayName(uri) ?: uri.lastPathSegment
            val mime = contentResolver.getType(uri)
            val extension = guessFontExtension(mime, displayName)
            val result = withContext(Dispatchers.IO) {
                try {
                    contentResolver.openInputStream(uri)?.use { input ->
                        copyFontStream(input, extension, displayName)
                    }
                } catch (_: Exception) {
                    null
                }
            }
            if (result != null) {
                applyCardFontFromPath(result.path, result.displayName, announce = true)
            } else {
                snackbar(getString(R.string.snackbar_font_failed))
            }
        }
    }

    private suspend fun copyFontStream(
        input: InputStream,
        extension: String,
        displayName: String?
    ): FontLoadSuccess? {
        return withContext(Dispatchers.IO) {
            runCatching {
                val safeExtension = extension.ifBlank { "ttf" }.lowercase(Locale.ROOT)
                val filename = "card_font_${'$'}{System.currentTimeMillis()}.$safeExtension"
                openFileOutput(filename, MODE_PRIVATE).use { output ->
                    input.copyTo(output)
                }
                FontLoadSuccess(File(filesDir, filename).absolutePath, displayName)
            }.getOrNull()
        }
    }

    private fun applyCardFontFromPath(path: String, displayName: String?, announce: Boolean) {
        val typeface = loadCardTypeface(path)
        if (typeface != null) {
            applyCardTypeface(typeface, path, displayName, announce)
        } else {
            deleteInternalFontFile(path)
            snackbar(getString(R.string.snackbar_font_failed))
        }
    }

    private fun applyCardTypeface(
        typeface: Typeface?,
        path: String?,
        displayName: String?,
        announce: Boolean
    ) {
        val previousPath = cardFontPath
        cardTypeface = typeface
        cardFontPath = path
        cardFontDisplayName = displayName?.takeIf { it.isNotBlank() }
        updateCardFontLabel()
        applyCardTypefaceToAdapters()
        prefs.edit().apply {
            if (cardFontPath != null) putString(KEY_CARD_FONT_PATH, cardFontPath) else remove(KEY_CARD_FONT_PATH)
            if (cardFontDisplayName != null) putString(KEY_CARD_FONT_NAME, cardFontDisplayName) else remove(KEY_CARD_FONT_NAME)
        }.apply()
        if (previousPath != null && previousPath != cardFontPath) {
            deleteInternalFontFile(previousPath)
        }
        if (announce) {
            val message = if (cardTypeface != null) {
                val label = cardFontDisplayName ?: getString(R.string.drawer_card_font)
                getString(R.string.snackbar_font_updated, label)
            } else {
                getString(R.string.snackbar_font_reset)
            }
            snackbar(message)
        }
    }

    private fun resetCardFont() {
        applyCardTypeface(typeface = null, path = null, displayName = null, announce = true)
    }

    private fun loadCardTypeface(path: String): Typeface? {
        if (path.isBlank()) return null
        return runCatching { Typeface.createFromFile(path) }.getOrNull()
    }

    private fun guessFontExtension(mimeType: String?, fileName: String?): String {
        val lowerMime = mimeType?.lowercase(Locale.ROOT)
        return when {
            lowerMime == "font/otf" || lowerMime == "application/x-font-otf" -> "otf"
            lowerMime == "font/ttf" || lowerMime == "application/x-font-ttf" ||
                lowerMime == "application/x-font-truetype" -> "ttf"
            lowerMime == "font/woff" || lowerMime == "application/font-woff" -> "woff"
            else -> fileName?.substringAfterLast('.', "")?.takeIf {
                it.equals("ttf", true) || it.equals("otf", true) || it.equals("woff", true)
            }?.lowercase(Locale.ROOT) ?: "ttf"
        }
    }

    private fun queryDisplayName(uri: Uri): String? {
        return contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
            ?.use { cursor ->
                val index = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (index >= 0 && cursor.moveToFirst()) cursor.getString(index) else null
            }
    }

    private fun deleteInternalFontFile(path: String) {
        runCatching {
            val file = File(path)
            if (file.exists() && file.parentFile == filesDir) {
                file.delete()
            }
        }
    }

    private fun loadState() {
        flows.clear()
        selectedImages.clear()
        flowShuffleStates.clear()

        var highestFlowId = -1L
        var highestCardId = -1L

        val baseHandwritingOptions = defaultHandwritingOptions()
        val flowsJson = prefs.getString(KEY_FLOWS, null)
        if (!flowsJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(flowsJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    var flowId = obj.optLong("id", -1L)
                    if (flowId < 0) flowId = highestFlowId + 1
                    val nameRaw = obj.optString("name")
                    val flow = CardFlow(
                        id = flowId,
                        name = if (nameRaw.isNullOrBlank()) defaultFlowName() else nameRaw
                    )
                    highestFlowId = max(highestFlowId, flowId)
                    val cardsArray = obj.optJSONArray("cards")
                    if (cardsArray != null) {
                        for (j in 0 until cardsArray.length()) {
                            val cardObj = cardsArray.optJSONObject(j) ?: continue
                            var cardId = cardObj.optLong("id", -1L)
                            if (cardId < 0) cardId = highestCardId + 1
                            highestCardId = max(highestCardId, cardId)
                            val handwriting = parseHandwritingContent(cardObj)
                            val stickyNotes = parseStickyNotes(cardObj)
                            flow.cards += CardItem(
                                id = cardId,
                                title = cardObj.optString("title"),
                                snippet = cardObj.optString("snippet"),
                                backSnippet = cardObj.optString("backSnippet").takeIf { it.isNotBlank() },
                                recognizedText = cardObj.optString("recognizedText")
                                    .takeIf { it.isNotBlank() },
                                textColor = parseColorString(cardObj.optString("textColor")) ?: Color.WHITE,
                                updatedAt = cardObj.optLong("updatedAt", System.currentTimeMillis()),
                                image = parseCardImage(cardObj.optJSONObject("image")),
                                handwriting = handwriting,
                                imageHandwriting = cardObj.optJSONObject("imageHandwriting")?.let {
                                    parseHandwritingSide(it, baseHandwritingOptions)
                                },
                                stickyNotes = stickyNotes,
                                video = parseVideoCardData(cardObj.optJSONObject("video")),
                                isCollected = cardObj.optBoolean("isCollected", false),
                                collectionOriginalIndex = cardObj.optInt("collectionOriginalIndex", -1).takeIf { it >= 0 },
                                thermalReceipt = cardObj.optJSONObject("thermalReceipt")?.let { receiptObj ->
                                    parseHandwritingSide(receiptObj, baseHandwritingOptions)?.let {
                                        ThermalReceipt(
                                            it,
                                            receiptObj.optInt("heightPercent", receiptHeightPercent(it)),
                                            parseReceiptFace(receiptObj)
                                        )
                                    }
                                }
                            )
                        }
                    }
                    val hasLastId = obj.has("lastViewedCardId") && !obj.isNull("lastViewedCardId")
                    flow.lastViewedCardId = if (hasLastId) {
                        obj.optLong("lastViewedCardId", -1L).takeIf { it >= 0 }
                    } else null
                    val savedIndex = obj.optInt("lastViewedCardIndex", 0)
                    flow.lastViewedCardIndex = savedIndex.coerceIn(0, max(0, flow.cards.lastIndex))
                    flow.lastViewedCardFocused = obj.optInt("timescapeRibbonVersion", 0) >= 1 &&
                        obj.optBoolean("lastViewedCardFocused", false)
                    val hasBookmarkId = obj.has("bookmarkedCardId") && !obj.isNull("bookmarkedCardId")
                    flow.bookmarkedCardId = if (hasBookmarkId) {
                        obj.optLong("bookmarkedCardId", -1L).takeIf { it >= 0 }
                    } else null
                    val bookmarkedIndex = obj.optInt("bookmarkedCardIndex", 0)
                    flow.bookmarkedCardIndex = bookmarkedIndex.coerceIn(0, max(0, flow.cards.lastIndex))
                    flows += flow
                }
            } catch (_: Exception) {
                flows.clear()
                highestFlowId = -1L
                highestCardId = -1L
            }
        }

        if (flows.isEmpty()) {
            val cardsJson = prefs.getString(KEY_CARDS, null)
            val legacyCards = mutableListOf<CardItem>()
            if (!cardsJson.isNullOrBlank()) {
                try {
                    val arr = JSONArray(cardsJson)
                    for (i in 0 until arr.length()) {
                        val obj = arr.optJSONObject(i) ?: continue
                        val id = obj.optLong("id", -1L)
                        if (id >= 0) highestCardId = max(highestCardId, id)
                        legacyCards += CardItem(
                            id = if (id >= 0) id else ++highestCardId,
                            title = obj.optString("title"),
                            snippet = obj.optString("snippet"),
                            textColor = parseColorString(obj.optString("textColor")) ?: Color.WHITE,
                            updatedAt = obj.optLong("updatedAt", System.currentTimeMillis()),
                            handwriting = null
                        )
                    }
                } catch (_: Exception) {
                    legacyCards.clear()
                }
            }
            val flow = CardFlow(id = VIDEO_FLOW_ID, name = getString(R.string.video_flow_name))
            flow.cards.addAll(legacyCards)
            flows += flow
            highestFlowId = max(highestFlowId, flow.id)
        }

        if (flows.isEmpty()) {
            flows += CardFlow(id = VIDEO_FLOW_ID, name = getString(R.string.video_flow_name))
            highestFlowId = max(highestFlowId, VIDEO_FLOW_ID)
        }

        val savedNextCard = prefs.getLong(KEY_NEXT_CARD_ID, -1L)
        nextCardId = if (savedNextCard >= 0) savedNextCard else (highestCardId + 1).coerceAtLeast(0L)

        val savedNextFlow = prefs.getLong(KEY_NEXT_FLOW_ID, -1L)
        nextFlowId = if (savedNextFlow >= 0) savedNextFlow else (highestFlowId + 1).coerceAtLeast(0L)

        ensureVideoFlow()
        val primaryEditableFlow = flows.firstOrNull { it.id != VIDEO_FLOW_ID }
            ?: CardFlow(id = nextFlowId++, name = defaultFlowName()).also { flows += it }
        val seeded = ensureSeedCards(primaryEditableFlow)
        flows.forEach { prepareFlowCards(it) }
        if (seeded) saveState()

        val imagesJson = prefs.getString(KEY_IMAGES, null)
        if (!imagesJson.isNullOrBlank()) {
            try {
                val arr = JSONArray(imagesJson)
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    when (obj.optString("type")) {
                        "res" -> {
                            val id = obj.optInt("id")
                            val resolvedId = if (id != 0) id else {
                                val name = obj.optString("name")
                                if (name.isNullOrBlank()) 0 else resources.getIdentifier(name, "drawable", packageName)
                            }
                            if (resolvedId != 0) selectedImages += BgImage.Res(resolvedId)
                        }
                        "uri" -> {
                            val value = obj.optString("value")
                            if (!value.isNullOrBlank()) selectedImages += BgImage.UriRef(Uri.parse(value))
                        }
                    }
                }
            } catch (_: Exception) {
                selectedImages.clear()
            }
        }

        val appBackgroundJson = prefs.getString(KEY_APP_BACKGROUND, null)
        appBackgroundPreset = FlowWallpaperPreset.BLUE
        appBackground = if (!appBackgroundJson.isNullOrBlank()) {
            try {
                val obj = JSONObject(appBackgroundJson)
                when (obj.optString("type")) {
                    "preset" -> {
                        val key = obj.optString("key")
                        appBackgroundPreset = FlowWallpaperPreset.fromKey(key) ?: run {
                            Log.w("AppBackground", "Unknown Flow wallpaper preset: $key")
                            FlowWallpaperPreset.BLUE
                        }
                        null
                    }
                    "res" -> {
                        val id = obj.optInt("id")
                        val resolvedId = if (id != 0) id else {
                            val name = obj.optString("name")
                            if (name.isNullOrBlank()) 0 else resources.getIdentifier(name, "drawable", packageName)
                        }
                        if (resolvedId != 0) BgImage.Res(resolvedId) else null
                    }
                    "uri" -> {
                        val value = obj.optString("value")
                        if (!value.isNullOrBlank()) BgImage.UriRef(Uri.parse(value)) else null
                    }
                    else -> null
                }
            } catch (_: Exception) {
                null
            }
        } else null

        selectedFlowIndex = if (flows.isEmpty()) {
            0
        } else {
            prefs.getInt(KEY_SELECTED_FLOW_INDEX, 0).coerceIn(0, flows.lastIndex)
        }
    }

    private fun saveState() {
        captureVisibleFlowStates()
        val flowsArray = JSONArray()
        flows.forEach { flow ->
            val flowObj = JSONObject()
            flowObj.put("id", flow.id)
            flowObj.put("name", flow.name)
            flowObj.put("timescapeRibbonVersion", 1)
            val cardsArray = JSONArray()
            val shuffleState = flowShuffleStates[flow.id]?.also { it.syncWith(flow) }
            val cardsForPersistence = shuffleState?.let { cardsInOriginalOrder(flow, it) } ?: flow.cards
            cardsForPersistence.forEach { card ->
                val obj = JSONObject()
                obj.put("id", card.id)
                obj.put("title", card.title)
                obj.put("snippet", card.snippet)
                card.backSnippet?.let { obj.put("backSnippet", it) }
                card.recognizedText?.let { obj.put("recognizedText", it) }
                obj.put("textColor", colorToString(card.textColor))
                obj.put("updatedAt", card.updatedAt)
                obj.put("isCollected", card.isCollected)
                card.collectionOriginalIndex?.let { obj.put("collectionOriginalIndex", it) }
                card.handwriting?.let { content ->
                    val handwritingObj = JSONObject().apply {
                        put("path", content.path)
                        put("options", handwritingOptionsToJson(content.options))
                        content.back?.let { backSide ->
                            put("back", JSONObject().apply {
                                put("path", backSide.path)
                                put("options", handwritingOptionsToJson(backSide.options))
                            })
                        }
                    }
                    obj.put("handwriting", handwritingObj)
                    obj.put("handwritingPath", content.path)
                    content.back?.path?.let { obj.put("handwritingBackPath", it) }
                }
                card.image?.let { image ->
                    obj.put("image", cardImageToJson(image))
                }
                card.imageHandwriting?.let { back ->
                    obj.put("imageHandwriting", handwritingSideToJson(back))
                }
                card.thermalReceipt?.let { receipt ->
                    obj.put("thermalReceipt", handwritingSideToJson(receipt.side).apply {
                        put("heightPercent", receipt.heightPercent)
                        put("face", receipt.face.name)
                    })
                }
                card.video?.let { video ->
                    obj.put("video", JSONObject().apply {
                        put("sourceUri", video.sourceUri)
                        put("fileName", video.fileName)
                        put("durationMs", video.durationMs)
                        put("modifiedAt", video.modifiedAt)
                        put("width", video.width)
                        put("height", video.height)
                        put("aspectRatio", video.aspectRatio.toDouble())
                        put("fileSizeBytes", video.fileSizeBytes)
                        video.folderLabel?.let { put("folderLabel", it) }
                        video.coverImagePath?.let { put("coverImagePath", it) }
                        video.coverTimestampMs?.let { put("coverTimestampMs", it) }
                        put("sourceFingerprint", video.sourceFingerprint)
                        put("isFavorite", video.isFavorite)
                        put("isHidden", video.isHidden)
                        put("isPinned", video.isPinned)
                        put("watchProgressMs", video.watchProgressMs)
                        put("isPlaying", video.isPlaying)
                    })
                }
                if (card.stickyNotes.isNotEmpty()) {
                    val notesArray = JSONArray()
                    card.stickyNotes.forEach { note ->
                        notesArray.put(JSONObject().apply {
                            put("id", note.id)
                            put("front", note.frontText)
                            put("back", note.backText)
                            put("color", colorToString(note.color))
                            put("rotation", note.rotation.toDouble())
                        })
                    }
                    obj.put("stickyNotes", notesArray)
                }
                cardsArray.put(obj)
            }
            flowObj.put("cards", cardsArray)
            val position = flowSearchReturnState?.positionFor(flow) ?: CardFlowPosition(
                flow.lastViewedCardId, flow.lastViewedCardIndex, flow.lastViewedCardFocused
            )
            if (position.cardId != null) {
                flowObj.put("lastViewedCardId", position.cardId)
            } else {
                flowObj.put("lastViewedCardId", JSONObject.NULL)
            }
            flowObj.put("lastViewedCardIndex", position.index)
            flowObj.put("lastViewedCardFocused", position.focused)
            if (flow.bookmarkedCardId != null) {
                flowObj.put("bookmarkedCardId", flow.bookmarkedCardId)
            } else {
                flowObj.put("bookmarkedCardId", JSONObject.NULL)
            }
            flowObj.put("bookmarkedCardIndex", flow.bookmarkedCardIndex)
            flowsArray.put(flowObj)
        }

        val imagesArray = JSONArray()
        selectedImages.forEach { img ->
            val obj = JSONObject()
            when (img) {
                is BgImage.Res -> {
                    obj.put("type", "res")
                    obj.put("id", img.id)
                    runCatching { resources.getResourceEntryName(img.id) }
                        .getOrNull()?.let { obj.put("name", it) }
                }
                is BgImage.UriRef -> {
                    obj.put("type", "uri")
                    obj.put("value", img.uri.toString())
                }
            }
            imagesArray.put(obj)
        }

        val appBackgroundObj = JSONObject()
        when (val bg = appBackground) {
            is BgImage.Res -> {
                appBackgroundObj.put("type", "res")
                appBackgroundObj.put("id", bg.id)
                runCatching { resources.getResourceEntryName(bg.id) }
                    .getOrNull()?.let { appBackgroundObj.put("name", it) }
            }
            is BgImage.UriRef -> {
                appBackgroundObj.put("type", "uri")
                appBackgroundObj.put("value", bg.uri.toString())
            }
            null -> {
                if (appBackgroundPreset != FlowWallpaperPreset.BLUE) {
                    appBackgroundObj.put("type", "preset")
                    appBackgroundObj.put("key", appBackgroundPreset.key)
                }
            }
        }

        with(prefs.edit()) {
            putString(KEY_FLOWS, flowsArray.toString())
            putString(KEY_IMAGES, imagesArray.toString())
            if (appBackground != null || appBackgroundPreset != FlowWallpaperPreset.BLUE) {
                putString(KEY_APP_BACKGROUND, appBackgroundObj.toString())
            } else remove(KEY_APP_BACKGROUND)
            putLong(KEY_NEXT_CARD_ID, nextCardId)
            putLong(KEY_NEXT_FLOW_ID, nextFlowId)
            val searchReturnIndex = flowSearchReturnState?.let { state ->
                flows.indexOfFirst { it.id == state.flowId }.takeIf { it >= 0 }
            }
            val currentIndex = if (flows.isEmpty()) 0 else
                (searchReturnIndex ?: selectedFlowIndex).coerceIn(0, flows.lastIndex)
            putInt(KEY_SELECTED_FLOW_INDEX, currentIndex)
            putFloat(KEY_CARD_FONT_SIZE, cardFontSizeSp)
            if (cardFontPath != null) putString(KEY_CARD_FONT_PATH, cardFontPath) else remove(KEY_CARD_FONT_PATH)
            if (cardFontDisplayName != null) putString(KEY_CARD_FONT_NAME, cardFontDisplayName) else remove(KEY_CARD_FONT_NAME)
            putBoolean(KEY_TWO_FLOW_LANDSCAPE_ENABLED, isTwoFlowLandscapeEnabled)
            remove(KEY_CARDS)
            apply()
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        drawerSections.saveState(outState)
        pendingPdfImportFlowId?.let { outState.putLong(STATE_PENDING_PDF_IMPORT_FLOW_ID, it) }
        pendingExportFlowId?.let { outState.putLong(STATE_PENDING_EXPORT_FLOW_ID, it) }
        pendingExportFileName?.let { outState.putString(STATE_PENDING_EXPORT_FILE_NAME, it) }
        pendingImageCardRequest?.toBundle()?.let { bundle ->
            outState.putBundle(STATE_PENDING_IMAGE_CARD_REQUEST, bundle)
        }
        outState.putBoolean(STATE_HAS_SENT_STARTUP_STICKY_NOTE, hasDispatchedStartupStickyNote)
        super.onSaveInstanceState(outState)
    }

    override fun onNewIntent(intent: Intent?) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleStickyNoteIntent(intent)
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == REQUEST_CODE_POST_NOTIFICATIONS) {
            val granted = grantResults.isNotEmpty() &&
                grantResults[0] == PackageManager.PERMISSION_GRANTED
            if (granted) {
                pendingStickyNoteNotificationTarget?.let {
                    showStickyNoteNotification(it)
                    hasDispatchedStartupStickyNote = true
                }
            }
            pendingStickyNoteNotificationTarget = null
        }
    }

    override fun onStop() {
        if (::cardMovePagerDragController.isInitialized) cardMovePagerDragController.cancel()
        if (::flowMotion.isInitialized) flowMotion.finish()
        if (::flowChipDragController.isInitialized) flowChipDragController.cancel()
        samsungSpenRemoteBridge?.disconnect()
        super.onStop()
        videoProgressPersistJob?.cancel()
        saveState()
    }

    override fun onDestroy() {
        if (::cardMovePagerDragController.isInitialized) cardMovePagerDragController.dispose()
        if (::flowMotion.isInitialized) flowMotion.dispose()
        if (::flowChipDragController.isInitialized) flowChipDragController.dispose()
        samsungSpenRemoteBridge?.disconnect()
        samsungSpenRemoteBridge = null
        dismissSearchResultsDialog()
        stickyNoteNotificationJob?.cancel()
        stickyNoteNotificationJob = null
        lanServer?.stop()
        lanServer = null
        textToSpeech?.stop()
        textToSpeech?.shutdown()
        textToSpeech = null
        textToSpeechReady = false
        textToSpeechInitializing = false
        pendingTextToSpeechRequests.clear()
        super.onDestroy()
    }

    private fun ensureVideoFlow() {
        val existingIndex = flows.indexOfFirst { it.id == VIDEO_FLOW_ID }
        if (existingIndex >= 0) {
            val flow = flows[existingIndex]
            flow.name = getString(R.string.video_flow_name)
            if (existingIndex != 0) {
                flows.removeAt(existingIndex)
                flows.add(0, flow)
            }
            return
        }
        flows.add(0, CardFlow(id = VIDEO_FLOW_ID, name = getString(R.string.video_flow_name)))
    }

    private fun refreshVideoFlow(showSnackbar: Boolean = false) {
        val videoFlow = flows.firstOrNull { it.id == VIDEO_FLOW_ID } ?: return
        val shouldScrollToTop = showSnackbar
        val folderValue = prefs.getString(KEY_VIDEO_SOURCE_URI, null)
        if (folderValue.isNullOrBlank()) {
            videoFlow.cards.clear()
            videoFlow.cards += CardItem(
                id = VIDEO_EMPTY_CARD_ID,
                title = getString(R.string.video_empty_title),
                snippet = getString(R.string.video_empty_snippet),
                updatedAt = System.currentTimeMillis()
            )
            refreshFlow(videoFlow, scrollToTop = shouldScrollToTop)
            if (showSnackbar) snackbar(getString(R.string.snackbar_video_folder_missing))
            return
        }
        val folderUri = Uri.parse(folderValue)
        val previousByUri = videoFlow.cards.mapNotNull { card ->
            val source = card.video?.sourceUri ?: return@mapNotNull null
            source to card
        }.toMap()
        val scanned = runCatching { scanVideoDocuments(folderUri) }.getOrElse {
            if (showSnackbar) snackbar(getString(R.string.snackbar_video_refresh_failed))
            return
        }
        val cards = scanned.map { meta ->
            val previous = previousByUri[meta.sourceUri]
            val stableId = stableVideoCardId(meta.sourceUri)
            val priorVideo = previous?.video
            val cover = ensureVideoCover(
                sourceUri = Uri.parse(meta.sourceUri),
                cardId = stableId,
                durationMs = meta.durationMs,
                previousCoverPath = priorVideo?.coverImagePath,
                previousTimestamp = priorVideo?.coverTimestampMs
            )
            CardItem(
                id = stableId,
                title = meta.fileName.substringBeforeLast('.'),
                snippet = meta.folderLabel ?: "",
                textColor = Color.WHITE,
                updatedAt = meta.modifiedAt,
                video = VideoCardData(
                    sourceUri = meta.sourceUri,
                    fileName = meta.fileName,
                    durationMs = meta.durationMs,
                    modifiedAt = meta.modifiedAt,
                    width = meta.width,
                    height = meta.height,
                    aspectRatio = meta.aspectRatio,
                    fileSizeBytes = meta.fileSizeBytes,
                    folderLabel = meta.folderLabel,
                    coverImagePath = cover.first,
                    coverTimestampMs = cover.second,
                    sourceFingerprint = meta.sourceFingerprint,
                    isFavorite = priorVideo?.isFavorite ?: false,
                    isHidden = priorVideo?.isHidden ?: false,
                    isPinned = priorVideo?.isPinned ?: false,
                    watchProgressMs = priorVideo?.watchProgressMs ?: 0L,
                    isPlaying = priorVideo?.isPlaying ?: true
                )
            )
        }.sortedByDescending { it.updatedAt }

        videoFlow.cards.clear()
        if (cards.isEmpty()) {
            videoFlow.cards += CardItem(
                id = VIDEO_EMPTY_CARD_ID,
                title = getString(R.string.video_empty_title),
                snippet = getString(R.string.video_empty_snippet),
                updatedAt = System.currentTimeMillis()
            )
        } else {
            videoFlow.cards += cards
        }
        refreshFlow(videoFlow, scrollToTop = shouldScrollToTop)
        if (showSnackbar) {
            val count = cards.size
            snackbar(getString(R.string.snackbar_video_refresh_complete, count))
        }
        saveState()
    }

    private data class ScannedVideo(
        val sourceUri: String,
        val fileName: String,
        val durationMs: Long,
        val modifiedAt: Long,
        val width: Int,
        val height: Int,
        val aspectRatio: Float,
        val fileSizeBytes: Long,
        val folderLabel: String?,
        val sourceFingerprint: String
    )

    private fun scanVideoDocuments(rootUri: Uri): List<ScannedVideo> {
        val includeSubfolders = prefs.getBoolean(KEY_VIDEO_INCLUDE_SUBFOLDERS, true)
        val rootId = DocumentsContract.getTreeDocumentId(rootUri)
        val queue = ArrayDeque<String>()
        queue.add(rootId)
        val out = mutableListOf<ScannedVideo>()
        while (queue.isNotEmpty()) {
            val parentId = queue.removeFirst()
            val childrenUri = DocumentsContract.buildChildDocumentsUriUsingTree(rootUri, parentId)
            contentResolver.query(
                childrenUri,
                arrayOf(
                    DocumentsContract.Document.COLUMN_DOCUMENT_ID,
                    DocumentsContract.Document.COLUMN_DISPLAY_NAME,
                    DocumentsContract.Document.COLUMN_MIME_TYPE,
                    DocumentsContract.Document.COLUMN_LAST_MODIFIED,
                    DocumentsContract.Document.COLUMN_SIZE
                ),
                null,
                null,
                null
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val modifiedCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                val sizeCol = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_SIZE)
                while (cursor.moveToNext()) {
                    val docId = cursor.getString(idCol)
                    val name = cursor.getString(nameCol) ?: continue
                    val mime = cursor.getString(mimeCol).orEmpty()
                    val isDir = mime == DocumentsContract.Document.MIME_TYPE_DIR
                    if (isDir) {
                        if (includeSubfolders) queue.add(docId)
                        continue
                    }
                    val documentUri = DocumentsContract.buildDocumentUriUsingTree(rootUri, docId)
                    if (!isSupportedVideo(name, mime)) continue
                    val modifiedAt = cursor.getLong(modifiedCol).coerceAtLeast(0L)
                    val size = cursor.getLong(sizeCol).coerceAtLeast(0L)
                    val retriever = MediaMetadataRetriever()
                    val parsed = runCatching {
                        retriever.setDataSource(this, documentUri)
                        val duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                        val width = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull() ?: 0
                        val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull() ?: 0
                        Triple(duration, width, height)
                    }.getOrNull()
                    runCatching { retriever.release() }
                    if (parsed == null) continue
                    val (durationMs, width, height) = parsed
                    val aspect = if (width > 0 && height > 0) width.toFloat() / height.toFloat() else 16f / 9f
                    out += ScannedVideo(
                        sourceUri = documentUri.toString(),
                        fileName = name,
                        durationMs = durationMs,
                        modifiedAt = modifiedAt,
                        width = width,
                        height = height,
                        aspectRatio = aspect,
                        fileSizeBytes = size,
                        folderLabel = docId.substringBeforeLast('/').substringAfterLast('/'),
                        sourceFingerprint = "$docId:$modifiedAt:$size"
                    )
                }
            }
        }
        return out
    }

    private fun isSupportedVideo(fileName: String, mime: String): Boolean {
        if (mime.startsWith("video/")) return true
        val ext = fileName.substringAfterLast('.', "").lowercase(Locale.US)
        return ext in SUPPORTED_VIDEO_EXTENSIONS
    }

    private fun stableVideoCardId(sourceUri: String): Long {
        val raw = sourceUri.hashCode().toLong()
        return VIDEO_CARD_ID_BASE + kotlin.math.abs(raw)
    }

    private fun ensureVideoCover(
        sourceUri: Uri,
        cardId: Long,
        durationMs: Long,
        previousCoverPath: String?,
        previousTimestamp: Long?
    ): Pair<String?, Long?> {
        if (!previousCoverPath.isNullOrBlank() && previousTimestamp != null) {
            val file = File(previousCoverPath)
            if (file.exists()) return previousCoverPath to previousTimestamp
        }
        val retriever = MediaMetadataRetriever()
        val coverDir = File(filesDir, "video_covers").apply { mkdirs() }
        val coverFile = File(coverDir, "cover_$cardId.jpg")
        return runCatching {
            retriever.setDataSource(this, sourceUri)
            val random = Random((cardId xor (cardId ushr 32)).toInt())
            val safeStart = 3_000L
            val safeEnd = (durationMs - 1_000L).coerceAtLeast(safeStart + 1L)
            var selectedTimestamp = if (durationMs > safeStart) random.nextLong(safeStart, safeEnd) else 0L
            var bitmap = retriever.getFrameAtTime(selectedTimestamp * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            repeat(3) {
                if (bitmap != null && !isFrameTooDark(bitmap!!)) return@repeat
                selectedTimestamp = if (durationMs > safeStart) random.nextLong(safeStart, safeEnd) else 0L
                bitmap = retriever.getFrameAtTime(selectedTimestamp * 1000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            }
            if (bitmap == null) return@runCatching null to null
            FileOutputStream(coverFile).use { stream ->
                bitmap!!.compress(Bitmap.CompressFormat.JPEG, 88, stream)
            }
            bitmap!!.recycle()
            coverFile.absolutePath to selectedTimestamp
        }.getOrElse { null to null }.also {
            runCatching { retriever.release() }
        }
    }

    private fun isFrameTooDark(bitmap: Bitmap): Boolean {
        val width = bitmap.width.coerceAtLeast(1)
        val height = bitmap.height.coerceAtLeast(1)
        val stepX = (width / 8).coerceAtLeast(1)
        val stepY = (height / 8).coerceAtLeast(1)
        var samples = 0
        var luminance = 0.0
        var x = 0
        while (x < width) {
            var y = 0
            while (y < height) {
                val pixel = bitmap.getPixel(x, y)
                val r = Color.red(pixel)
                val g = Color.green(pixel)
                val b = Color.blue(pixel)
                luminance += (0.2126 * r + 0.7152 * g + 0.0722 * b)
                samples++
                y += stepY
            }
            x += stepX
        }
        return samples == 0 || (luminance / samples) < 28.0
    }

    private fun defaultFlowName(): String {
        val baseName = SimpleDateFormat("M/d", Locale.getDefault()).format(Date())
        return getString(R.string.default_flow_name, baseName)
    }

    private inner class FlowPagerAdapter : RecyclerView.Adapter<FlowPagerAdapter.FlowVH>() {
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FlowVH {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.page_card_flow, parent, false)
            val recycler = view.findViewById<RecyclerView>(R.id.recyclerFlowCards)
            val cardCountView = view.findViewById<TextView>(R.id.cardCountIndicator)
            val bookmarkButton = view.findViewById<ImageButton>(R.id.buttonFlowBookmark)
            val flipButton = view.findViewById<ImageButton>(R.id.buttonFlowFlip)
            val inactiveOverlay = view.findViewById<View>(R.id.inactiveFlowOverlay)
            val layoutManager = createLayoutManager(flowPaneViewportWidth())
            recycler.layoutManager = layoutManager
            installTwoFlowSwipeNavigation(recycler)
            lateinit var holder: FlowVH
            inactiveOverlay.setOnClickListener {
                val target = holder.bindingAdapterPosition
                if (target != RecyclerView.NO_POSITION) activateFlowPane(target)
            }
            val touchSlop = ViewConfiguration.get(this@MainActivity).scaledTouchSlop
            var overlayDownX = 0f
            var overlayDownY = 0f
            inactiveOverlay.setOnTouchListener { overlay, event ->
                when (event.actionMasked) {
                    MotionEvent.ACTION_DOWN -> {
                        overlayDownX = event.x
                        overlayDownY = event.y
                    }
                    MotionEvent.ACTION_UP -> {
                        val dx = event.x - overlayDownX
                        val dy = event.y - overlayDownY
                        if (kotlin.math.abs(dx) > touchSlop &&
                            kotlin.math.abs(dx) > kotlin.math.abs(dy)
                        ) {
                            navigateTwoFlowSwipe(dx)
                        } else {
                            overlay.performClick()
                        }
                    }
                }
                true
            }
            recycler.setHasFixedSize(true)
            recycler.itemAnimator = DefaultItemAnimator().apply {
                moveDuration = CARD_COLLECTION_MOVE_ANIMATION_MS
                addDuration = CARD_COLLECTION_MOVE_ANIMATION_MS
                removeDuration = CARD_COLLECTION_MOVE_ANIMATION_MS
                changeDuration = CARD_COLLECTION_MOVE_ANIMATION_MS
            }
            recycler.overScrollMode = RecyclerView.OVER_SCROLL_NEVER

                val adapter = CardsAdapter(
                    cardTint,
                    onItemClick = { index -> holder.onCardTapped(index) },
                    onItemDoubleClick = { card, index -> Log.d("DoubleClick", "onItemDoubleClick: index=$index, card=$card")
                        holder.onCardDoubleTapped(card, index) },
                    onItemLongPress = { index, view -> holder.onCardLongPressed(index, view) },
                    onItemCollapse = { index ->
                        if (layoutManager.currentSelectionIndex() == index) layoutManager.clearFocus()
                    },
                    onStickyNotesClick = { card -> holder.onStickyNotesTapped(card) },
                    onCollectionClick = { card, cardView -> holder.onCollectionTapped(card, cardView) },
                    onTitleSpeakClick = { card -> speakCardTitle(card) },
                    onReceiptClick = { card, face -> showReceiptOptions(card, face) },
                    onVideoProgressChanged = { cardId, progressMs, durationMs ->
                        updateVideoWatchProgress(cardId, progressMs, durationMs)
                    },
                    onVideoPlaybackStateChanged = { cardId, isPlaying ->
                        updateVideoPlaybackState(cardId, isPlaying)
                    }
                )
            adapter.setBodyTextSize(cardFontSizeSp)
            adapter.setBodyTypeface(cardTypeface)
            recycler.adapter = adapter
            holder = FlowVH(view, recycler, layoutManager, adapter, cardCountView, bookmarkButton, flipButton)
            return holder
        }

        override fun onBindViewHolder(holder: FlowVH, position: Int) {
            val flow = flows[position]
            holder.bind(flow)
        }

        override fun getItemCount(): Int = flows.size

        override fun onViewAttachedToWindow(holder: FlowVH) {
            super.onViewAttachedToWindow(holder)
            holder.boundFlowId?.let { flowControllers[it]?.updateVideoPlaybackVisibility() }
        }

        override fun onViewDetachedFromWindow(holder: FlowVH) {
            holder.adapter.setVideoPlaybackEnabled(false)
            super.onViewDetachedFromWindow(holder)
        }

        override fun onViewRecycled(holder: FlowVH) {
            holder.boundFlowId?.let {
                persistControllerState(it)
                flowControllers.remove(it)?.dispose()
            }
            super.onViewRecycled(holder)
        }

        inner class FlowVH(
            view: View,
            val recycler: RecyclerView,
            val layoutManager: RightRailFlowLayoutManager,
            val adapter: CardsAdapter,
            val cardCountView: TextView,
            val bookmarkButton: ImageButton,
            val flipButton: ImageButton
        ) : RecyclerView.ViewHolder(view) {
            var boundFlowId: Long? = null

            fun bind(flow: CardFlow) {
                boundFlowId?.let {
                    persistControllerState(it)
                    flowControllers.remove(it)?.dispose()
                }
                boundFlowId = flow.id
                val controller = FlowPageController(flow.id, recycler, layoutManager, adapter, cardCountView,
                    bookmarkButton, flipButton)
                flowControllers[flow.id] = controller
                adapter.setBodyTextSize(cardFontSizeSp)
                adapter.setBodyTypeface(cardTypeface)
                adapter.setGlobalVideoMuted(isGlobalVideoMuted)
                adapter.setActiveVideoCardId(null)
                controller.updateDisplayedCards(
                    flow = flow,
                    query = flowSearchQueryNormalized,
                    shouldRestoreState = flowSearchQueryNormalized.isEmpty(),
                    shouldScrollToTop = flowSearchQueryNormalized.isNotEmpty()
                )
            }

            fun onCardTapped(index: Int) {
                if (bindingAdapterPosition == RecyclerView.NO_POSITION) return
                if (adapter.getItemAt(index) == null) return
                hideFlowLabelsWidget()
                if (layoutManager.isFocused(index)) {
                    if (adapter.canFlipCardAt(index)) {
                        val vh = recycler.findViewHolderForAdapterPosition(index) as? CardsAdapter.VH
                        if (vh != null && adapter.toggleCardFace(vh) != null) {
                            return
                        }
                    }
                    layoutManager.clearFocus()
                } else {
                    val flow = flows.getOrNull(bindingAdapterPosition) ?: return
                    flowControllers[flow.id]?.expandCard(index)
                }
            }

            fun onCardDoubleTapped(card: CardItem, index: Int) {
                val flow = flows.getOrNull(bindingAdapterPosition) ?: return
                val cardIndex = flow.cards.indexOfFirst { it.id == card.id }
                if (cardIndex == -1) return
                val targetCard = flow.cards[cardIndex]
                val face = adapter.currentFaceForId(card.id)
                Log.d(
                    "DoubleClick",
                    "Target card: id=${targetCard.id}, imageUri=${targetCard.image?.uri}, face=$face"
                )
                editCard(flow, targetCard, face)
            }

            fun onStickyNotesTapped(card: CardItem) {
                val flow = flows.getOrNull(bindingAdapterPosition) ?: return
                val target = flow.cards.firstOrNull { it.id == card.id } ?: return
                showStickyNotesDialog(flow, target)
            }

            fun onCollectionTapped(card: CardItem, cardView: View) {
                val flow = flows.getOrNull(bindingAdapterPosition) ?: return
                val target = flow.cards.firstOrNull { it.id == card.id } ?: run {
                    Log.w(TAG, "Ignoring collection click for missing card ${card.id} in Flow ${flow.id}")
                    return
                }
                animateCollectionThrow(cardView, movingUp = !target.isCollected)
                toggleCardCollection(flow, target.id)
            }

            fun onCardLongPressed(index: Int, cardView: View): Boolean {
                if (bindingAdapterPosition == RecyclerView.NO_POSITION) return false
                if (!layoutManager.isFocused(index)) return false
                val flow = flows.getOrNull(bindingAdapterPosition) ?: return false
                val card = adapter.getItemAt(index) ?: return false
                return startCardMoveDrag(cardView, flow, card)
            }
        }
    }

    private inner class FlowPageController(
        val flowId: Long,
        val recycler: RecyclerView,
        val layoutManager: RightRailFlowLayoutManager,
        val adapter: CardsAdapter,
        val cardCountView: TextView,
        val bookmarkButton: ImageButton,
        val flipButton: ImageButton
    ) {
        var cardsReadyForTransition = false
            private set
        private var pendingActiveVideoCardId: Long? = null
        private var pendingVideoCardUpdateAttempts: Int = 0
        private val applyActiveVideoCardRunnable = object : Runnable {
            override fun run() {
                if (!recycler.isAttachedToWindow) {
                    pendingVideoCardUpdateAttempts = 0
                    return
                }
                if (recycler.isComputingLayout) {
                    if (pendingVideoCardUpdateAttempts < MAX_VIDEO_CARD_UPDATE_RETRIES) {
                        pendingVideoCardUpdateAttempts += 1
                        recycler.post(this)
                    } else {
                        pendingVideoCardUpdateAttempts = 0
                    }
                    return
                }
                pendingVideoCardUpdateAttempts = 0
                adapter.setActiveVideoCardId(
                    pendingActiveVideoCardId.takeIf { isVideoPlaybackVisible() }
                )
            }
        }
        private var activeQuery: String = ""
        private var indicatorTotal: Int = 0
        private var lastHapticSelection: Int? = null
        private var pendingKeyboardSelectionIndex: Int? = null
        private var pendingSelectionFocus = false
        private var pendingRestorationPosition: CardFlowPosition? = null
        private val selectionCallback: (Int?) -> Unit = { index ->
            vibrateOnCardChange(index)
            updateCardCounter(index)
            maybeAutoPlayCenteredVideo(index)
        }
        private val scrollListener = object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (pendingRestorationPosition != null) return
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) {
                    pendingKeyboardSelectionIndex = null
                    pendingSelectionFocus = false
                }
                if (newState == RecyclerView.SCROLL_STATE_IDLE) {
                    layoutManager.settleScrollIfNeeded {
                        val pendingTarget = pendingKeyboardSelectionIndex
                        pendingKeyboardSelectionIndex = null
                        val flow = owningFlow()
                        if (pendingTarget != null && flow != null && adapter.itemCount > 0) {
                            val target = pendingTarget.coerceIn(0, adapter.itemCount - 1)
                            if (pendingSelectionFocus && layoutManager.hasSelection()) {
                                layoutManager.restoreState(target, focus = true)
                            } else {
                                layoutManager.restoreState(target, focus = false)
                                if (pendingSelectionFocus) layoutManager.focus(target)
                            }
                            captureState(flow)
                        } else {
                            flow?.let { captureState(it) }
                        }
                        updateCardCounter(layoutManager.currentSelectionIndex())
                        maybeAutoPlayCenteredVideo(layoutManager.currentSelectionIndex())
                    }
                }
            }
        }
        private val emptyAreaTapDetector = GestureDetectorCompat(
            this@MainActivity,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onSingleTapUp(e: MotionEvent): Boolean {
                    if (layoutManager.hasCardUnder(e.x, e.y)) return false
                    onEmptyAreaTapped()
                    return true
                }
            }
        )
        private val emptyAreaTouchListener = object : RecyclerView.SimpleOnItemTouchListener() {
            override fun onInterceptTouchEvent(rv: RecyclerView, e: MotionEvent): Boolean {
                return emptyAreaTapDetector.onTouchEvent(e)
            }
        }

        init {
            recycler.addOnScrollListener(scrollListener)
            recycler.addOnItemTouchListener(emptyAreaTouchListener)
            layoutManager.selectionListener = selectionCallback
            cardCountView.isVisible = false
            bookmarkButton.isVisible = false
            flipButton.isVisible = false
            flipButton.setOnClickListener {
                if (!flipCurrentMainCard()) {
                    snackbar(getString(R.string.snackbar_card_flip_unavailable))
                }
            }
            bookmarkButton.setOnClickListener {
                val flow = owningFlow() ?: return@setOnClickListener
                if (flow.bookmarkedCardId == null) {
                    bookmarkCurrentCard(flow)
                } else {
                    scrollToBookmarkedCard(flow)
                }
            }
            bookmarkButton.setOnLongClickListener {
                val flow = owningFlow() ?: return@setOnLongClickListener false
                bookmarkCurrentCard(flow)
                true
            }
            bookmarkButtonPosition.attach(bookmarkButton)
            flipButtonPosition.attach(flipButton)
        }

        fun updateDisplayedCards(
            flow: CardFlow,
            query: String,
            shouldRestoreState: Boolean,
            shouldScrollToTop: Boolean,
            positionToRestore: CardFlowPosition? = null
        ) {
            if (positionToRestore != null) {
                pendingRestorationPosition = positionToRestore
                pendingKeyboardSelectionIndex = null
                pendingSelectionFocus = false
                recycler.stopScroll()
            } else if (shouldScrollToTop) {
                pendingRestorationPosition = null
            }
            cardsReadyForTransition = false
            activeQuery = query
            val displayed = filterCardsForSearch(flow.cards, query)
            indicatorTotal = displayed.size
            if (indicatorTotal == 0) {
                cardCountView.isVisible = false
                cardCountView.text = ""
            }
            adapter.submitList(displayed) {
                handleListCommitted(flow, displayed, shouldRestoreState, shouldScrollToTop)
                cardsReadyForTransition = true
                recycler.postInvalidateOnAnimation()
            }
        }

        fun restoreState(flow: CardFlow, position: CardFlowPosition? = null) {
            if (activeQuery.isNotBlank() && position == null) {
                layoutManager.clearFocus()
                layoutManager.restoreState(0, false)
                return
            }
            val resolved = (position ?: CardFlowPosition(
                flow.lastViewedCardId, flow.lastViewedCardIndex, flow.lastViewedCardFocused
            )).restoreTo(flow, adapter.currentList)
            layoutManager.restoreState(resolved.index, resolved.focused)
        }

        fun captureState(flow: CardFlow) {
            // The adapter still contains the old list until the restoration diff commits.
            if (pendingRestorationPosition != null) return
            displayedPosition().restoreTo(flow, adapter.currentList)
        }

        fun displayedPosition(): CardFlowPosition {
            if (adapter.itemCount == 0) {
                return CardFlowPosition(null, 0, false)
            }
            val selectedIndex = layoutManager.currentSelectionIndex()
            val nearest = layoutManager.nearestIndex().coerceIn(0, adapter.itemCount - 1)
            val resolved = selectedIndex?.coerceIn(0, adapter.itemCount - 1) ?: nearest
            return CardFlowPosition(adapter.getItemAt(resolved)?.id, resolved, layoutManager.hasSelection())
        }

        fun moveSelectionBy(delta: Int, flow: CardFlow): Boolean {
            if (pendingRestorationPosition != null) return true
            if (adapter.itemCount == 0) return false
            val current = pendingKeyboardSelectionIndex
                ?: layoutManager.currentSelectionIndex()
                ?: layoutManager.nearestIndex().coerceIn(0, adapter.itemCount - 1)
            val target = (current + delta).coerceIn(0, adapter.itemCount - 1)
            val expand = if (pendingKeyboardSelectionIndex != null) pendingSelectionFocus else layoutManager.hasSelection()
            pendingKeyboardSelectionIndex = null
            recycler.stopScroll()
            pendingKeyboardSelectionIndex = target
            pendingSelectionFocus = expand
            val scrollDelta = layoutManager.offsetTo(target)
            if (!expand) layoutManager.clearFocus(immediate = true)
            if (abs(scrollDelta) > 1) {
                recycler.smoothScrollBy(
                    if (layoutManager.isHorizontal) scrollDelta else 0,
                    if (layoutManager.isHorizontal) 0 else scrollDelta
                )
            } else {
                pendingKeyboardSelectionIndex = null
                layoutManager.restoreState(target, focus = expand)
                captureState(flow)
            }
            updateCardCounter(target)
            maybeAutoPlayCenteredVideo(layoutManager.currentSelectionIndex())
            return true
        }

        fun flipCurrentMainCard(): Boolean {
            if (adapter.itemCount == 0) return false
            val index = layoutManager.currentSelectionIndex()
                ?: layoutManager.nearestIndex().coerceIn(0, adapter.itemCount - 1)
            if (!layoutManager.hasSelection()) return expandCard(index)
            if (!layoutManager.isFocused(index)) return false
            if (!adapter.canFlipCardAt(index)) return false
            val viewHolder = recycler.findViewHolderForAdapterPosition(index) as? CardsAdapter.VH
                ?: return false
            val flipped = adapter.toggleCardFace(viewHolder) != null
            if (flipped) {
                viewHolder.itemView.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            }
            return flipped
        }

        fun scrollToFirstCard(flow: CardFlow): Boolean {
            if (adapter.itemCount == 0) return false
            return scrollToCardIndex(0, flow, expand = false)
        }

        fun scrollToBookmarkedCard(flow: CardFlow): Boolean {
            if (adapter.itemCount == 0) return false
            val target = flow.bookmarkedCardId?.let { id ->
                (0 until adapter.itemCount).firstOrNull { index -> adapter.getItemAt(index)?.id == id }
            } ?: flow.bookmarkedCardIndex.takeIf { it in 0 until adapter.itemCount }
            if (target == null) {
                val bookmarkStillExists = flow.bookmarkedCardId?.let { id ->
                    flow.cards.any { it.id == id }
                } == true
                snackbar(
                    getString(
                        if (bookmarkStillExists) {
                            R.string.snackbar_flow_bookmark_hidden_by_search
                        } else {
                            R.string.snackbar_flow_bookmark_missing
                        }
                    )
                )
                if (bookmarkStillExists) return false
                flow.bookmarkedCardId = null
                flow.bookmarkedCardIndex = 0
                updateBookmarkButton(flow)
                saveState()
                return false
            }
            return scrollToCardIndex(target, flow)
        }

        fun bookmarkCurrentCard(flow: CardFlow): Boolean {
            if (adapter.itemCount == 0) return false
            val index = layoutManager.currentSelectionIndex()
                ?: layoutManager.nearestIndex().coerceIn(0, adapter.itemCount - 1)
            val card = adapter.getItemAt(index) ?: return false
            flow.bookmarkedCardId = card.id
            flow.bookmarkedCardIndex = index
            updateBookmarkButton(flow)
            saveState()
            snackbar(getString(R.string.snackbar_flow_bookmark_saved))
            return true
        }

        private fun updateBookmarkButton(flow: CardFlow) {
            val hasCards = adapter.itemCount > 0
            val hasBookmark = flow.bookmarkedCardId != null
            bookmarkButton.isVisible = hasCards
            flipButton.isVisible = hasCards
            bookmarkButton.isSelected = hasBookmark
            bookmarkButton.alpha = if (hasBookmark) 1f else 0.62f
            bookmarkButton.contentDescription = getString(
                if (hasBookmark) {
                    R.string.flow_bookmark_go_content_desc
                } else {
                    R.string.flow_bookmark_save_content_desc
                }
            )
        }

        fun dispose() {
            adapter.setVideoPlaybackEnabled(false)
            bookmarkButtonPosition.detach(bookmarkButton)
            flipButtonPosition.detach(flipButton)
            recycler.removeOnScrollListener(scrollListener)
            recycler.removeOnItemTouchListener(emptyAreaTouchListener)
            recycler.removeCallbacks(applyActiveVideoCardRunnable)
            if (layoutManager.selectionListener === selectionCallback) {
                layoutManager.selectionListener = null
            }
        }

        fun expandCard(index: Int): Boolean {
            val flow = owningFlow() ?: return false
            return scrollToCardIndex(index, flow)
        }

        private fun scrollToCardIndex(index: Int, flow: CardFlow, expand: Boolean = true): Boolean {
            if (adapter.itemCount == 0) return false
            val target = index.coerceIn(0, adapter.itemCount - 1)
            pendingKeyboardSelectionIndex = null
            recycler.stopScroll()
            pendingKeyboardSelectionIndex = target
            pendingSelectionFocus = expand
            val scrollDelta = layoutManager.offsetTo(target)
            if (!expand) layoutManager.clearFocus(immediate = true)
            if (abs(scrollDelta) > 1) {
                recycler.smoothScrollBy(
                    if (layoutManager.isHorizontal) scrollDelta else 0,
                    if (layoutManager.isHorizontal) 0 else scrollDelta
                )
            } else {
                pendingKeyboardSelectionIndex = null
                if (expand) layoutManager.focus(target) else layoutManager.restoreState(target, focus = false)
                captureState(flow)
            }
            updateCardCounter(target)
            maybeAutoPlayCenteredVideo(layoutManager.currentSelectionIndex())
            return true
        }

        private fun onEmptyAreaTapped() {
            showFlowLabelsWidgetTemporarily()
        }

        private fun handleListCommitted(
            flow: CardFlow,
            displayed: List<CardItem>,
            shouldRestoreState: Boolean,
            shouldScrollToTop: Boolean
        ) {
            if (displayed.isEmpty()) {
                layoutManager.clearFocus()
                restoreState(flow, pendingRestorationPosition)
                pendingRestorationPosition = null
                cardCountView.isVisible = false
                cardCountView.text = ""
                updateBookmarkButton(flow)
                return
            }
            updateBookmarkButton(flow)
            val restorationPosition = pendingRestorationPosition
            if (restorationPosition != null) {
                restoreState(flow, restorationPosition)
                pendingRestorationPosition = null
            } else if (activeQuery.isBlank()) {
                when {
                    shouldRestoreState -> restoreState(flow)
                    shouldScrollToTop -> {
                        layoutManager.clearFocus()
                        layoutManager.restoreState(0, false)
                    }
                }
            } else {
                layoutManager.clearFocus()
                if (shouldScrollToTop) {
                    layoutManager.restoreState(0, false)
                }
            }
            captureState(flow)
            val selection = layoutManager.currentSelectionIndex()
            updateCardCounter(selection)
            maybeAutoPlayCenteredVideo(selection)
        }

        private fun owningFlow(): CardFlow? = flows.firstOrNull { it.id == flowId }

        private fun updateCardCounter(selectionIndex: Int?) {
            if (indicatorTotal <= 0) {
                cardCountView.isVisible = false
                cardCountView.text = ""
                return
            }
            val safeIndex = (
                selectionIndex ?: layoutManager.nearestIndex()
            ).coerceIn(0, indicatorTotal - 1)
            cardCountView.text = "${safeIndex + 1}/$indicatorTotal"
            cardCountView.isVisible = true
        }

        private fun vibrateOnCardChange(selectionIndex: Int?) {
            if (selectionIndex == null) {
                lastHapticSelection = null
                return
            }
            if (selectionIndex == lastHapticSelection) return
            recycler.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
            lastHapticSelection = selectionIndex
        }

        private fun maybeAutoPlayCenteredVideo(selectionIndex: Int?) {
            val visible = isVideoPlaybackVisible()
            adapter.setVideoPlaybackEnabled(visible)
            if (!visible || selectionIndex == null || !layoutManager.isFocused(selectionIndex)) {
                setActiveVideoCardIdSafely(null)
                return
            }
            val index = selectionIndex.takeIf { it >= 0 } ?: run {
                setActiveVideoCardIdSafely(null)
                return
            }
            val item = adapter.getItemAt(index)
            setActiveVideoCardIdSafely(item?.video?.let { item.id })
        }

        fun updateVideoPlaybackVisibility() {
            maybeAutoPlayCenteredVideo(layoutManager.currentSelectionIndex())
        }

        private fun isVideoPlaybackVisible(): Boolean {
            if (!isVideoPlaybackForeground || flowId != VIDEO_FLOW_ID ||
                currentFlow()?.id != flowId || flowPager.scrollState != ViewPager2.SCROLL_STATE_IDLE
            ) return false
            val page = flowPager.currentItem
            if (selectedFlowIndex == page) return true
            val companionPage = if (page == flows.lastIndex) page - 1 else page + 1
            return isTwoFlowPresentationActive() && selectedFlowIndex == companionPage
        }

        private fun setActiveVideoCardIdSafely(cardId: Long?) {
            pendingActiveVideoCardId = cardId
            if (recycler.isComputingLayout) {
                recycler.removeCallbacks(applyActiveVideoCardRunnable)
                pendingVideoCardUpdateAttempts = 0
                recycler.post(applyActiveVideoCardRunnable)
                return
            }
            recycler.removeCallbacks(applyActiveVideoCardRunnable)
            pendingVideoCardUpdateAttempts = 0
            adapter.setActiveVideoCardId(cardId)
        }
    }

    private data class SearchResultEntry(val card: CardItem, val flowId: Long, val flowName: String)

    private fun updateVideoWatchProgress(cardId: Long, progressMs: Long, durationMs: Long) {
        val videoFlow = flows.firstOrNull { it.id == VIDEO_FLOW_ID } ?: return
        val cardIndex = videoFlow.cards.indexOfFirst { it.id == cardId }
        if (cardIndex < 0) return
        val card = videoFlow.cards[cardIndex]
        val video = card.video ?: return
        val safeDuration = durationMs.coerceAtLeast(0L)
        val clampedProgress = progressMs.coerceAtLeast(0L).let { progress ->
            if (safeDuration > 0L) progress.coerceAtMost(safeDuration) else progress
        }
        val normalizedProgress = if (
            safeDuration > VIDEO_WATCH_COMPLETE_THRESHOLD_MS &&
            (safeDuration - clampedProgress) <= VIDEO_WATCH_COMPLETE_THRESHOLD_MS
        ) {
            0L
        } else {
            clampedProgress
        }
        if (video.watchProgressMs == normalizedProgress) return
        card.video = video.copy(watchProgressMs = normalizedProgress)
        scheduleVideoProgressPersist()
    }

    private fun updateVideoPlaybackState(cardId: Long, isPlaying: Boolean) {
        val videoFlow = flows.firstOrNull { it.id == VIDEO_FLOW_ID } ?: return
        val cardIndex = videoFlow.cards.indexOfFirst { it.id == cardId }
        if (cardIndex < 0) return
        val card = videoFlow.cards[cardIndex]
        val video = card.video ?: return
        if (video.isPlaying == isPlaying) return
        card.video = video.copy(isPlaying = isPlaying)
        scheduleVideoProgressPersist()
    }

    private fun scheduleVideoProgressPersist() {
        videoProgressPersistJob?.cancel()
        videoProgressPersistJob = lifecycleScope.launch {
            delay(VIDEO_PROGRESS_PERSIST_DELAY_MS)
            saveState()
        }
    }

    private data class FlowShuffleState(val originalOrder: MutableList<Long>) {
        fun syncWith(flow: CardFlow) {
            val currentIds = flow.cards.map { it.id }
            val currentSet = currentIds.toMutableSet()
            originalOrder.retainAll(currentSet)
            currentIds.forEach { id ->
                if (!originalOrder.contains(id)) originalOrder.add(id)
            }
        }
    }

    private data class ExportPayload(val flowCount: Int, val cardCount: Int, val warnings: List<String>)

    private data class RenderedPdfPage(val pageNumber: Int, val file: File)

    private data class OperationProgressDialog(
        val dialog: AlertDialog,
        val progressBar: ProgressBar,
        val messageView: TextView
    ) {
        fun dismiss() {
            if (dialog.isShowing) dialog.dismiss()
        }
    }

    private data class StickyNotesExportPayload(
        val json: String,
        val stickyNoteCount: Int
    )

    private data class HandwritingExportPayload(val json: JSONObject, val data: String)

    private data class ImportPayload(val flows: List<ImportedFlow>, val cardCount: Int, val warnings: List<String>)

    private data class ImportedFlow(val name: String, val cards: List<ImportedCard>)

    private data class ImportedTextCard(val front: String, val back: String?)

    private sealed interface CreatedFile {
        data class Handwriting(val path: String) : CreatedFile
        data class Image(val path: String) : CreatedFile
    }

    private data class ImportedCard(
        val title: String,
        val snippet: String,
        val backSnippet: String?,
        val updatedAt: Long,
        val textColor: Int,
        val handwriting: HandwritingContent?,
        val image: CardImage?,
        val imageHandwriting: HandwritingSide?,
        val recognizedText: String?,
        val stickyNotes: List<StickyNote>,
        val thermalReceipt: ThermalReceipt?,
        val collection: CardCollectionState
    )

}

internal fun twoFlowSwipeTarget(
    currentIndex: Int,
    itemCount: Int,
    horizontalDistance: Float
): Int {
    if (itemCount <= 0) return 0
    val current = currentIndex.coerceIn(0, itemCount - 1)
    // Follow pager convention: swiping left advances; swiping right returns to the previous flow.
    val delta = when {
        horizontalDistance > 0f -> -1
        horizontalDistance < 0f -> 1
        else -> 0
    }
    return (current + delta).coerceIn(0, itemCount - 1)
}

internal fun collectedCardsFirst(cards: List<CardItem>): List<CardItem> {
    if (cards.none { it.isCollected }) return cards.toList()
    return cards.filter { it.isCollected } + cards.filterNot { it.isCollected }
}

private const val TAG = "MainActivity"
private const val EXPORT_LOG_TAG = "Export"
private const val IMPORT_LOG_TAG = "Import"
private const val LOG_DATA_PREVIEW_CHARS = 48
private const val MAX_LOG_JSON_LENGTH = 4000
private const val PREFS_NAME = "timescape_state"
private const val KEY_CARDS = "cards"
private const val KEY_IMAGES = "images"
private const val KEY_FLOWS = "flows"
private const val KEY_SELECTED_FLOW_INDEX = "selected_flow_index"
private const val KEY_APP_BACKGROUND = "app_background"
private const val KEY_NEXT_CARD_ID = "next_card_id"
private const val KEY_NEXT_FLOW_ID = "next_flow_id"
private const val KEY_NOTIFICATION_FREQUENCY_PER_HOUR = "notification_frequency_per_hour"
private const val KEY_CARD_FONT_SIZE = "card_font_size_sp"
private const val KEY_CARD_FONT_PATH = "card_font_path"
private const val KEY_CARD_FONT_NAME = "card_font_name"
private const val KEY_TWO_FLOW_LANDSCAPE_ENABLED = "two_flow_landscape_enabled"
private const val KEY_HANDWRITING_DEFAULT_BACKGROUND = "handwriting/default_background"
private const val KEY_HANDWRITING_DEFAULT_BRUSH = "handwriting/default_brush"
private const val KEY_HANDWRITING_DEFAULT_BRUSH_SIZE_DP = "handwriting/default_brush_size_dp"
private const val KEY_HANDWRITING_DEFAULT_ERASER_SIZE_DP = "handwriting/default_eraser_size_dp"
private const val KEY_HANDWRITING_DEFAULT_CANVAS_WIDTH = "handwriting/default_canvas_width"
private const val KEY_HANDWRITING_DEFAULT_CANVAS_HEIGHT = "handwriting/default_canvas_height"
private const val KEY_HANDWRITING_DEFAULT_FORMAT = "handwriting/default_format"
private const val KEY_VIDEO_SOURCE_URI = "video/source_uri"
private const val KEY_VIDEO_INCLUDE_SUBFOLDERS = "video/include_subfolders"
private const val KEY_VIDEO_GLOBAL_MUTED = "video/global_muted"
private const val VIDEO_WATCH_COMPLETE_THRESHOLD_MS = 2_000L
private const val VIDEO_PROGRESS_PERSIST_DELAY_MS = 800L
private const val MAX_VIDEO_CARD_UPDATE_RETRIES = 8
private const val LAN_EXPORT_TIMEOUT_MS = 2_000L
private const val VIDEO_FLOW_ID = 0L
private const val VIDEO_EMPTY_CARD_ID = 1L
private const val VIDEO_CARD_ID_BASE = 10_000L
private val SUPPORTED_VIDEO_EXTENSIONS = setOf(
    "mp4", "mkv", "webm", "mov", "avi", "m4v", "3gp", "ts"
)
private const val KEY_HANDWRITING_DEFAULT_PAPER_STYLE = "handwriting/default_paper_style"
private const val KEY_HANDWRITING_DEFAULT_PEN_TYPE = "handwriting/default_pen_type"
private const val KEY_HANDWRITING_DEFAULT_ERASER_TYPE = "handwriting/default_eraser_type"
private const val KEY_HANDWRITING_LAST_PALETTE_SECTION = "handwriting/last_palette_section"
private const val KEY_HANDWRITING_LAST_DRAWING_TOOL = "handwriting/last_drawing_tool"
private const val KEY_HANDWRITING_TEXT_INSERT_SIZE_PX = "handwriting/text_insert_size_px"
private const val STATE_PENDING_PDF_IMPORT_FLOW_ID = "state/pending_pdf_import_flow_id"
private const val STATE_PENDING_EXPORT_FLOW_ID = "state/pending_export_flow_id"
private const val STATE_PENDING_EXPORT_FILE_NAME = "state/pending_export_file_name"
private const val STATE_PENDING_IMAGE_CARD_REQUEST = "state/pending_image_card_request"
private const val STATE_IMAGE_CARD_REQUEST_TYPE = "state/image_card/type"
private const val STATE_IMAGE_CARD_REQUEST_FLOW_ID = "state/image_card/flow_id"
private const val STATE_IMAGE_CARD_REQUEST_CARD_ID = "state/image_card/card_id"
private const val STATE_IMAGE_CARD_REQUEST_TYPE_CREATE = "create"
private const val STATE_IMAGE_CARD_REQUEST_TYPE_REPLACE = "replace"
private const val STATE_HAS_SENT_STARTUP_STICKY_NOTE = "state/has_sent_startup_sticky_note"
private const val EXTRA_TARGET_FLOW_ID = "extra/target_flow_id"
private const val EXTRA_TARGET_CARD_ID = "extra/target_card_id"
private const val EXTRA_TARGET_STICKY_NOTE_ID = "extra/target_sticky_note_id"
private const val EXTRA_TARGET_STICKY_NOTE_SHOW_BACK = "extra/target_sticky_note_show_back"
private const val STICKY_NOTE_NOTIFICATION_CHANNEL_ID = "sticky_notes"
private const val STICKY_NOTE_NOTIFICATION_BASE_ID = 1000
private const val STYLUS_BUTTON_DEDUP_WINDOW_MS = 250L
private const val REQUEST_CODE_POST_NOTIFICATIONS = 4001
private const val CARD_COLLECTION_MOVE_ANIMATION_MS = 450L
private const val CARD_COLLECTION_THROW_ANIMATION_MS = 760L
private const val CARD_COLLECTION_THROW_LIFT_PORTION = 0.18f
private const val CARD_COLLECTION_THROW_FADE_START = 0.62f
private const val CARD_COLLECTION_THROW_LIFT_PX = 18f
private const val CARD_COLLECTION_THROW_ELEVATION = 36f
private const val CARD_COLLECTION_THROW_DEPTH_Z = 72f
private const val CARD_COLLECTION_THROW_CAMERA_DISTANCE = 8_000f
private const val CARD_COLLECTION_THROW_DISTANCE_MULTIPLIER = 1.8f
private const val CARD_COLLECTION_THROW_SIDE_DRIFT_FRACTION = 0.34f
private const val CARD_COLLECTION_THROW_CURVE_FRACTION = 0.18f
private const val CARD_COLLECTION_THROW_ROTATION_DEG = 42f
private const val CARD_COLLECTION_THROW_FLIP_X_DEG = 168f
private const val CARD_COLLECTION_THROW_FLIP_Y_DEG = 42f
private const val CARD_COLLECTION_THROW_POP_SCALE = 1.08f
private const val CARD_COLLECTION_THROW_SCALE = 0.7f
private const val CARD_COLLECTION_THROW_BLUR_ALPHA = 0.36f
private const val CARD_COLLECTION_THROW_BLUR_SCALE = 1.06f
private const val CARD_COLLECTION_THROW_BLUR_RADIUS_PX = 10f
private const val CARD_COLLECTION_THROW_BLUR_LAG_FRACTION = 0.075f
private const val CARD_COLLECTION_THROW_BLUR_ROTATION_FRACTION = 0.82f
private const val CARD_COLLECTION_THROW_BLUR_DEPTH_OFFSET = 12f
private const val FLOW_OPTIONS_DOUBLE_TAP_WINDOW_MS = 350L
private const val FLOW_LABELS_VISIBLE_DURATION_MS = 10_000L
private const val FLOW_LABELS_INTERACTION_RETRY_MS = 500L
private const val FLOW_LABELS_INTERACTION_MAX_DURATION_MS = 20_000L
private const val DEFAULT_NOTIFICATION_FREQUENCY_PER_HOUR = 0
private const val DEFAULT_CARD_FONT_SIZE_SP = 18f
private const val PDF_PAGE_IMAGE_BASE_SCALE = 2f
private const val PDF_PAGE_IMAGE_MAX_DIMENSION_PX = 2200
private const val PDF_PAGE_IMAGE_COMPRESS_QUALITY = 100
private const val PDF_PAGE_IMAGE_MIME_TYPE = "image/png"
private val PDF_PAGE_IMAGE_COMPRESS_FORMAT = Bitmap.CompressFormat.PNG
private const val LARGE_PDF_PAGE_WARNING_THRESHOLD = 100
private const val PDF_OCR_SAVE_BATCH_SIZE = 10
private const val MIN_HANDWRITING_BRUSH_SIZE_DP = 0.75f
private const val MAX_HANDWRITING_BRUSH_SIZE_DP = 12f
private const val DEFAULT_HANDWRITING_BRUSH_SIZE_DP = 3.5f
private const val MIN_HANDWRITING_ERASER_SIZE_DP = 4f
private const val MAX_HANDWRITING_ERASER_SIZE_DP = 48f
private const val DEFAULT_HANDWRITING_ERASER_SIZE_DP = 16f
private const val DEFAULT_CANVAS_RATIO = 0.75f
private const val DEFAULT_HANDWRITING_BACKGROUND = -0x918
private const val DEFAULT_HANDWRITING_BRUSH = -0x1000000
private val DEFAULT_HANDWRITING_PAPER_STYLE = HandwritingPaperStyle.VINTAGE
private val DEFAULT_HANDWRITING_PEN_TYPE = HandwritingPenType.ROUND
private val DEFAULT_HANDWRITING_ERASER_TYPE = HandwritingEraserType.ROUND
private const val EXPORT_FILE_DATE_PATTERN = "yyyyMMdd_HHmmss"
private const val NOTES_EXPORT_VERSION = 1
private const val STICKY_NOTES_EXPORT_VERSION = 1
