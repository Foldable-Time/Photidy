package app.photidy.feature.insights

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.photidy.core.designsystem.components.PhotidyLockedState
import app.photidy.core.designsystem.components.PhotidyMetricTile
import app.photidy.core.designsystem.components.PhotidyScreen
import app.photidy.core.designsystem.components.PhotidyTopBar
import app.photidy.core.designsystem.theme.PhotidySpacing
import app.photidy.core.designsystem.theme.PhotidyTheme as Theme
import app.photidy.core.designsystem.theme.PhotidyWidthClass
import app.photidy.core.designsystem.theme.rememberPhotidyWidthClass
import app.photidy.core.localization.PhotidyFormatters
import app.photidy.core.localization.R as LocR
import app.photidy.core.model.AlbumUsage
import app.photidy.core.model.InsightsSummary
import app.photidy.core.model.MonthCount
import java.util.Locale

@Composable
fun InsightsRoute(
    onBack: (() -> Unit)?,
    onOpenDuplicates: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val viewModel: InsightsViewModel = viewModel()
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    InsightsScreen(
        state = state.summary,
        hasAccess = state.hasAccess,
        onBack = onBack,
        onOpenDuplicates = onOpenDuplicates,
        modifier = modifier,
    )
}

@Composable
fun InsightsScreen(
    state: InsightsSummary,
    onBack: (() -> Unit)?,
    onOpenDuplicates: () -> Unit,
    modifier: Modifier = Modifier,
    hasAccess: Boolean = true,
) {
    val widthClass = rememberPhotidyWidthClass()
    val expanded = widthClass == PhotidyWidthClass.EXPANDED
    val locale: Locale = LocalConfiguration.current.locales[0]

    PhotidyScreen(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding(),
        ) {
            PhotidyTopBar(
                title = stringResource(LocR.string.insights_title),
                onBack = onBack,
            )
            if (!hasAccess) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    PhotidyLockedState()
                }
                return@Column
            }
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        horizontal = if (expanded) PhotidySpacing.xxl else PhotidySpacing.lg,
                        vertical = PhotidySpacing.sm,
                    ),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
            ) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 960.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md),
                ) {
                    MetricGrid(state = state, expanded = expanded, locale = locale)

                    CompositionCard(state = state, locale = locale)

                    MonthlyCard(state = state, locale = locale)

                    if (expanded) {
                        Row(horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md)) {
                            StorageCard(
                                state = state,
                                locale = locale,
                                modifier = Modifier.weight(1f),
                            )
                            SessionCard(
                                state = state,
                                locale = locale,
                                modifier = Modifier.weight(1f),
                            )
                        }
                    } else {
                        StorageCard(state = state, locale = locale)
                        SessionCard(state = state, locale = locale)
                    }

                    DuplicatesCard(
                        state = state,
                        locale = locale,
                        onOpenDuplicates = onOpenDuplicates,
                    )
                }
                Spacer(Modifier.height(PhotidySpacing.xxl))
            }
        }
    }
}

@Composable
private fun MetricGrid(
    state: InsightsSummary,
    expanded: Boolean,
    locale: Locale,
) {
    if (expanded) {
        Row(horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md)) {
            MetricTile(state.totalPhotos, LocR.string.insights_total, locale, Modifier.weight(1f))
            MetricTile(
                state.organizedCount,
                LocR.string.insights_organized,
                locale,
                Modifier.weight(1f),
            )
            MetricTile(
                state.deleteCandidateCount,
                LocR.string.insights_delete,
                locale,
                Modifier.weight(1f),
            )
            MetricTile(
                state.favoriteCount,
                LocR.string.insights_favorites,
                locale,
                Modifier.weight(1f),
            )
        }
    } else {
        Column(verticalArrangement = Arrangement.spacedBy(PhotidySpacing.md)) {
            Row(horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md)) {
                MetricTile(
                    state.totalPhotos,
                    LocR.string.insights_total,
                    locale,
                    Modifier.weight(1f),
                )
                MetricTile(
                    state.organizedCount,
                    LocR.string.insights_organized,
                    locale,
                    Modifier.weight(1f),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(PhotidySpacing.md)) {
                MetricTile(
                    state.deleteCandidateCount,
                    LocR.string.insights_delete,
                    locale,
                    Modifier.weight(1f),
                )
                MetricTile(
                    state.favoriteCount,
                    LocR.string.insights_favorites,
                    locale,
                    Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun MetricTile(
    value: Int,
    labelRes: Int,
    locale: Locale,
    modifier: Modifier = Modifier,
) {
    PhotidyMetricTile(
        value = PhotidyFormatters.formatNumber(value, locale),
        label = stringResource(labelRes),
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun InsightsScreenPreview() {
    Theme(settings = app.photidy.core.model.AppSettings()) {
        InsightsScreen(
            state = InsightsSummary(
                totalPhotos = 56,
                organizedCount = 21,
                deleteCandidateCount = 7,
                favoriteCount = 4,
                monthly = (0 until 12).map { MonthCount(2026, it + 1, (it * 3) % 7) },
                session = app.photidy.core.model.SessionStats(20, 12, 5, 2),
                storageBytes = 860_000_000,
                videoCount = 4,
                screenshotCount = 9,
                largestAlbums = listOf(
                    AlbumUsage("camera", "Camera", 30, 420_000_000),
                    AlbumUsage("travel", "Travel", 12, 260_000_000),
                    AlbumUsage("chat", "Screenshots", 8, 90_000_000),
                ),
                duplicateGroupCount = 3,
                duplicateReclaimBytes = 24_000_000,
                reclaimBytes = 48_000_000,
            ),
            onBack = {},
            onOpenDuplicates = {},
        )
    }
}
