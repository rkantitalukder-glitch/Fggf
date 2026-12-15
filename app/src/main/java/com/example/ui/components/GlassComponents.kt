package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.SessionStatus
import com.example.ui.theme.BtnIndigoDepth
import com.example.ui.theme.BtnIndigoEnd
import com.example.ui.theme.BtnIndigoTop
import com.example.ui.theme.DeepSpaceDark
import com.example.ui.theme.ErrorCoral
import com.example.ui.theme.GlassBorderCyan
import com.example.ui.theme.GlassBorderHighlight
import com.example.ui.theme.GlassBorderPurple
import com.example.ui.theme.GlassFillBottom
import com.example.ui.theme.GlassFillTop
import com.example.ui.theme.GlassInputFill
import com.example.ui.theme.MutedSlate
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonPurple
import com.example.ui.theme.NeonVioletGlow
import com.example.ui.theme.SoftWhite
import com.example.ui.theme.SubtleSlate
import com.example.ui.theme.SuccessGreen

@Composable
fun DeepSpaceGlassBackdrop(
    modifier: Modifier = Modifier
) {
    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(DeepSpaceDark)
    ) {
        val w = size.width
        val h = size.height

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonCyan.copy(alpha = 0.24f),
                    NeonCyan.copy(alpha = 0.06f),
                    Color.Transparent
                ),
                center = Offset(w * 0.14f, h * 0.10f),
                radius = w * 0.65f
            ),
            radius = w * 0.65f,
            center = Offset(w * 0.14f, h * 0.10f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    NeonPurple.copy(alpha = 0.30f),
                    NeonVioletGlow.copy(alpha = 0.08f),
                    Color.Transparent
                ),
                center = Offset(w * 0.88f, h * 0.38f),
                radius = w * 0.72f
            ),
            radius = w * 0.72f,
            center = Offset(w * 0.88f, h * 0.38f)
        )

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    BtnIndigoEnd.copy(alpha = 0.14f),
                    NeonCyan.copy(alpha = 0.12f),
                    Color.Transparent
                ),
                center = Offset(w * 0.24f, h * 0.86f),
                radius = w * 0.68f
            ),
            radius = w * 0.68f,
            center = Offset(w * 0.24f, h * 0.86f)
        )
    }
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    accentGlowColor: Color = GlassBorderCyan,
    contentPadding: PaddingValues = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val shape = RoundedCornerShape(22.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 18.dp,
                shape = shape,
                ambientColor = accentGlowColor.copy(alpha = 0.28f),
                spotColor = accentGlowColor.copy(alpha = 0.22f)
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        GlassFillTop,
                        GlassFillBottom
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        GlassBorderHighlight,
                        accentGlowColor,
                        GlassBorderPurple
                    )
                ),
                shape = shape
            )
    ) {
        // Subtle specular top glass reflection line
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.White.copy(alpha = 0.45f),
                            Color.Transparent
                        )
                    )
                )
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(contentPadding),
            content = content
        )
    }
}

/**
 * Tactile raised 3D pill button with extruded bottom bevel, glossy top rim,
 * colored ambient glow, and physical press-down depth animation.
 */
@Composable
fun Raised3DButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    topColor: Color = BtnIndigoTop,
    endColor: Color = BtnIndigoEnd,
    depthColor: Color = BtnIndigoDepth,
    contentColor: Color = SoftWhite,
    faceHeight: Dp = 46.dp,
    depthHeight: Dp = 5.dp
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled && !isLoading) depthHeight - 1.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "3d_press_offset"
    )
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled && !isLoading) 0.97f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "3d_press_scale"
    )

    val shape = RoundedCornerShape(16.dp)
    val effectiveAlpha = if (enabled) 1f else 0.50f

    Box(
        modifier = modifier
            .height(faceHeight + depthHeight)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
                alpha = effectiveAlpha
            }
            .shadow(
                elevation = if (enabled) 14.dp else 2.dp,
                shape = shape,
                ambientColor = topColor.copy(alpha = 0.55f),
                spotColor = endColor.copy(alpha = 0.55f)
            )
    ) {
        // 3D Extruded Bottom Lip / Base
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .align(Alignment.BottomCenter)
                .clip(shape)
                .background(depthColor)
                .border(1.dp, Color.Black.copy(alpha = 0.35f), shape)
        )

        // Raised Top Interactive Face
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(faceHeight)
                .offset(y = pressOffset)
                .clip(shape)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(topColor, endColor)
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.65f),
                            Color.White.copy(alpha = 0.14f)
                        )
                    ),
                    shape = shape
                )
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    enabled = enabled && !isLoading,
                    onClick = onClick
                ),
            contentAlignment = Alignment.Center
        ) {
            // Glossy upper specular highlight for 3D glass look
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(faceHeight * 0.48f)
                    .align(Alignment.TopCenter)
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.28f),
                                Color.Transparent
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier.padding(horizontal = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        color = contentColor,
                        strokeWidth = 2.2.dp
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun Raised3DMiniChip(
    text: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    topColor: Color,
    endColor: Color,
    depthColor: Color,
    contentColor: Color = SoftWhite
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val depthHeight = 3.dp

    val pressOffset by animateDpAsState(
        targetValue = if (isPressed && enabled && !isLoading) 2.5.dp else 0.dp,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessHigh
        ),
        label = "mini_3d_offset"
    )
    val shape = RoundedCornerShape(12.dp)

    Box(
        modifier = modifier
            .minimumInteractiveComponentSize()
            .height(36.dp + depthHeight)
            .graphicsLayer { alpha = if (enabled) 1f else 0.5f }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .padding(top = depthHeight)
                .clip(shape)
                .background(depthColor)
        )
        Box(
            modifier = Modifier
                .height(36.dp)
                .offset(y = pressOffset)
                .clip(shape)
                .background(Brush.horizontalGradient(listOf(topColor, endColor)))
                .border(1.dp, Color.White.copy(alpha = 0.45f), shape)
                .clickable(
                    interactionSource = interactionSource,
                    indication = ripple(color = Color.White.copy(alpha = 0.35f)),
                    enabled = enabled && !isLoading,
                    onClick = onClick
                )
                .padding(horizontal = 11.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(13.dp),
                        color = contentColor,
                        strokeWidth = 2.dp
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                } else {
                    Icon(
                        imageVector = icon,
                        contentDescription = text,
                        tint = contentColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                }
                Text(
                    text = text,
                    style = MaterialTheme.typography.labelMedium.copy(fontSize = 11.5.sp),
                    color = contentColor,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun GlassCompactInput(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String,
    modifier: Modifier = Modifier,
    leadingIcon: ImageVector? = null,
    prefixText: String? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),
        label = {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlate,
                maxLines = 1
            )
        },
        placeholder = {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyMedium,
                color = SubtleSlate,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        leadingIcon = if (leadingIcon != null) {
            {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = NeonCyan.copy(alpha = 0.85f),
                    modifier = Modifier.size(18.dp)
                )
            }
        } else null,
        prefix = if (prefixText != null) {
            {
                Text(
                    text = prefixText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = NeonCyan,
                    fontWeight = FontWeight.SemiBold
                )
            }
        } else null,
        singleLine = true,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions,
        textStyle = MaterialTheme.typography.bodyMedium.copy(
            color = SoftWhite,
            fontSize = 13.5.sp
        ),
        shape = RoundedCornerShape(14.dp),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = SoftWhite,
            unfocusedTextColor = SoftWhite,
            focusedContainerColor = GlassInputFill,
            unfocusedContainerColor = GlassInputFill,
            focusedBorderColor = NeonCyan,
            unfocusedBorderColor = GlassBorderHighlight.copy(alpha = 0.35f),
            cursorColor = NeonCyan,
            focusedLabelColor = NeonCyan,
            unfocusedLabelColor = MutedSlate
        )
    )
}

@Composable
fun SkeletonShimmerBlock(
    modifier: Modifier = Modifier,
    height: Dp = 16.dp,
    cornerRadius: Dp = 10.dp
) {
    val transition = rememberInfiniteTransition(label = "skeleton_shimmer")
    val shimmerOffset by transition.animateFloat(
        initialValue = -300f,
        targetValue = 900f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            Color(0x18FFFFFF),
            Color(0x4200E5FF),
            Color(0x3D8A2BE2),
            Color(0x18FFFFFF)
        ),
        start = Offset(shimmerOffset, 0f),
        end = Offset(shimmerOffset + 320f, 120f)
    )
    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(cornerRadius))
            .background(shimmerBrush)
    )
}

@Composable
fun SkeletonIdentityLoader(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        SkeletonShimmerBlock(
            modifier = Modifier.size(56.dp),
            height = 56.dp,
            cornerRadius = 28.dp
        )
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SkeletonShimmerBlock(modifier = Modifier.width(120.dp), height = 16.dp)
            SkeletonShimmerBlock(modifier = Modifier.width(150.dp), height = 14.dp)
        }
    }
}

@Composable
fun PulsingStatusPill(
    status: SessionStatus,
    modifier: Modifier = Modifier
) {
    val targetColor by animateColorAsState(
        targetValue = when (status) {
            SessionStatus.READY -> NeonCyan
            SessionStatus.LIVE -> SuccessGreen
            SessionStatus.SYNCING -> NeonPurple
            SessionStatus.EXPIRED -> ErrorCoral
        },
        label = "status_color"
    )
    val labelText = when (status) {
        SessionStatus.READY -> "READY"
        SessionStatus.LIVE -> "LIVE"
        SessionStatus.SYNCING -> "SYNCING"
        SessionStatus.EXPIRED -> "EXPIRED"
    }

    val infiniteTransition = rememberInfiniteTransition(label = "status_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_alpha"
    )

    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .semantics(mergeDescendants = true) {}
            .clip(shape)
            .background(targetColor.copy(alpha = 0.14f))
            .border(1.dp, targetColor.copy(alpha = 0.5f), shape)
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .size(7.dp)
                .clip(CircleShape)
                .background(targetColor.copy(alpha = pulseAlpha))
        )
        Text(
            text = labelText,
            style = MaterialTheme.typography.labelSmall,
            color = targetColor,
            fontWeight = FontWeight.Bold
        )
    }
}
