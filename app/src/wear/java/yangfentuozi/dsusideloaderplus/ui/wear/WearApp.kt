package yangfentuozi.dsusideloaderplus.ui.wear

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.wear.compose.foundation.pager.HorizontalPager
import androidx.wear.compose.foundation.pager.PagerState
import androidx.wear.compose.foundation.pager.rememberPagerState
import androidx.wear.compose.material3.HorizontalPageIndicator
import androidx.wear.compose.material3.PageIndicatorDefaults
import java.io.File
import kotlin.math.abs
import kotlin.math.floor
import kotlinx.coroutines.launch
import yangfentuozi.dsusideloaderplus.R
import yangfentuozi.dsusideloaderplus.model.Session
import yangfentuozi.dsusideloaderplus.ui.screen.about.AboutViewModel
import yangfentuozi.dsusideloaderplus.ui.screen.adb.AdbViewModel
import yangfentuozi.dsusideloaderplus.ui.screen.home.HomeViewModel
import yangfentuozi.dsusideloaderplus.ui.screen.home.SheetDisplayState
import yangfentuozi.dsusideloaderplus.ui.screen.images.DsuImageState
import yangfentuozi.dsusideloaderplus.ui.screen.images.ImagesViewModel
import yangfentuozi.dsusideloaderplus.ui.screen.settings.SettingsViewModel
import yangfentuozi.dsusideloaderplus.ui.wear.component.LocalWearToast
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearToastHost
import yangfentuozi.dsusideloaderplus.ui.wear.component.WearToastState
import yangfentuozi.dsusideloaderplus.ui.wear.file.WearPickedFiles
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearAboutPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearAdbPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearConfirmPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearFilePickerPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearImageActionsPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearImagesPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearInstallPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearLibrariesPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearLogsPage
import yangfentuozi.dsusideloaderplus.ui.wear.screen.WearSettingsPage

/** Pages reachable from the pager and from list rows. */
sealed interface WearRoute {
    data object Main : WearRoute
    data object Confirm : WearRoute
    data object About : WearRoute
    data object Libraries : WearRoute
    data object Adb : WearRoute
    data object Logs : WearRoute
    data object FilePicker : WearRoute
    data class ImageActions(val prefix: String, val name: String) : WearRoute
}

/** What the built-in file browser is currently choosing a file for. */
enum class WearFilePurpose { INSTALL_IMAGE, ADD_IMAGE, REPLACE_IMAGE }

private const val PAGE_INSTALL = 0
private const val PAGE_IMAGES = 1
private const val PAGE_SETTINGS = 2

/**
 * The Wear entry point: a three page pager (install, images, settings) plus stacked sub pages.
 * Every list page scrolls with the crown through [WearList]'s rotary behaviour; the confirm page
 * turns crown rotation into value steps.
 */
@Composable
fun WearApp(
    session: Session,
    onExit: () -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val homeViewModel: HomeViewModel = hiltViewModel()
    val imagesViewModel: ImagesViewModel = hiltViewModel()
    val settingsViewModel: SettingsViewModel = hiltViewModel()
    val aboutViewModel: AboutViewModel = hiltViewModel()
    val adbViewModel: AdbViewModel = hiltViewModel()

    val toast = remember { WearToastState() }
    val copiedText = androidx.compose.ui.res.stringResource(R.string.copied)
    val saveUnsupportedText = androidx.compose.ui.res.stringResource(R.string.wear_save_unsupported)
    var backStack by remember { mutableStateOf<List<WearRoute>>(listOf(WearRoute.Main)) }
    val route = backStack.last()
    fun navigate(target: WearRoute) {
        if (backStack.last() != target) backStack = backStack + target
    }

    fun back() {
        if (backStack.size > 1) backStack = backStack.dropLast(1) else onExit()
    }

    BackHandler(enabled = backStack.size > 1) { back() }

    // The selected file for the built-in browser; the launcher path is used when a system picker exists.
    var filePurpose by remember { mutableStateOf(WearFilePurpose.INSTALL_IMAGE) }

    val installPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            homeViewModel.onFileSelectionResult(uri)
            if (homeViewModel.uiState.value.sheetDisplay == SheetDisplayState.CONFIRM_INSTALLATION) navigate(WearRoute.Confirm)
        }
    }
    val imageAddPicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) imagesViewModel.onNewImageFileSelectionResult(uri)
    }
    val imageReplacePicker = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) {
            imagesViewModel.onReplacementFileSelectionResult(uri)
            // The confirmation dialog lives on the Images pager page, so leave the action page.
            if (backStack.last() is WearRoute.ImageActions) back()
        }
    }
    val exportPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/octet-stream")) { uri ->
        if (uri != null) imagesViewModel.onExportFileSelectionResult(uri)
    }
    val saveLogsPicker = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/plain")) { uri ->
        if (uri != null) homeViewModel.saveLogs(uri)
    }

    fun systemPickerAvailable(intent: Intent): Boolean =
        intent.resolveActivity(context.packageManager) != null

    fun pick(purpose: WearFilePurpose) {
        filePurpose = purpose
        val mime = if (purpose == WearFilePurpose.INSTALL_IMAGE) INSTALL_MIME_TYPES else IMAGE_MIME_TYPES
        val probe = Intent(Intent.ACTION_OPEN_DOCUMENT).apply {
            addCategory(Intent.CATEGORY_OPENABLE)
            type = "*/*"
            putExtra(Intent.EXTRA_MIME_TYPES, mime)
        }
        val launcher = when (purpose) {
            WearFilePurpose.INSTALL_IMAGE -> installPicker
            WearFilePurpose.ADD_IMAGE -> imageAddPicker
            WearFilePurpose.REPLACE_IMAGE -> imageReplacePicker
        }
        if (systemPickerAvailable(probe)) {
            try {
                launcher.launch(mime)
                return
            } catch (_: ActivityNotFoundException) {
                // Fall through to the built-in browser.
            }
        }
        navigate(WearRoute.FilePicker)
    }

    val pagerState = rememberPagerState(pageCount = { 3 })

    WearToastHost(toast) {
        DsuWearTheme {
            Box(Modifier.fillMaxSize()) {
                when (val current = route) {
                    WearRoute.Main -> {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                        ) { page ->
                            when (page) {
                                PAGE_INSTALL -> WearInstallPage(
                                    viewModel = homeViewModel,
                                    onNavigate = ::navigate,
                                    onPickFile = { pick(WearFilePurpose.INSTALL_IMAGE) },
                                    onOpenImages = { scope.launch { pagerState.scrollToPage(PAGE_IMAGES) } },
                                    onExit = onExit,
                                )

                                PAGE_IMAGES -> WearImagesPage(
                                    viewModel = imagesViewModel,
                                    onOpenActions = { navigate(WearRoute.ImageActions(it.prefix, it.name)) },
                                    onPickAdd = { pick(WearFilePurpose.ADD_IMAGE) },
                                )

                                else -> WearSettingsPage(
                                    viewModel = settingsViewModel,
                                    onNavigate = ::navigate,
                                    onExit = onExit,
                                )
                            }
                        }
                        WearPageIndicator(
                            pagerState = pagerState,
                            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 4.dp),
                        )
                    }

                    WearRoute.Confirm -> WearConfirmPage(
                        viewModel = homeViewModel,
                        onBack = {
                            homeViewModel.dismissSheet()
                            back()
                        },
                        onConfirmed = {
                            back()
                            scope.launch { pagerState.scrollToPage(PAGE_INSTALL) }
                        },
                    )

                    WearRoute.About -> WearAboutPage(
                        viewModel = aboutViewModel,
                        onBack = ::back,
                        onOpenLibraries = { navigate(WearRoute.Libraries) },
                    )

                    WearRoute.Libraries -> WearLibrariesPage(onBack = ::back)

                    WearRoute.Adb -> WearAdbPage(
                        viewModel = adbViewModel,
                        onBack = ::back,
                    )

                    WearRoute.Logs -> WearLogsPage(
                        viewModel = homeViewModel,
                        onBack = ::back,
                        onSave = { saveLogsPicker.launch("dsu-installation.log") },
                        onCopy = { text -> copyToClipboard(context, text); toast.show(copiedText) },
                    )

                    WearRoute.FilePicker -> WearFilePickerPage(
                        onBack = {
                            back()
                        },
                        onPicked = { file ->
                            val uri = WearPickedFiles.uriFor(context, file)
                            back()
                            when (filePurpose) {
                                WearFilePurpose.INSTALL_IMAGE -> {
                                    homeViewModel.onFileSelectionResult(uri)
                                    if (homeViewModel.uiState.value.sheetDisplay == SheetDisplayState.CONFIRM_INSTALLATION) {
                                        navigate(WearRoute.Confirm)
                                    }
                                }

                                WearFilePurpose.ADD_IMAGE -> imagesViewModel.onNewImageFileSelectionResult(uri)
                                WearFilePurpose.REPLACE_IMAGE -> {
                                    imagesViewModel.onReplacementFileSelectionResult(uri)
                                    if (backStack.last() is WearRoute.ImageActions) back()
                                }
                            }
                        },
                    )

                    is WearRoute.ImageActions -> {
                        val image = DsuImageState(current.prefix, current.name)
                        WearImageActionsPage(
                            image = image,
                            onBack = ::back,
                            onReplace = {
                                imagesViewModel.onClickReplaceImage(image)
                                pick(WearFilePurpose.REPLACE_IMAGE)
                            },
                            onExport = {
                                imagesViewModel.onClickExportImage(image)
                                val name = if (image.name.endsWith(".img", true)) image.name else "${image.name}.img"
                                try {
                                    exportPicker.launch(name)
                                } catch (_: ActivityNotFoundException) {
                                    toast.show(saveUnsupportedText)
                                }
                            },
                            onDelete = {
                                imagesViewModel.showDeleteImageSheet(image)
                                imagesViewModel.confirmDeleteImage()
                                back()
                            },
                        )
                    }
                }
            }
        }
    }
}

private val INSTALL_MIME_TYPES = arrayOf(
    "application/gzip",
    "application/x-gzip",
    "application/x-xz",
    "application/zip",
    "application/octet-stream",
)

private val IMAGE_MIME_TYPES = arrayOf("application/octet-stream")

/** Page dots for the three root pages; round screens use the Wear indicator. */
@Composable
private fun WearPageIndicator(
    pagerState: PagerState,
    modifier: Modifier = Modifier,
) {
    val pageCount = 3
    if (androidx.compose.ui.platform.LocalConfiguration.current.isScreenRound) {
        Box(modifier) { HorizontalPageIndicator(pagerState) }
        return
    }
    val selectedColor = PageIndicatorDefaults.selectedColor
    val unselectedColor = PageIndicatorDefaults.unselectedColor
    val backgroundColor = PageIndicatorDefaults.backgroundColor
    val position = (pagerState.currentPage + pagerState.currentPageOffsetFraction).coerceIn(0f, pageCount - 1f)
    val fraction by animateFloatAsState(position, label = "wear-page-indicator")
    Canvas(modifier.size(width = (pageCount * 10 + 2).dp, height = 12.dp)) {
        val radius = 3.dp.toPx()
        val step = 10.dp.toPx()
        drawRoundRect(backgroundColor, cornerRadius = CornerRadius(size.height / 2f))
        val page = floor(fraction).toInt().coerceAtMost(pageCount - 2)
        val offset = fraction - page
        repeat(pageCount) { index ->
            val shrink = when (index) {
                page -> ((0.9f - offset) / 0.3f).coerceIn(0f, 1f)
                page + 1 -> ((offset - 0.1f) / 0.3f).coerceIn(0f, 1f)
                else -> 0f
            }
            val shift = when (index) {
                page -> -shrink / 3f
                page + 1 -> shrink / 3f
                else -> 0f
            }
            val scale = 1f - shrink
            drawCircle(
                color = unselectedColor.copy(alpha = unselectedColor.alpha * (scale * 2f).coerceAtMost(1f)),
                radius = radius * scale,
                center = Offset(6.dp.toPx() + (index + shift) * step, center.y),
            )
        }
        val start = 6.dp.toPx() + (page + (offset * 2f - 1f).coerceIn(0f, 1f)) * step
        val end = 6.dp.toPx() + (page + (offset * 2f).coerceIn(0f, 1f)) * step
        drawRoundRect(
            color = selectedColor,
            topLeft = Offset(minOf(start, end) - radius, center.y - radius),
            size = Size(abs(end - start) + radius * 2f, radius * 2f),
            cornerRadius = CornerRadius(radius),
        )
    }
}

private fun copyToClipboard(context: android.content.Context, text: String) {
    val manager = context.getSystemService(android.content.ClipboardManager::class.java)
    manager?.setPrimaryClip(android.content.ClipData.newPlainText("DSU", text))
}
