package com.nuvio.tv.ui.components

import android.view.KeyEvent as AndroidKeyEvent
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.tv.material3.Border
import androidx.tv.material3.Card
import androidx.tv.material3.CardDefaults
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.MaterialTheme
import androidx.tv.material3.Text
import coil3.compose.AsyncImage
import coil3.request.ImageRequest
import coil3.request.crossfade
import com.nuvio.tv.core.poster.failedWithoutFallback
import com.nuvio.tv.core.poster.posterFallbackUrl
import com.nuvio.tv.domain.model.CardDepthSurface
import com.nuvio.tv.domain.model.ContentType
import com.nuvio.tv.domain.model.MetaPreview
import com.nuvio.tv.domain.model.PLACEHOLDER_IMAGE_URL
import com.nuvio.tv.domain.model.PosterShape
import com.nuvio.tv.ui.theme.NuvioTheme
import com.nuvio.tv.ui.util.contentTextDirection
import com.nuvio.tv.ui.util.localizedGenreLabel
import com.nuvio.tv.ui.util.rememberLongPressKeyTracker
import com.nuvio.tv.ui.v2.appearance.LocalV2Appearance
import com.nuvio.tv.ui.v2.components.nuvioV2Focus
import kotlinx.coroutines.delay
import java.util.Locale

private const val BACKDROP_ASPECT_RATIO = 16f / 9f
private const val FAST_FOCUS_MS = 115
private val YEAR_REGEX = Regex("""\b(19|20)\d{2}\b""")
private val YEAR_RANGE_REGEX = Regex("""^((19|20)\d{2})\s*[-–]\s*((19|20)\d{2})?$""")

// גווני HBO Max x Apple tvOS מותאמים לרינדור מהיר וחלק
private val AppleMaxCardMidnight = Color(0xFF060913)
private val AppleMaxCardFocusRing = Color(0xE6F8FAFC)
private val AppleMaxCardFocusGlow = Color(0x2E3B82F6)

@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ContentCard(
    item: MetaPreview,
    modifier: Modifier = Modifier,
    focusRequester: FocusRequester? = null,
    posterCardStyle: PosterCardStyle = PosterCardDefaults.Style,
    showLabels: Boolean = true,
    showImdbRatings: Boolean = true,
    placeholderShimmerOffsetState: State<Float>? = null,
    focusedPosterBackdropExpandEnabled: Boolean = false,
    focusedPosterBackdropExpandDelaySeconds: Int = 3,
    focusedPosterBackdropTrailerEnabled: Boolean = false,
    focusedPosterBackdropTrailerMuted: Boolean = true,
    trailerPreviewUrl: String? = null,
    trailerPreviewAudioUrl: String? = null,
    onRequestTrailerPreview: (MetaPreview) -> Unit = {},
    isWatched: Boolean = false,
    onFocus: (MetaPreview) -> Unit = {},
    onBackdropExpandedChanged: ((Boolean) -> Unit)? = null,
    expandedDownFocusRequester: FocusRequester? = null,
    expandedUpFocusRequester: FocusRequester? = null,
    onLongPress: (() -> Unit)? = null,
    onClick: () -> Unit = {}
) {
    val isV2 = LocalV2Appearance.current != null
    val artworkAccent = if (isV2) com.nuvio.tv.ui.v2.appearance.LocalArtworkAccent.current else null
    val backdropExpansionEnabled = focusedPosterBackdropExpandEnabled && !isV2
    val effectiveRadius = if (posterCardStyle.cornerRadius < 12.dp) 12.dp else posterCardStyle.cornerRadius
    val cardShape = remember(effectiveRadius) { RoundedCornerShape(effectiveRadius) }
    val cardDepthStyle = LocalCardDepthStyle.current
    val globalLandscape = LocalLandscapePosterMode.current
    val effectivePosterShape = if (globalLandscape) PosterShape.LANDSCAPE else item.posterShape
    val baseCardWidth = when (effectivePosterShape) {
        PosterShape.POSTER -> posterCardStyle.width
        PosterShape.LANDSCAPE -> posterCardStyle.height
        PosterShape.SQUARE -> 170.dp
    }
    val baseCardHeight = when (effectivePosterShape) {
        PosterShape.POSTER -> posterCardStyle.height
        PosterShape.LANDSCAPE -> posterCardStyle.height / PosterShape.LANDSCAPE.aspectRatio()
        PosterShape.SQUARE -> 170.dp
    }
    val expandedCardWidth = if (globalLandscape) baseCardWidth else baseCardHeight * BACKDROP_ASPECT_RATIO
    val effectiveExpandEnabled = backdropExpansionEnabled

    var isFocused by remember { mutableStateOf(false) }
    var longPressTriggered by remember { mutableStateOf(false) }
    val longPressKeyTracker = rememberLongPressKeyTracker()
    var interactionNonce by remember { mutableIntStateOf(0) }
    var isBackdropExpanded by remember { mutableStateOf(false) }
    LaunchedEffect(backdropExpansionEnabled) {
        if (!backdropExpansionEnabled) isBackdropExpanded = false
    }
    var trailerFirstFrameRendered by remember(trailerPreviewUrl) { mutableStateOf(false) }
    val lifecycleOwner = LocalLifecycleOwner.current

    LaunchedEffect(isBackdropExpanded) {
        onBackdropExpandedChanged?.invoke(isBackdropExpanded)
    }
    val needsFocusState = true
    val lastFocusedRef = remember { booleanArrayOf(false) }

    val isPlaceholderItem = item.poster == PLACEHOLDER_IMAGE_URL

    if (effectiveExpandEnabled && !isPlaceholderItem) {
        LaunchedEffect(
            focusedPosterBackdropExpandDelaySeconds,
            isFocused,
            interactionNonce,
            item.id
        ) {
            if (!isFocused) {
                isBackdropExpanded = false
                return@LaunchedEffect
            }

            val delaySeconds = focusedPosterBackdropExpandDelaySeconds.coerceAtLeast(0)
            isBackdropExpanded = false
            val backdropDelayMs = if (delaySeconds == 0) 370L else delaySeconds * 1000L
            delay(backdropDelayMs)
            if (isFocused && effectiveExpandEnabled &&
                lifecycleOwner.lifecycle.currentState.isAtLeast(Lifecycle.State.RESUMED)
            ) {
                isBackdropExpanded = true
            }
        }
    }

    val animatedCardWidth = when {
        !effectiveExpandEnabled -> baseCardWidth
        !isFocused && !isBackdropExpanded -> baseCardWidth
        else -> {
            val targetCardWidth = if (isBackdropExpanded) expandedCardWidth else baseCardWidth
            val width by animateDpAsState(
                targetValue = targetCardWidth,
                animationSpec = tween(durationMillis = 160),
                label = "contentCardWidth"
            )
            width
        }
    }

    val focusLiftScale by animateFloatAsState(
        targetValue = if (isFocused && !isBackdropExpanded) 1.035f else 1f,
        animationSpec = tween(durationMillis = FAST_FOCUS_MS),
        label = "appleMaxCardFocusLift"
    )

    val metaTokensContext = LocalContext.current
    val metaTokens = if (isBackdropExpanded) {
        remember(
            metaTokensContext,
            item.type,
            item.rawType,
            item.genres,
            item.releaseInfo,
            item.imdbRating,
            item.seasonCount,
            showImdbRatings
        ) {
            buildList {
                add(item.apiType.replaceFirstChar { ch -> ch.uppercase() })
                item.genres.firstOrNull()?.let { add(localizedGenreLabel(metaTokensContext, it)) }
                if ((item.type == ContentType.SERIES || item.apiType.equals("series", ignoreCase = true)) &&
                    item.seasonCount != null
                ) {
                    add("${item.seasonCount} ${if (item.seasonCount == 1) "season" else "seasons"}")
                }
                item.releaseInfo
                    ?.let { info ->
                        val trimmed = info.trim()
                        val rangeMatch = YEAR_RANGE_REGEX.find(trimmed)
                        if (rangeMatch != null) {
                            val startYear = rangeMatch.groupValues[1]
                            val endYear = rangeMatch.groupValues[3]
                            if (endYear.isNotBlank()) "$startYear–$endYear" else startYear
                        } else {
                            YEAR_REGEX.find(trimmed)?.value
                        }
                    }
                    ?.let { add(it) }
                item.imdbRating
                    ?.takeIf { showImdbRatings }
                    ?.let { add(String.format(Locale.US, "%.1f", it)) }
            }
        }
    } else {
        emptyList()
    }

    val cardScaleModifier = if (isFocused && !isBackdropExpanded) {
        Modifier.graphicsLayer {
            scaleX = focusLiftScale
            scaleY = focusLiftScale
        }
    } else {
        Modifier
    }

    Column(
        horizontalAlignment = Alignment.Start,
        modifier = modifier
            .width(animatedCardWidth)
            .then(cardScaleModifier)
    ) {
        val context = LocalContext.current
        val density = LocalDensity.current
        val maxRequestCardWidth = if (effectiveExpandEnabled && isBackdropExpanded) {
            maxOf(baseCardWidth, expandedCardWidth)
        } else {
            baseCardWidth
        }
        val requestWidthPx = remember(maxRequestCardWidth, density) {
            with(density) { maxRequestCardWidth.roundToPx() }.coerceAtLeast(1)
        }
        val requestHeightPx = remember(baseCardHeight, density) {
            with(density) { baseCardHeight.roundToPx() }.coerceAtLeast(1)
        }

        val alwaysBackdropWithLogo = LocalAlwaysBackdropWithLogo.current
        val effectiveLandscapePoster = if (globalLandscape && alwaysBackdropWithLogo) null else item.landscapePoster

        val useLandscapeAsExpanded = effectiveExpandEnabled && isBackdropExpanded &&
            !alwaysBackdropWithLogo &&
            !item.landscapePoster.isNullOrBlank()

        val imageUrl = if (globalLandscape) {
            effectiveLandscapePoster ?: item.background ?: item.poster
        } else if (useLandscapeAsExpanded) {
            item.landscapePoster
        } else if (effectiveExpandEnabled && isBackdropExpanded) {
            item.backdropUrl ?: item.poster
        } else {
            item.poster
        }
        val showsLandscapeArtwork = globalLandscape || (effectiveExpandEnabled && isBackdropExpanded)
        var landscapePosterFailed by remember(imageUrl) { mutableStateOf(false) }
        var failedWithoutFallback by remember(imageUrl) { mutableStateOf(false) }
        val lateFallbackUrl = if (failedWithoutFallback) {
            item.posterFallbackUrl(imageUrl, landscapeCard = showsLandscapeArtwork)
        } else {
            null
        }
        val portraitArtwork = rememberPortraitArtworkState(imageUrl)
        val canFitPortraitArtwork = effectivePosterShape == PosterShape.LANDSCAPE || showsLandscapeArtwork
        val fitPortraitArtwork = canFitPortraitArtwork && portraitArtwork.isPortrait
        val revalidationKey = com.nuvio.tv.core.image.rememberImageRevalidationKey(imageUrl)
        val imageModel = remember(
            imageUrl, requestWidthPx, requestHeightPx, revalidationKey, showsLandscapeArtwork, lateFallbackUrl
        ) {
            val builder = ImageRequest.Builder(context)
                .data(imageUrl)
                .crossfade(false)
                .memoryCacheKey("${imageUrl}_${requestWidthPx}x${requestHeightPx}_v$revalidationKey")
                .size(width = requestWidthPx, height = requestHeightPx)
            if (revalidationKey > 0) {
                builder.placeholderMemoryCacheKey("${imageUrl}_${requestWidthPx}x${requestHeightPx}_v${revalidationKey - 1}")
            }
            val fallbackUrl = item.posterFallbackUrl(imageUrl, landscapeCard = showsLandscapeArtwork)
            if (fallbackUrl != null) {
                builder.memoryCacheKeyExtras(
                    mapOf(com.nuvio.tv.core.image.CustomPosterFallbackInterceptor.FALLBACK_URL_KEY to fallbackUrl)
                )
            }
            builder.build()
        }
        val logoRequestHeightPx = remember(density) {
            with(density) { NuvioTheme.spacing.xxxl.roundToPx() }
        }
        val logoModel = remember(item.logo, requestWidthPx, logoRequestHeightPx) {
            item.logo?.let { logoUrl ->
                ImageRequest.Builder(context)
                    .data(logoUrl)
                    .crossfade(false)
                    .memoryCacheKey("${logoUrl}_${requestWidthPx}x${logoRequestHeightPx}")
                    .size(width = requestWidthPx, height = logoRequestHeightPx)
                    .build()
            }
        }
        var logoLoadFailed by remember(item.logo) { mutableStateOf(false) }
        val showExpandedLogo = !item.logo.isNullOrBlank() && !logoLoadFailed

        val bgCardColor = NuvioTheme.colors.BackgroundCard
        val backgroundPainter = remember(bgCardColor) { ColorPainter(bgCardColor) }
        val overlayScrimBrush = remember {
            Brush.verticalGradient(
                colors = listOf(
                    Color.Transparent,
                    AppleMaxCardMidnight.copy(alpha = 0.86f)
                )
            )
        }

        Card(
            onClick = {
                if (longPressTriggered) {
                    longPressTriggered = false
                } else {
                    onClick()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .nuvioV2Focus(isFocused, cardShape, stationary = true)
                .onFocusChanged { state ->
                    val focusedNow = state.isFocused
                    if (needsFocusState) {
                        if (focusedNow != isFocused) {
                            isFocused = focusedNow
                            if (focusedNow) {
                                interactionNonce++
                                onFocus(item)
                            } else {
                                isBackdropExpanded = false
                            }
                        }
                    } else {
                        if (focusedNow != lastFocusedRef[0]) {
                            lastFocusedRef[0] = focusedNow
                            if (focusedNow) onFocus(item)
                        }
                    }
                }
                .onPreviewKeyEvent { keyEvent ->
                    val native = keyEvent.nativeKeyEvent
                    if (native.action == AndroidKeyEvent.ACTION_DOWN) {
                        if (effectiveExpandEnabled && isFocused && shouldResetBackdropTimer(native)) {
                            interactionNonce++
                        }
                        if (onLongPress != null) {
                            if (native.keyCode == AndroidKeyEvent.KEYCODE_MENU) {
                                longPressTriggered = true
                                onLongPress()
                                return@onPreviewKeyEvent true
                            }
                        }
                    }
                    if (onLongPress != null &&
                        longPressKeyTracker.handle(native, ::isSelectKey) {
                            longPressTriggered = true
                            onLongPress()
                        }
                    ) {
                        if (native.action == AndroidKeyEvent.ACTION_UP) {
                            longPressTriggered = false
                        }
                        return@onPreviewKeyEvent true
                    }
                    if (native.action == AndroidKeyEvent.ACTION_UP &&
                        longPressTriggered &&
                        (isSelectKey(native.keyCode) || native.keyCode == AndroidKeyEvent.KEYCODE_MENU)
                    ) {
                        longPressTriggered = false
                        return@onPreviewKeyEvent true
                    }
                    false
                }
                .then(
                    if (isBackdropExpanded && (expandedDownFocusRequester != null || expandedUpFocusRequester != null)) {
                        Modifier.focusProperties {
                            if (expandedDownFocusRequester != null) down = expandedDownFocusRequester
                            if (expandedUpFocusRequester != null) up = expandedUpFocusRequester
                        }
                    } else Modifier
                )
                .then(
                    if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
                ),
            shape = CardDefaults.shape(shape = cardShape),
            colors = CardDefaults.colors(
                containerColor = Color.Transparent,
                focusedContainerColor = Color.Transparent
            ),
            border = CardDefaults.border(
                focusedBorder = if (isV2) Border.None else Border(
                    border = BorderStroke(1.5.dp, AppleMaxCardFocusRing),
                    shape = cardShape
                )
            ),
            scale = CardDefaults.scale(focusedScale = if (isV2) 1f else posterCardStyle.focusedScale)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(baseCardHeight)
                    .clip(cardShape)
                    .then(
                        if (isFocused) {
                            Modifier.background(AppleMaxCardFocusGlow)
                        } else {
                            Modifier
                        }
                    )
                    .nuvioCardDepth(
                        shape = cardShape,
                        surface = CardDepthSurface.POSTERS,
                        style = cardDepthStyle
                    )
            ) {
                if (isPlaceholderItem) {
                    val effectivePlaceholderShimmerOffsetState =
                        placeholderShimmerOffsetState ?: rememberPlaceholderShimmerOffsetState(
                            label = "classicPlaceholderShimmer"
                        )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .semantics { this.contentDescription = item.name }
                            .placeholderCardShimmer(
                                shimmerOffsetState = effectivePlaceholderShimmerOffsetState,
                                backgroundColor = NuvioTheme.colors.BackgroundCard
                            )
                    )
                } else if (!imageUrl.isNullOrBlank()) {
                    val watchedDim = watchedPosterDim(isWatched, isFocused)
                    AsyncImage(
                        model = imageModel,
                        onSuccess = {
                            artworkAccent?.imageLoaded(imageUrl)
                            landscapePosterFailed = it.result.request.data != imageUrl
                            if (canFitPortraitArtwork) {
                                portraitArtwork.onLoaded(it.result.image.width, it.result.image.height)
                            }
                        },
                        onError = {
                            landscapePosterFailed = true
                            if (it.result.failedWithoutFallback(imageUrl)) failedWithoutFallback = true
                            portraitArtwork.onFailed()
                        },
                        contentDescription = item.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .portraitArtworkBackdrop(fitPortraitArtwork)
                            .watchedPosterFade(watchedDim),
                        placeholder = backgroundPainter,
                        error = backgroundPainter,
                        fallback = backgroundPainter,
                        contentScale = ContentScale.Crop,
                        colorFilter = portraitArtworkBackdropFilter(fitPortraitArtwork) ?: watchedPosterFilter(watchedDim.value)
                    )
                    if (fitPortraitArtwork) FittedPortraitArtwork(
                        imageModel,
                        contentDescription = null,
                        modifier = Modifier.watchedPosterFade(watchedDim),
                        colorFilter = watchedPosterFilter(watchedDim.value)
                    )
                } else {
                    MonochromePosterPlaceholder(contentDescription = item.name)
                }

                val shouldPlayTrailerPreview = isBackdropExpanded &&
                    focusedPosterBackdropTrailerEnabled &&
                    isFocused &&
                    trailerPreviewUrl != null

                if (focusedPosterBackdropTrailerEnabled) {
                    LaunchedEffect(shouldPlayTrailerPreview) {
                        if (!shouldPlayTrailerPreview) {
                            trailerFirstFrameRendered = false
                        }
                    }
                }

                val trailerCoverAlpha = if (shouldPlayTrailerPreview) {
                    val alpha by animateFloatAsState(
                        targetValue = if (!trailerFirstFrameRendered) 1f else 0f,
                        animationSpec = tween(durationMillis = 180),
                        label = "trailerCoverAlpha"
                    )
                    alpha
                } else {
                    0f
                }

                if (shouldPlayTrailerPreview) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppleMaxCardMidnight)
                    )
                    TrailerPlayer(
                        trailerUrl = trailerPreviewUrl,
                        trailerAudioUrl = trailerPreviewAudioUrl,
                        isPlaying = true,
                        onEnded = {
                            trailerFirstFrameRendered = false
                            isBackdropExpanded = false
                        },
                        onFirstFrameRendered = {
                            trailerFirstFrameRendered = true
                        },
                        modifier = Modifier.fillMaxSize(),
                        muted = focusedPosterBackdropTrailerMuted
                    )
                }

                if (shouldPlayTrailerPreview && !imageUrl.isNullOrBlank()) {
                    AsyncImage(
                        model = imageModel,
                        onSuccess = { artworkAccent?.imageLoaded(imageUrl) },
                        contentDescription = null,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer { alpha = trailerCoverAlpha }
                            .portraitArtworkBackdrop(fitPortraitArtwork),
                        contentScale = ContentScale.Crop,
                        colorFilter = portraitArtworkBackdropFilter(fitPortraitArtwork)
                    )
                    if (fitPortraitArtwork) {
                        FittedPortraitArtwork(
                            imageModel,
                            contentDescription = null,
                            modifier = Modifier.graphicsLayer { alpha = trailerCoverAlpha }
                        )
                    }
                }

                val showsLandscapePoster = !landscapePosterFailed &&
                    if (globalLandscape) !effectiveLandscapePoster.isNullOrBlank() else useLandscapeAsExpanded
                val showTitleOverlay = cardTitleOverlayVisible(
                    artworkCarriesTitle = fitPortraitArtwork || showsLandscapePoster,
                    trailerShowing = shouldPlayTrailerPreview && trailerFirstFrameRendered,
                    logoOverTrailer = LocalLogoOverCardTrailer.current
                )

                if (isBackdropExpanded && !globalLandscape && showTitleOverlay) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(92.dp)
                            .background(overlayScrimBrush)
                    )

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(
                                start = NuvioTheme.spacing.md,
                                end = NuvioTheme.spacing.md,
                                bottom = NuvioTheme.spacing.md
                            )
                            .fillMaxWidth(0.75f)
                    ) {
                        if (showExpandedLogo) {
                            AsyncImage(
                                model = logoModel,
                                contentDescription = item.name,
                                onError = { logoLoadFailed = true },
                                modifier = Modifier
                                    .height(NuvioTheme.spacing.xxxl)
                                    .fillMaxWidth(),
                                contentScale = ContentScale.Fit,
                                alignment = Alignment.CenterStart
                            )
                        } else {
                            FocusMarqueeText(
                                text = item.name,
                                focused = isFocused,
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                            )
                        }
                    }
                }

                val showLandscapeOverlay = globalLandscape && showTitleOverlay
                val showLandscapeLogoOverlay = showLandscapeOverlay &&
                    !item.logo.isNullOrBlank() && !logoLoadFailed
                if (showLandscapeLogoOverlay && logoModel != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1.5f)
                            .background(overlayScrimBrush)
                    )
                    AsyncImage(
                        model = logoModel,
                        contentDescription = item.name,
                        onError = { logoLoadFailed = true },
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.62f)
                            .height(baseCardHeight * 0.34f)
                            .padding(start = 10.dp, end = 10.dp, bottom = NuvioTheme.spacing.sm)
                            .zIndex(1.6f),
                        contentScale = ContentScale.Fit,
                        alignment = Alignment.CenterStart
                    )
                } else if (showLandscapeOverlay && !showLandscapeLogoOverlay) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1.5f)
                            .background(overlayScrimBrush)
                    )
                    Text(
                        text = item.name,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth(0.62f)
                            .padding(start = 10.dp, end = 10.dp, bottom = NuvioTheme.spacing.md)
                            .zIndex(1.6f)
                    )
                }

                if (isWatched && LocalDimWatchedPosters.current) {
                    WatchedPosterVeil(
                        focused = isFocused,
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(1.9f)
                    )
                }
                if (isWatched) {
                    WatchedMarker(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(end = NuvioTheme.spacing.sm, top = NuvioTheme.spacing.sm)
                            .zIndex(2f)
                    )
                }
            }
        }

        if (showLabels) {
            Box(modifier = Modifier.fillMaxWidth().clipToBounds()) {
                Column(
                    modifier = Modifier
                        .then(
                            if (isBackdropExpanded && !globalLandscape) {
                                Modifier.requiredWidth(expandedCardWidth)
                            } else {
                                Modifier.fillMaxWidth()
                            }
                        )
                        .padding(top = NuvioTheme.spacing.sm)
                        .then(
                            if (focusedPosterBackdropExpandEnabled) {
                                Modifier.defaultMinSize(minHeight = 60.dp)
                            } else Modifier
                        )
                ) {
                    Crossfade(
                        targetState = isBackdropExpanded,
                        animationSpec = tween(durationMillis = if (globalLandscape) 160 else 0),
                        label = "expandedLabelCrossfade"
                    ) { expanded ->
                        if (expanded) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                val ageRating = item.ageRating?.trim()?.takeIf { it.isNotBlank() }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (metaTokens.isNotEmpty()) {
                                        Text(
                                            text = metaTokens.joinToString("  •  "),
                                            style = MaterialTheme.typography.labelMedium,
                                            color = NuvioTheme.extendedColors.textSecondary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f, fill = false)
                                        )
                                    }
                                    if (ageRating != null) {
                                        if (metaTokens.isNotEmpty()) {
                                            Text(
                                                text = "  •  ",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = NuvioTheme.extendedColors.textSecondary
                                            )
                                        }
                                        Box(
                                            modifier = Modifier
                                                .border(
                                                    border = BorderStroke(
                                                        NuvioTheme.spacing.hairline,
                                                        NuvioTheme.extendedColors.textSecondary.copy(alpha = 0.55f)
                                                    ),
                                                    shape = RoundedCornerShape(4.dp)
                                                )
                                                .padding(horizontal = NuvioTheme.spacing.sm, vertical = 2.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = ageRating,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                                color = NuvioTheme.extendedColors.textSecondary,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                                item.description?.takeIf { it.isNotBlank() }?.let { description ->
                                    Spacer(modifier = Modifier.height(NuvioTheme.spacing.xs))
                                    Text(
                                        text = description,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            textDirection = description.contentTextDirection()
                                        ),
                                        color = NuvioTheme.colors.TextPrimary,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        } else {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                FocusMarqueeText(
                                    text = item.name,
                                    focused = isFocused,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (isFocused) Color.White else NuvioTheme.colors.TextPrimary,
                                )
                                item.releaseInfo?.let { info ->
                                    Spacer(modifier = Modifier.height(2.dp))
                                    FocusMarqueeText(
                                        text = info,
                                        focused = isFocused,
                                        style = MaterialTheme.typography.labelMedium,
                                        color = NuvioTheme.extendedColors.textSecondary,
                                    )
                                }
                                if (effectiveExpandEnabled) {
                                    Spacer(modifier = Modifier.height(15.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
        if (!showLabels && focusedPosterBackdropExpandEnabled) {
            Spacer(modifier = Modifier.height(9.dp))
        }
    }
}

private fun shouldResetBackdropTimer(nativeEvent: AndroidKeyEvent): Boolean {
    val key = nativeEvent.keyCode
    return when (key) {
        AndroidKeyEvent.KEYCODE_DPAD_UP,
        AndroidKeyEvent.KEYCODE_DPAD_DOWN,
        AndroidKeyEvent.KEYCODE_DPAD_LEFT,
        AndroidKeyEvent.KEYCODE_DPAD_RIGHT,
        AndroidKeyEvent.KEYCODE_BACK -> true
        else -> false
    }
}

private fun isSelectKey(keyCode: Int): Boolean {
    return keyCode == AndroidKeyEvent.KEYCODE_DPAD_CENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_ENTER ||
        keyCode == AndroidKeyEvent.KEYCODE_NUMPAD_ENTER
}
