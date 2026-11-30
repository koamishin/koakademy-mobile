package com.example.myapplication.ui.onboarding

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowForward
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.AssignmentTurnedIn
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.myapplication.ui.PlatformBackHandler
import com.example.myapplication.ui.portal.DetailRow
import com.example.myapplication.ui.theme.AppTheme
import com.example.myapplication.ui.theme.ArchShape
import com.example.myapplication.ui.theme.KoMotion
import com.example.myapplication.ui.theme.SquircleShape
import kotlinx.coroutines.launch

private data class OnboardingPage(
    val kicker: String,
    val title: String,
    val body: String,
    val art: ImageVector,
    val sampleTitle: String,
    val rows: List<Pair<String, String>>,
    val progress: Float,
    val tone: OnboardingTone,
)

private enum class OnboardingTone { Primary, Tertiary, Secondary }

private val pages = listOf(
    OnboardingPage(
        kicker = "Schedule",
        title = "Your class day,\nin one place.",
        body = "Every session with its room, instructor and time — and what comes next.",
        art = Icons.Outlined.CalendarMonth,
        sampleTitle = "Monday",
        rows = listOf(
            "10:00 AM" to "CS 201 · Room 304",
            "1:00 PM" to "CS 210 · Lab 2",
        ),
        progress = 0.6f,
        tone = OnboardingTone.Primary,
    ),
    OnboardingPage(
        kicker = "Updates",
        title = "Clear standing\nand notices.",
        body = "Follow registrar advisories, attendance and term progress without digging through menus.",
        art = Icons.Outlined.AssignmentTurnedIn,
        sampleTitle = "Registrar & standing",
        rows = listOf(
            "Term progress" to "Week 12 of 18",
            "Units enrolled" to "17 units",
            "Registrar notice" to "Enrollment Nov 4",
        ),
        progress = 0.67f,
        tone = OnboardingTone.Tertiary,
    ),
    OnboardingPage(
        kicker = "Records",
        title = "Grades and tuition,\ntogether.",
        body = "Ratings as they are posted, attendance, and the balance you still have to settle.",
        art = Icons.Outlined.AccountBalanceWallet,
        sampleTitle = "First semester",
        rows = listOf(
            "General average" to "1.51",
            "Units enrolled" to "17",
            "Balance due" to "₱12,450.00",
        ),
        progress = 0.71f,
        tone = OnboardingTone.Secondary,
    ),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun OnboardingScreen(onFinished: () -> Unit) {
    val pagerState = rememberPagerState(pageCount = { pages.size })
    val scope = rememberCoroutineScope()
    val colors = MaterialTheme.colorScheme
    val isLastPage = pagerState.currentPage == pages.lastIndex

    PlatformBackHandler(enabled = pagerState.currentPage > 0) {
        scope.launch {
            pagerState.animateScrollToPage((pagerState.currentPage - 1).coerceAtLeast(0))
        }
    }

    Scaffold(
        containerColor = colors.background,
        topBar = {
            TopAppBar(
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            modifier = Modifier.size(32.dp),
                            shape = SquircleShape,
                            color = colors.primary,
                            contentColor = colors.onPrimary,
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = "K",
                                    style = MaterialTheme.typography.titleSmall,
                                )
                            }
                        }
                        Spacer(Modifier.width(10.dp))
                        Text(
                            text = "KoAkademy",
                            style = MaterialTheme.typography.titleMedium,
                        )
                    }
                },
                actions = {
                    if (!isLastPage) {
                        TextButton(onClick = onFinished) {
                            Text("Skip")
                        }
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = colors.background,
                    titleContentColor = colors.onBackground,
                ),
            )
        },
        bottomBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 24.dp)
                    .padding(top = 8.dp, bottom = 16.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    pages.indices.forEach { index ->
                        val selected = index == pagerState.currentPage
                        val fill by animateColorAsState(
                            targetValue = if (selected) {
                                colors.primary
                            } else {
                                colors.outlineVariant
                            },
                            animationSpec = KoMotion.color,
                            label = "pageBar",
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(6.dp)
                                .background(fill, CircleShape),
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    if (pagerState.currentPage > 0) {
                        OutlinedButton(
                            onClick = {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage - 1)
                                }
                            },
                            modifier = Modifier.weight(1f).height(56.dp),
                            shape = CircleShape,
                        ) {
                            Text("Back")
                        }
                    }
                    Button(
                        onClick = {
                            if (isLastPage) {
                                onFinished()
                            } else {
                                scope.launch {
                                    pagerState.animateScrollToPage(pagerState.currentPage + 1)
                                }
                            }
                        },
                        modifier = Modifier.weight(1f).height(56.dp),
                        shape = CircleShape,
                    ) {
                        Text(if (isLastPage) "Get started" else "Continue")
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize().padding(innerPadding),
            verticalAlignment = Alignment.CenterVertically,
            beyondViewportPageCount = 1,
        ) { index ->
            PageContent(page = pages[index])
        }
    }
}

@Composable
private fun PageContent(page: OnboardingPage) {
    val colors = MaterialTheme.colorScheme
    val (container, content) = when (page.tone) {
        OnboardingTone.Primary -> colors.primaryContainer to colors.onPrimaryContainer
        OnboardingTone.Tertiary -> colors.tertiaryContainer to colors.onTertiaryContainer
        OnboardingTone.Secondary -> colors.secondaryContainer to colors.onSecondaryContainer
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp)
            .padding(top = 6.dp, bottom = 10.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(230.dp),
        ) {
            Surface(
                modifier = Modifier.fillMaxSize(),
                shape = ArchShape,
                color = container,
                contentColor = content,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Canvas(Modifier.fillMaxSize()) {
                        val short = size.minDimension
                        drawCircle(
                            color = content.copy(alpha = 0.08f),
                            radius = short * 0.55f,
                            center = Offset(size.width * 0.82f, size.height * 0.7f),
                        )
                        drawCircle(
                            color = content.copy(alpha = 0.10f),
                            radius = short * 0.34f,
                            center = Offset(size.width * 0.2f, size.height * 0.24f),
                        )
                    }
                    Icon(
                        imageVector = page.art,
                        contentDescription = null,
                        modifier = Modifier.size(84.dp),
                    )
                }
            }
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(start = 18.dp, bottom = 16.dp),
                shape = CircleShape,
                color = colors.background,
                contentColor = colors.primary,
            ) {
                Text(
                    text = page.kicker.uppercase(),
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Text(
            text = page.title,
            style = MaterialTheme.typography.displaySmall,
            color = colors.onBackground,
        )
        Spacer(Modifier.height(10.dp))
        Text(
            text = page.body,
            style = MaterialTheme.typography.bodyLarge,
            color = colors.onSurfaceVariant,
        )

        Spacer(Modifier.height(24.dp))
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.large,
            color = colors.surfaceContainerLow,
        ) {
            Column(modifier = Modifier.fillMaxWidth().padding(16.dp)) {
                Text(
                    text = page.sampleTitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.onSurfaceVariant,
                )
                Spacer(Modifier.height(2.dp))
                page.rows.forEachIndexed { index, (label, value) ->
                    DetailRow(label = label, value = value)
                    if (index < page.rows.lastIndex) {
                        HorizontalDivider(color = colors.outlineVariant)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .background(colors.surfaceContainerHighest, CircleShape),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(page.progress)
                            .height(6.dp)
                            .background(colors.primary, CircleShape),
                    )
                }
            }
        }
    }
}

@Preview(name = "Onboarding")
@Composable
private fun OnboardingPreview() {
    AppTheme {
        OnboardingScreen(onFinished = {})
    }
}
