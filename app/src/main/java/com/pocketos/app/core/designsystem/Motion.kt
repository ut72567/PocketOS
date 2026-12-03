package com.pocketos.app.core.designsystem

import androidx.compose.animation.ContentTransform
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.FiniteAnimationSpec
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.VisibilityThreshold
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.interaction.InteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize

/**
 * Material 3–aligned motion tokens and shared transitions for PocketOS.
 */
object PocketMotion {
    const val TOP_LEVEL_DURATION_MS = 220
    const val DETAIL_ENTER_DURATION_MS = 300
    const val DETAIL_EXIT_DURATION_MS = 240
    const val ELEMENT_DURATION_MS = 220
    const val QUICK_DURATION_MS = 150

    val EmphasizedDecelerate = CubicBezierEasing(0.05f, 0.7f, 0.1f, 1.0f)
    val EmphasizedAccelerate = CubicBezierEasing(0.3f, 0.0f, 0.8f, 0.15f)

    fun floatTween(durationMillis: Int = ELEMENT_DURATION_MS): FiniteAnimationSpec<Float> =
        tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)

    fun colorTween(durationMillis: Int = ELEMENT_DURATION_MS): FiniteAnimationSpec<Color> =
        tween(durationMillis = durationMillis, easing = FastOutSlowInEasing)

    fun itemPlacementSpec(): FiniteAnimationSpec<IntOffset> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
        visibilityThreshold = IntOffset.VisibilityThreshold
    )

    fun contentSizeSpec(): FiniteAnimationSpec<IntSize> = spring(
        dampingRatio = Spring.DampingRatioNoBouncy,
        stiffness = Spring.StiffnessMediumLow,
        visibilityThreshold = IntSize.VisibilityThreshold
    )

    fun topLevelEnter(): EnterTransition =
        fadeIn(tween(TOP_LEVEL_DURATION_MS, easing = FastOutSlowInEasing)) +
            scaleIn(
                initialScale = 0.985f,
                animationSpec = tween(TOP_LEVEL_DURATION_MS, easing = EmphasizedDecelerate)
            )

    fun topLevelExit(): ExitTransition =
        fadeOut(tween(QUICK_DURATION_MS, easing = FastOutSlowInEasing))

    fun detailEnter(): EnterTransition =
        slideInHorizontally(
            animationSpec = tween(DETAIL_ENTER_DURATION_MS, easing = EmphasizedDecelerate),
            initialOffsetX = { fullWidth -> fullWidth / 5 }
        ) + fadeIn(tween(DETAIL_ENTER_DURATION_MS, easing = EmphasizedDecelerate))

    fun detailExit(): ExitTransition =
        slideOutHorizontally(
            animationSpec = tween(DETAIL_EXIT_DURATION_MS, easing = EmphasizedAccelerate),
            targetOffsetX = { fullWidth -> -fullWidth / 8 }
        ) + fadeOut(tween(DETAIL_EXIT_DURATION_MS, easing = EmphasizedAccelerate))

    fun detailPopEnter(): EnterTransition =
        slideInHorizontally(
            animationSpec = tween(DETAIL_ENTER_DURATION_MS, easing = EmphasizedDecelerate),
            initialOffsetX = { fullWidth -> -fullWidth / 8 }
        ) + fadeIn(tween(DETAIL_ENTER_DURATION_MS, easing = EmphasizedDecelerate))

    fun detailPopExit(): ExitTransition =
        slideOutHorizontally(
            animationSpec = tween(DETAIL_EXIT_DURATION_MS, easing = EmphasizedAccelerate),
            targetOffsetX = { fullWidth -> fullWidth / 5 }
        ) + fadeOut(tween(DETAIL_EXIT_DURATION_MS, easing = EmphasizedAccelerate))

    fun isTopLevelTransition(
        initialRoute: String?,
        targetRoute: String?,
        topLevelRoutes: Set<String>
    ): Boolean = initialRoute in topLevelRoutes && targetRoute in topLevelRoutes

    fun navEnterTransition(
        initialRoute: String?,
        targetRoute: String?,
        topLevelRoutes: Set<String>
    ): EnterTransition = if (isTopLevelTransition(initialRoute, targetRoute, topLevelRoutes)) {
        topLevelEnter()
    } else {
        detailEnter()
    }

    fun navExitTransition(
        initialRoute: String?,
        targetRoute: String?,
        topLevelRoutes: Set<String>
    ): ExitTransition = if (isTopLevelTransition(initialRoute, targetRoute, topLevelRoutes)) {
        topLevelExit()
    } else {
        detailExit()
    }

    fun navPopEnterTransition(
        initialRoute: String?,
        targetRoute: String?,
        topLevelRoutes: Set<String>
    ): EnterTransition = if (isTopLevelTransition(initialRoute, targetRoute, topLevelRoutes)) {
        topLevelEnter()
    } else {
        detailPopEnter()
    }

    fun navPopExitTransition(
        initialRoute: String?,
        targetRoute: String?,
        topLevelRoutes: Set<String>
    ): ExitTransition = if (isTopLevelTransition(initialRoute, targetRoute, topLevelRoutes)) {
        topLevelExit()
    } else {
        detailPopExit()
    }

    val bottomBarEnter: EnterTransition =
        expandVertically(
            animationSpec = tween(220, easing = EmphasizedDecelerate),
            expandFrom = Alignment.Top
        ) + slideInVertically(
            animationSpec = tween(220, easing = EmphasizedDecelerate),
            initialOffsetY = { it / 2 }
        ) + fadeIn(tween(180))

    val bottomBarExit: ExitTransition =
        shrinkVertically(
            animationSpec = tween(180, easing = EmphasizedAccelerate),
            shrinkTowards = Alignment.Top
        ) + slideOutVertically(
            animationSpec = tween(180, easing = EmphasizedAccelerate),
            targetOffsetY = { it / 2 }
        ) + fadeOut(tween(140))

    val sectionExpand: EnterTransition =
        expandVertically(tween(ELEMENT_DURATION_MS, easing = EmphasizedDecelerate)) +
            fadeIn(tween(ELEMENT_DURATION_MS))

    val sectionShrink: ExitTransition =
        shrinkVertically(tween(QUICK_DURATION_MS, easing = EmphasizedAccelerate)) +
            fadeOut(tween(QUICK_DURATION_MS))

    val iconButtonEnter: EnterTransition =
        fadeIn(tween(QUICK_DURATION_MS)) + scaleIn(
            initialScale = 0.8f,
            animationSpec = tween(QUICK_DURATION_MS, easing = EmphasizedDecelerate)
        )

    val iconButtonExit: ExitTransition =
        fadeOut(tween(120)) + scaleOut(
            targetScale = 0.8f,
            animationSpec = tween(120, easing = EmphasizedAccelerate)
        )

    fun contentFadeTransform(): ContentTransform = ContentTransform(
        targetContentEnter = fadeIn(tween(ELEMENT_DURATION_MS, easing = EmphasizedDecelerate)) +
            scaleIn(
                initialScale = 0.985f,
                animationSpec = tween(ELEMENT_DURATION_MS, easing = EmphasizedDecelerate)
            ),
        initialContentExit = fadeOut(tween(QUICK_DURATION_MS, easing = FastOutSlowInEasing)),
        sizeTransform = SizeTransform(clip = false)
    )

    fun statusTextTransform(): ContentTransform =
        fadeIn(tween(QUICK_DURATION_MS, easing = EmphasizedDecelerate)) togetherWith
            fadeOut(tween(120, easing = FastOutSlowInEasing))

    @Composable
    fun animatePressScale(
        interactionSource: InteractionSource,
        pressedScale: Float = 0.985f
    ): Float {
        val isPressed by interactionSource.collectIsPressedAsState()
        val scale by animateFloatAsState(
            targetValue = if (isPressed) pressedScale else 1f,
            animationSpec = tween(durationMillis = 120, easing = FastOutSlowInEasing),
            label = "press_scale"
        )
        return scale
    }
}
