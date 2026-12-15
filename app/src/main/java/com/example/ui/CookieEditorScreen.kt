package com.example.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AlternateEmail
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Cookie
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.NoPhotography
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Radar
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import coil.compose.SubcomposeAsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.ProfileChangeResult
import com.example.ui.components.DeepSpaceGlassBackdrop
import com.example.ui.components.GlassCard
import com.example.ui.components.GlassCompactInput
import com.example.ui.components.PulsingStatusPill
import com.example.ui.components.Raised3DButton
import com.example.ui.components.Raised3DMiniChip
import com.example.ui.components.SkeletonIdentityLoader
import com.example.ui.theme.BtnAmberDepth
import com.example.ui.theme.BtnAmberEnd
import com.example.ui.theme.BtnAmberTop
import com.example.ui.theme.BtnCyanDepth
import com.example.ui.theme.BtnCyanEnd
import com.example.ui.theme.BtnCyanTop
import com.example.ui.theme.BtnEmeraldDepth
import com.example.ui.theme.BtnEmeraldEnd
import com.example.ui.theme.BtnEmeraldTop
import com.example.ui.theme.BtnIndigoDepth
import com.example.ui.theme.BtnIndigoEnd
import com.example.ui.theme.BtnIndigoTop
import com.example.ui.theme.BtnRubyDepth
import com.example.ui.theme.BtnRubyEnd
import com.example.ui.theme.BtnRubyTop
import com.example.ui.theme.BtnSlateDepth
import com.example.ui.theme.BtnSlateEnd
import com.example.ui.theme.BtnSlateTop
import com.example.ui.theme.DeepSpaceDark
import com.example.ui.theme.DeepSpaceElevated
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.ErrorCoralGlow
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassInputFill
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SubtleSlate
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SuccessGreenGlow
import com.example.ui.theme.WarningAmber

@Composable
fun CookieEditorScreen(
    uiState: CookieEditorUiState,
    onCookieChanged: (String) -> Unit,
    onLoadCookieClick: () -> Unit,
    onClearCookieClick: () -> Unit,
    onRemovePhotoClick: () -> Unit,
    onFirstNameChanged: (String) -> Unit,
    onUsernameChanged: (String) -> Unit,
    onConfirmChangesClick: () -> Unit,
    onLiveCheckClick: () -> Unit,
    onDismissError: () -> Unit,
    modifier: Modifier = Modifier
) {
    val clipboardManager = LocalClipboardManager.current
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()

    var cardsRevealed by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { cardsRevealed = true }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures(onTap = { focusManager.clearFocus() })
            }
    ) {
        DeepSpaceGlassBackdrop()

        // Use systemBars ONLY on Scaffold so imePadding() is applied ONCE cleanly without double-shrinking
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.systemBars
        ) { innerPadding ->
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .imePadding(),
                contentAlignment = Alignment.TopCenter
            ) {
                val horizontalPadding = if (maxWidth > 640.dp) 24.dp else 14.dp

                Column(
                    modifier = Modifier
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .verticalScroll(scrollState)
                        .padding(horizontal = horizontalPadding, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. TOP HEADER
                    TopHeaderBar(status = uiState.sessionStatus)

                    // 2. SESSION COOKIE CARD
                    StaggeredCardReveal(visible = cardsRevealed, delayMillis = 0) {
                        CookieInputCard(
                            cookieInput = uiState.cookieInput,
                            isLoading = uiState.isLoadingCookie,
                            isCookieLoaded = uiState.isCookieLoaded,
                            isBusy = uiState.isAnyOperationRunning,
                            onCookieChanged = onCookieChanged,
                            onPasteClick = {
                                focusManager.clearFocus()
                                val pasted = clipboardManager.getText()?.text
                                if (!pasted.isNullOrBlank()) {
                                    onCookieChanged(pasted)
                                }
                            },
                            onClearClick = {
                                focusManager.clearFocus()
                                onClearCookieClick()
                            },
                            onLoadCookieClick = {
                                focusManager.clearFocus()
                                onLoadCookieClick()
                            }
                        )
                    }

                    // 3. ACCOUNT IDENTITY CARD (ALWAYS VISIBLE)
                    StaggeredCardReveal(visible = cardsRevealed, delayMillis = 45) {
                        CurrentInfoCard(
                            isLoading = uiState.isLoadingCookie || uiState.isLiveChecking,
                            isCookieLoaded = uiState.isCookieLoaded,
                            currentFirstName = uiState.currentFirstName,
                            currentUsername = uiState.currentUsername,
                            profilePicUrl = uiState.profilePicUrl,
                            hasProfilePhoto = uiState.hasProfilePhoto,
                            isRemovingPhoto = uiState.isRemovingPhoto,
                            photoRemovedBadge = uiState.photoRemovedBadge,
                            isBusy = uiState.isAnyOperationRunning,
                            onRemovePhotoClick = {
                                focusManager.clearFocus()
                                onRemovePhotoClick()
                            }
                        )
                    }

                    // 4. EDIT PROFILE SECTION
                    StaggeredCardReveal(visible = cardsRevealed, delayMillis = 90) {
                        NameChangeCard(
                            firstNameInput = uiState.newFirstNameInput,
                            usernameInput = uiState.newUsernameInput,
                            isConfirming = uiState.isConfirmingChanges,
                            isLiveChecking = uiState.isLiveChecking,
                            isBusy = uiState.isAnyOperationRunning,
                            onFirstNameChanged = onFirstNameChanged,
                            onUsernameChanged = onUsernameChanged,
                            onConfirmClick = {
                                focusManager.clearFocus()
                                onConfirmChangesClick()
                            },
                            onLiveCheckClick = {
                                focusManager.clearFocus()
                                onLiveCheckClick()
                            }
                        )
                    }

                    // 5. RESULT & LIVE STATUS CARD
                    StaggeredCardReveal(visible = cardsRevealed, delayMillis = 135) {
                        ResultAndLiveStatusCard(
                            changeResult = uiState.changeResult,
                            liveCheckSnapshot = uiState.liveCheckSnapshot,
                            isLiveChecking = uiState.isLiveChecking,
                            isConfirming = uiState.isConfirmingChanges,
                            errorMessage = uiState.errorMessage
                        )
                    }
                }
            }
        }

        // Floating glass error toast (never shrinks or hides main cards)
        AnimatedVisibility(
            visible = uiState.errorMessage != null,
            enter = fadeIn(tween(200)) + slideInVertically { -it },
            exit = fadeOut(tween(180)) + slideOutVertically { -it },
            modifier = Modifier
                .align(Alignment.TopCenter)
                .zIndex(10f)
                .windowInsetsPadding(WindowInsets.systemBars)
                .padding(horizontal = 16.dp, vertical = 8.dp)
        ) {
            ErrorGlassBanner(
                message = uiState.errorMessage.orEmpty(),
                onDismiss = onDismissError
            )
        }
    }
}

@Composable
private fun StaggeredCardReveal(
    visible: Boolean,
    delayMillis: Int,
    content: @Composable () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(durationMillis = 240, delayMillis = delayMillis)) +
            slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                initialOffsetY = { it / 10 }
            )
    ) {
        content()
    }
}

@Composable
private fun TopHeaderBar(
    status: SessionStatus
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.header_title),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.0.sp
                ).merge(
                    TextStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(SoftWhite, NeonCyan, NeonPurple)
                        )
                    )
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = stringResource(R.string.header_subtitle),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    letterSpacing = 0.4.sp
                ),
                color = MutedSlate,
                maxLines = 1
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        PulsingStatusPill(
            status = status,
            modifier = Modifier.testTag("header_status_pill")
        )
    }
}

@Composable
private fun ErrorGlassBanner(
    message: String,
    onDismiss: () -> Unit
) {
    val shape = RoundedCornerShape(18.dp)
    Row(
        modifier = Modifier
            .widthIn(max = 560.dp)
            .fillMaxWidth()
            .testTag("error_banner")
            .semantics(mergeDescendants = true) {}
            .shadow(16.dp, shape, ambientColor = ErrorCoral, spotColor = ErrorCoral)
            .clip(shape)
            .background(DeepSpaceDark.copy(alpha = 0.95f))
            .background(ErrorCoralGlow)
            .border(0.9.dp, ErrorCoral.copy(alpha = 0.75f), shape)
            .padding(start = 14.dp, end = 6.dp, top = 5.dp, bottom = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Rounded.ErrorOutline,
            contentDescription = "Error",
            tint = ErrorCoral,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = SoftWhite,
            modifier = Modifier.weight(1f)
        )
        IconButton(
            onClick = onDismiss,
            modifier = Modifier
                .size(48.dp)
                .testTag("dismiss_error_button")
        ) {
            Icon(
                imageVector = Icons.Rounded.Clear,
                contentDescription = stringResource(R.string.dismiss_button),
                tint = SoftWhite
            )
        }
    }
}

@Composable
private fun CardSectionHeader(
    icon: ImageVector,
    title: String,
    accentColor: Color = NeonCyan,
    trailingBadge: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.weight(1f)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(accentColor.copy(alpha = 0.14f))
                    .border(0.8.dp, accentColor.copy(alpha = 0.35f), RoundedCornerShape(9.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 0.2.sp
                ),
                color = SoftWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (trailingBadge != null) {
            Spacer(modifier = Modifier.width(8.dp))
            trailingBadge()
        }
    }
}

@Composable
private fun CookieInputCard(
    cookieInput: String,
    isLoading: Boolean,
    isCookieLoaded: Boolean,
    isBusy: Boolean,
    onCookieChanged: (String) -> Unit,
    onPasteClick: () -> Unit,
    onClearClick: () -> Unit,
    onLoadCookieClick: () -> Unit
) {
    val focusManager = LocalFocusManager.current

    GlassCard(
        accentGlowColor = if (isCookieLoaded) SuccessGreen.copy(alpha = 0.45f) else GlassBorderCyan,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        CardSectionHeader(
            icon = Icons.Rounded.Cookie,
            title = stringResource(R.string.cookie_card_title),
            accentColor = NeonCyan,
            trailingBadge = {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Raised3DMiniChip(
                        text = stringResource(R.string.paste_button),
                        icon = Icons.Rounded.ContentPaste,
                        onClick = onPasteClick,
                        enabled = !isBusy,
                        topColor = BtnCyanTop,
                        endColor = BtnCyanEnd,
                        depthColor = BtnCyanDepth,
                        contentColor = DeepSpaceDark,
                        modifier = Modifier.testTag("paste_cookie_button")
                    )
                    if (cookieInput.isNotEmpty()) {
                        Raised3DMiniChip(
                            text = stringResource(R.string.clear_button),
                            icon = Icons.Rounded.Clear,
                            onClick = onClearClick,
                            enabled = !isBusy,
                            topColor = BtnSlateTop,
                            endColor = BtnSlateEnd,
                            depthColor = BtnSlateDepth,
                            contentColor = SoftWhite,
                            modifier = Modifier.testTag("clear_cookie_button")
                        )
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCompactInput(
                value = cookieInput,
                onValueChange = onCookieChanged,
                label = stringResource(R.string.cookie_card_title),
                placeholder = stringResource(R.string.cookie_card_hint),
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
                modifier = Modifier
                    .weight(1.35f)
                    .testTag("cookie_input")
            )

            Raised3DButton(
                text = stringResource(R.string.load_cookie_button),
                icon = Icons.Rounded.Refresh,
                onClick = onLoadCookieClick,
                enabled = !isBusy || isLoading,
                isLoading = isLoading,
                topColor = BtnIndigoTop,
                endColor = BtnIndigoEnd,
                depthColor = BtnIndigoDepth,
                contentColor = SoftWhite,
                faceHeight = 46.dp,
                depthHeight = 4.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("load_cookie_button")
            )
        }
    }
}

@Composable
private fun CurrentInfoCard(
    isLoading: Boolean,
    isCookieLoaded: Boolean,
    currentFirstName: String,
    currentUsername: String,
    profilePicUrl: String,
    hasProfilePhoto: Boolean,
    isRemovingPhoto: Boolean,
    photoRemovedBadge: Boolean,
    isBusy: Boolean,
    onRemovePhotoClick: () -> Unit
) {
    GlassCard(
        modifier = Modifier
            .testTag("current_info_card")
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
        accentGlowColor = if (isCookieLoaded) SuccessGreen.copy(alpha = 0.4f) else GlassBorderPurple,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        CardSectionHeader(
            icon = Icons.Rounded.Badge,
            title = stringResource(R.string.current_info_title),
            accentColor = NeonPurple,
            trailingBadge = {
                val badgeShape = RoundedCornerShape(50)
                val badgeColor = when {
                    photoRemovedBadge -> SuccessGreen
                    isCookieLoaded -> SuccessGreen
                    else -> MutedSlate
                }
                val badgeText = when {
                    photoRemovedBadge -> stringResource(R.string.photo_removed_badge)
                    isCookieLoaded -> stringResource(R.string.status_live)
                    else -> stringResource(R.string.current_info_always_visible_badge)
                }
                Box(
                    modifier = Modifier
                        .clip(badgeShape)
                        .background(badgeColor.copy(alpha = 0.14f))
                        .border(0.8.dp, badgeColor.copy(alpha = 0.36f), badgeShape)
                        .padding(horizontal = 9.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                        color = badgeColor
                    )
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLoading) {
            SkeletonIdentityLoader(modifier = Modifier.testTag("current_info_skeleton"))
        } else {
            val firstNameDisplay = when {
                !isCookieLoaded -> stringResource(R.string.not_loaded_placeholder)
                currentFirstName.isBlank() -> "—"
                else -> currentFirstName
            }
            val usernameDisplay = when {
                !isCookieLoaded -> stringResource(R.string.not_loaded_placeholder)
                currentUsername.isBlank() -> "—"
                else -> "@${currentUsername.removePrefix("@")}"
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ProfileAvatarRing(
                    isCookieLoaded = isCookieLoaded,
                    hasProfilePhoto = hasProfilePhoto,
                    profilePicUrl = profilePicUrl
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${stringResource(R.string.current_first_name_label)}:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlate
                        )
                        Text(
                            text = firstNameDisplay,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isCookieLoaded) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            ),
                            color = if (isCookieLoaded) SoftWhite else SubtleSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("current_first_name_text")
                        )
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${stringResource(R.string.current_username_label)}:",
                            style = MaterialTheme.typography.labelMedium,
                            color = MutedSlate
                        )
                        Text(
                            text = usernameDisplay,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = if (isCookieLoaded) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 14.sp
                            ),
                            color = if (isCookieLoaded) NeonCyan else SubtleSlate,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("current_username_text")
                        )
                    }
                }

                if (isCookieLoaded && hasProfilePhoto) {
                    Raised3DMiniChip(
                        text = stringResource(R.string.remove_photo_button),
                        icon = Icons.Rounded.DeleteOutline,
                        onClick = onRemovePhotoClick,
                        enabled = !isBusy || isRemovingPhoto,
                        isLoading = isRemovingPhoto,
                        topColor = BtnRubyTop,
                        endColor = BtnRubyEnd,
                        depthColor = BtnRubyDepth,
                        contentColor = SoftWhite,
                        modifier = Modifier.testTag("remove_photo_button")
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileAvatarRing(
    isCookieLoaded: Boolean,
    hasProfilePhoto: Boolean,
    profilePicUrl: String
) {
    Box(
        modifier = Modifier
            .size(54.dp)
            .shadow(
                elevation = if (hasProfilePhoto) 10.dp else 0.dp,
                shape = CircleShape,
                ambientColor = NeonCyan.copy(alpha = 0.5f),
                spotColor = NeonPurple.copy(alpha = 0.5f)
            )
            .clip(CircleShape)
            .background(
                brush = Brush.linearGradient(
                    colors = if (isCookieLoaded && hasProfilePhoto) {
                        listOf(NeonCyan, NeonPurple)
                    } else {
                        listOf(GlassBorderHighlight, GlassBorderPurple)
                    }
                )
            )
            .padding(2.dp)
            .clip(CircleShape)
            .background(DeepSpaceElevated),
        contentAlignment = Alignment.Center
    ) {
        if (isCookieLoaded && hasProfilePhoto && profilePicUrl.isNotBlank()) {
            val context = LocalContext.current
            val imageRequest = remember(profilePicUrl) {
                ImageRequest.Builder(context)
                    .data(profilePicUrl)
                    .addHeader(
                        "User-Agent",
                        "Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/124.0.0.0 Safari/537.36"
                    )
                    .addHeader("Referer", "https://www.instagram.com/")
                    .crossfade(true)
                    .build()
            }
            SubcomposeAsyncImage(
                model = imageRequest,
                contentDescription = "Instagram profile photo",
                contentScale = ContentScale.Crop,
                loading = {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        color = NeonCyan,
                        strokeWidth = 2.dp
                    )
                },
                error = {
                    Icon(
                        imageVector = Icons.Rounded.Person,
                        contentDescription = "Instagram profile photo",
                        tint = NeonCyan,
                        modifier = Modifier.size(24.dp)
                    )
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .testTag("profile_photo_image")
            )
        } else {
            Icon(
                imageVector = if (isCookieLoaded && !hasProfilePhoto) {
                    Icons.Rounded.NoPhotography
                } else {
                    Icons.Rounded.Person
                },
                contentDescription = stringResource(R.string.no_photo_label),
                tint = if (isCookieLoaded) MutedSlate else SubtleSlate,
                modifier = Modifier
                    .size(22.dp)
                    .testTag("profile_photo_placeholder")
            )
        }
    }
}

@Composable
private fun NameChangeCard(
    firstNameInput: String,
    usernameInput: String,
    isConfirming: Boolean,
    isLiveChecking: Boolean,
    isBusy: Boolean,
    onFirstNameChanged: (String) -> Unit,
    onUsernameChanged: (String) -> Unit,
    onConfirmClick: () -> Unit,
    onLiveCheckClick: () -> Unit
) {
    GlassCard(
        accentGlowColor = GlassBorderCyan,
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        CardSectionHeader(
            icon = Icons.Rounded.Edit,
            title = stringResource(R.string.edit_card_title),
            accentColor = NeonCyan,
            trailingBadge = {
                Text(
                    text = stringResource(R.string.edit_card_subtitle),
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                    color = MutedSlate
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            GlassCompactInput(
                value = firstNameInput,
                onValueChange = onFirstNameChanged,
                label = stringResource(R.string.new_first_name_label),
                placeholder = stringResource(R.string.new_first_name_hint),
                leadingIcon = Icons.Rounded.Person,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
                modifier = Modifier
                    .weight(1f)
                    .testTag("new_first_name_input")
            )

            GlassCompactInput(
                value = usernameInput,
                onValueChange = onUsernameChanged,
                label = stringResource(R.string.new_username_label),
                placeholder = stringResource(R.string.new_username_hint),
                leadingIcon = Icons.Rounded.AlternateEmail,
                prefixText = "@",
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                keyboardActions = KeyboardActions(onDone = { onConfirmClick() }),
                modifier = Modifier
                    .weight(1f)
                    .testTag("new_username_input")
            )
        }

        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Raised3DButton(
                text = stringResource(R.string.confirm_changes_button),
                icon = Icons.Rounded.CheckCircle,
                onClick = onConfirmClick,
                enabled = !isBusy || isConfirming,
                isLoading = isConfirming,
                topColor = BtnEmeraldTop,
                endColor = BtnEmeraldEnd,
                depthColor = BtnEmeraldDepth,
                contentColor = DeepSpaceDark,
                faceHeight = 46.dp,
                depthHeight = 4.dp,
                modifier = Modifier
                    .weight(1.3f)
                    .testTag("confirm_changes_button")
            )

            Raised3DButton(
                text = stringResource(R.string.live_check_button),
                icon = Icons.Rounded.Radar,
                onClick = onLiveCheckClick,
                enabled = !isBusy || isLiveChecking,
                isLoading = isLiveChecking,
                topColor = BtnAmberTop,
                endColor = BtnAmberEnd,
                depthColor = BtnAmberDepth,
                contentColor = DeepSpaceDark,
                faceHeight = 46.dp,
                depthHeight = 4.dp,
                modifier = Modifier
                    .weight(1f)
                    .testTag("live_check_button")
            )
        }
    }
}

@Composable
private fun ResultAndLiveStatusCard(
    changeResult: ProfileChangeResult?,
    liveCheckSnapshot: LiveCheckSnapshot?,
    isLiveChecking: Boolean,
    isConfirming: Boolean,
    errorMessage: String?
) {
    val hasSuccess = changeResult != null
    GlassCard(
        modifier = Modifier
            .testTag("result_card")
            .animateContentSize(spring(stiffness = Spring.StiffnessMediumLow)),
        accentGlowColor = when {
            errorMessage != null -> ErrorCoral.copy(alpha = 0.45f)
            hasSuccess -> SuccessGreen.copy(alpha = 0.45f)
            else -> GlassBorderPurple
        },
        cornerRadius = 26.dp,
        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
    ) {
        CardSectionHeader(
            icon = Icons.Rounded.Verified,
            title = stringResource(R.string.result_card_title),
            accentColor = when {
                errorMessage != null -> ErrorCoral
                hasSuccess -> SuccessGreen
                else -> NeonPurple
            },
            trailingBadge = {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (liveCheckSnapshot != null) {
                        val liveShape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .testTag("live_check_result")
                                .semantics(mergeDescendants = true) {}
                                .clip(liveShape)
                                .background(WarningAmber.copy(alpha = 0.14f))
                                .border(0.8.dp, WarningAmber.copy(alpha = 0.45f), liveShape)
                                .padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "${stringResource(R.string.live_check_verified)} • ${liveCheckSnapshot.checkedAt}",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = WarningAmber
                            )
                        }
                    }

                    if (changeResult != null) {
                        val shape = RoundedCornerShape(50)
                        Row(
                            modifier = Modifier
                                .testTag("success_badge")
                                .semantics(mergeDescendants = true) {}
                                .clip(shape)
                                .background(SuccessGreenGlow)
                                .border(0.8.dp, SuccessGreen.copy(alpha = 0.65f), shape)
                                .padding(horizontal = 9.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(SuccessGreen)
                            )
                            Text(
                                text = stringResource(R.string.result_success_badge),
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                                color = SuccessGreen,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        if (isLiveChecking || isConfirming) {
            SkeletonIdentityLoader(modifier = Modifier.testTag("live_check_skeleton"))
        } else if (changeResult != null || liveCheckSnapshot != null) {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                if (changeResult != null) {
                    CompactDiffRow(
                        label = stringResource(R.string.result_first_name_label),
                        oldValue = changeResult.oldFirstName.ifBlank { "—" },
                        newValue = changeResult.newFirstName.ifBlank { "—" },
                        testTag = "result_first_name_diff"
                    )
                    CompactDiffRow(
                        label = stringResource(R.string.result_username_label),
                        oldValue = if (changeResult.oldUsername.isBlank()) "—" else "@${changeResult.oldUsername.removePrefix("@")}",
                        newValue = if (changeResult.newUsername.isBlank()) "—" else "@${changeResult.newUsername.removePrefix("@")}",
                        testTag = "result_username_diff"
                    )
                }
                if (liveCheckSnapshot != null) {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        color = GlassInputFill,
                        border = BorderStroke(0.8.dp, WarningAmber.copy(alpha = 0.30f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = liveCheckSnapshot.firstName.ifBlank { "—" },
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                color = SoftWhite,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("live_check_first_name")
                            )
                            Text(
                                text = if (liveCheckSnapshot.username.isBlank()) "—" else "@${liveCheckSnapshot.username.removePrefix("@")}",
                                style = MaterialTheme.typography.titleMedium.copy(fontSize = 13.sp),
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("live_check_username")
                            )
                        }
                    }
                }
            }
        } else {
            Text(
                text = stringResource(R.string.result_waiting_hint),
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 12.sp),
                color = SubtleSlate,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun CompactDiffRow(
    label: String,
    oldValue: String,
    newValue: String,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
            .semantics(mergeDescendants = true) {},
        shape = RoundedCornerShape(12.dp),
        color = GlassInputFill,
        border = BorderStroke(0.8.dp, SuccessGreen.copy(alpha = 0.25f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MutedSlate
            )
            Spacer(modifier = Modifier.width(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = oldValue,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedSlate,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "to",
                    tint = SuccessGreen,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = newValue,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp
                    ),
                    color = SuccessGreen,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
