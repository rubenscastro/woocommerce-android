package com.woocommerce.android.ui.woopos.settings.details.security.apppinning

import android.content.Intent
import android.provider.Settings
import androidx.annotation.StringRes
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.woocommerce.android.R
import com.woocommerce.android.ui.woopos.common.composeui.WooPosPreview
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosBackButton
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosButton
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosCloseButton
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosDialogWrapper
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosOutlinedButton
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosPhoneModalStyle
import com.woocommerce.android.ui.woopos.common.composeui.component.WooPosText
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.WooPosBreakpoint
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.WooPosIconSize
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.WooPosSpacing
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.WooPosTheme
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.WooPosTypography
import com.woocommerce.android.ui.woopos.common.composeui.designsystem.currentWooPosBreakpoint

@Composable
fun WooPosAppPinningGuideDialog(
    isVisible: Boolean,
    onDismissRequest: () -> Unit,
) {
    val title = stringResource(R.string.woopos_security_set_up_app_pinning)
    val isPhone = currentWooPosBreakpoint() == WooPosBreakpoint.Phone
    WooPosDialogWrapper(
        modifier = Modifier.widthIn(max = GUIDE_MAX_WIDTH),
        widthFraction = 1f,
        isVisible = isVisible,
        dialogBackgroundContentDescription = title,
        phoneStyle = WooPosPhoneModalStyle.FullScreen(title),
        // The full-screen modal of phones has its own title and close button.
        onCloseClick = onDismissRequest.takeIf { isPhone },
        onDismissRequest = onDismissRequest,
    ) {
        AppPinningGuideContent(title = title, isPhone = isPhone, onClose = onDismissRequest)
    }
}

@Composable
private fun AppPinningGuideContent(title: String, isPhone: Boolean, onClose: () -> Unit) {
    val slides = WooPosAppPinningGuideSlide.entries
    var index by rememberSaveable { mutableIntStateOf(0) }
    val context = LocalContext.current
    // Spacing tokens are halved on phones, so a larger one keeps the same room around the page dots there.
    val slideSpacing = if (isPhone) WooPosSpacing.Huge.value else WooPosSpacing.XXLarge.value
    Column(
        modifier = if (isPhone) Modifier.fillMaxSize() else Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(WooPosSpacing.Large.value),
    ) {
        if (!isPhone) GuideHeader(title, onClose)
        Column(
            modifier = Modifier
                .weight(1f, fill = isPhone)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(slideSpacing, Alignment.CenterVertically),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                SlideArrow(isForward = false, isEnabled = index > 0) { index-- }
                WooPosAppPinningIllustration(
                    slide = slides[index],
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .widthIn(max = if (isPhone) PHONE_ILLUSTRATION_MAX_WIDTH else ILLUSTRATION_MAX_WIDTH),
                    isPhone = isPhone,
                )
                SlideArrow(isForward = true, isEnabled = index < slides.lastIndex) { index++ }
            }
            PageIndicator(index = index, count = slides.size)
            SlideCaption(slides[index])
        }
        if (index == slides.lastIndex) {
            WooPosButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.done),
                onClick = onClose,
            )
        } else {
            WooPosOutlinedButton(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.woopos_app_pinning_guide_open_settings),
                onClick = { context.startActivity(Intent(Settings.ACTION_SETTINGS)) },
            )
        }
    }
}

@Composable
private fun GuideHeader(title: String, onClose: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        WooPosText(
            text = title,
            style = WooPosTypography.Heading,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
            modifier = Modifier
                .padding(horizontal = WooPosSpacing.XXXLarge.value)
                .semantics { heading() },
        )
        WooPosCloseButton(
            contentDescription = stringResource(R.string.close),
            onClick = onClose,
            modifier = Modifier.align(Alignment.CenterEnd),
        )
    }
}

@Composable
private fun SlideArrow(isForward: Boolean, isEnabled: Boolean, onClick: () -> Unit) {
    val label = if (isForward) R.string.woopos_app_pinning_guide_next else R.string.woopos_app_pinning_guide_previous
    WooPosBackButton(
        modifier = Modifier.alpha(if (isEnabled) 1f else 0f),
        contentDescription = stringResource(label),
        iconModifier = Modifier
            .size(WooPosIconSize.Small.value)
            .rotate(if (isForward) HALF_TURN else 0f),
        enabled = isEnabled,
        onClick = onClick,
    )
}

@Composable
private fun PageIndicator(index: Int, count: Int) {
    val step = stringResource(R.string.woopos_app_pinning_guide_step, index + 1, count)
    Row(
        modifier = Modifier.clearAndSetSemantics { contentDescription = step },
        horizontalArrangement = Arrangement.spacedBy(WooPosSpacing.Small.value),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        repeat(count) { page ->
            val isCurrent = page == index
            val width by animateDpAsState(if (isCurrent) ACTIVE_DOT_WIDTH else DOT_SIZE, label = "dot")
            Box(
                Modifier
                    .width(width)
                    .height(DOT_SIZE)
                    .then(
                        if (isCurrent) {
                            Modifier.background(WooPosTheme.colors.onSurfaceVariantHighest, CircleShape)
                        } else {
                            Modifier.border(DOT_BORDER, WooPosTheme.colors.outline, CircleShape)
                        }
                    )
            )
        }
    }
}

/** Every caption takes its place, so the dialog keeps its height between slides. */
@Composable
private fun SlideCaption(slide: WooPosAppPinningGuideSlide) {
    Box(contentAlignment = Alignment.Center) {
        WooPosAppPinningGuideSlide.entries.forEach { page ->
            WooPosText(
                text = stringResource(page.caption),
                style = WooPosTypography.BodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                modifier = if (page == slide) Modifier else Modifier.alpha(0f).clearAndSetSemantics { },
            )
        }
    }
}

private val WooPosAppPinningGuideSlide.caption: Int
    @StringRes get() = when (this) {
        WooPosAppPinningGuideSlide.SEARCH_SETTINGS -> R.string.woopos_app_pinning_guide_search_caption
        WooPosAppPinningGuideSlide.TURN_ON -> R.string.woopos_app_pinning_guide_turn_on_caption
        WooPosAppPinningGuideSlide.PIN_APP -> R.string.woopos_app_pinning_guide_pin_caption
    }

private const val HALF_TURN = 180f
private val GUIDE_MAX_WIDTH = 720.dp
private val ILLUSTRATION_MAX_WIDTH = 338.dp
private val PHONE_ILLUSTRATION_MAX_WIDTH = 200.dp
private val DOT_SIZE = 10.dp
private val ACTIVE_DOT_WIDTH = 40.dp
private val DOT_BORDER = 1.dp

@WooPosPreview
@Composable
fun WooPosAppPinningGuideDialogPreview() {
    WooPosTheme {
        WooPosAppPinningGuideDialog(isVisible = true, onDismissRequest = {})
    }
}
