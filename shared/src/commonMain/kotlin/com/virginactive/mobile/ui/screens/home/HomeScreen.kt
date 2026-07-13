package com.virginactive.mobile.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.virginactive.mobile.domain.model.ActionRef
import com.virginactive.mobile.domain.model.ManifestBlock
import com.virginactive.mobile.presentation.viewmodel.HomeViewModel
import com.virginactive.mobile.ui.components.CarouselEmptyState
import com.virginactive.mobile.ui.components.ClassCard
import com.virginactive.mobile.ui.components.EmptyScreen
import com.virginactive.mobile.ui.components.ErrorScreen
import com.virginactive.mobile.ui.components.GoalCard
import com.virginactive.mobile.ui.components.GreetingHeader
import com.virginactive.mobile.ui.components.HeroBanner
import com.virginactive.mobile.ui.components.HomeWelcomeSection
import com.virginactive.mobile.ui.components.LoadingScreen
import com.virginactive.mobile.ui.components.MyClubCard
import com.virginactive.mobile.ui.components.RewardCard
import com.virginactive.mobile.ui.components.SectionHeader
import com.virginactive.mobile.ui.theme.Black
import com.virginactive.mobile.ui.theme.BorderGray
import com.virginactive.mobile.ui.theme.MediumGray
import com.virginactive.mobile.ui.theme.Red
import com.virginactive.mobile.ui.theme.SurfaceGray
import com.virginactive.mobile.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onLogout: () -> Unit,
    onTimetable: (String) -> Unit,
    onClassDetail: (String, String) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "Virgin Active",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = Black,
                    )
                },
                actions = {
                    IconButton(onClick = onLogout) {
                        Icon(
                            Icons.AutoMirrored.Filled.Logout,
                            contentDescription = "Logout",
                            tint = MediumGray
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = SurfaceGray,
                    scrolledContainerColor = SurfaceGray,
                ),
            )
        },
        containerColor = SurfaceGray,
    ) { padding ->
        when {
            uiState.isLoading && uiState.blocks.isEmpty() -> LoadingScreen(
                modifier = Modifier.padding(
                    padding
                )
            )

            uiState.error != null && uiState.blocks.isEmpty() -> ErrorScreen(
                message = uiState.error!!,
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )

            uiState.blocks.isEmpty() -> EmptyScreen(
                message = "No content available",
                onRetry = viewModel::load,
                modifier = Modifier.padding(padding),
            )

            else -> LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 32.dp),
            ) {
                items(
                    uiState.blocks.size,
                    key = { index -> "${uiState.blocks[index].type}_$index" }) { index ->
                    val block = uiState.blocks[index]
                    val previous = uiState.blocks.getOrNull(index - 1)
                    val next = uiState.blocks.getOrNull(index + 1)
                    ManifestBlockItem(
                        block = block,
                        previousBlock = previous,
                        nextBlock = next,
                        onTimetable = onTimetable,
                        onClassDetail = onClassDetail,
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeSection(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 20.dp),
        content = content,
    )
}

@Composable
private fun ManifestBlockItem(
    block: ManifestBlock,
    previousBlock: ManifestBlock?,
    nextBlock: ManifestBlock?,
    onTimetable: (String) -> Unit,
    onClassDetail: (String, String) -> Unit,
) {
    when (block) {
        is ManifestBlock.Greeting -> {
            if (nextBlock is ManifestBlock.Hero) return
            GreetingHeader(block.title)
        }

        is ManifestBlock.Hero -> if (previousBlock is ManifestBlock.Greeting) {
            HomeWelcomeSection(
                greetingTitle = previousBlock.title,
                heroTitle = block.title,
                heroSubtitle = block.subtitle,
            )
        } else {
            HomeSection {
                HeroBanner(
                    title = block.title,
                    subtitle = block.subtitle,
                    modifier = Modifier.padding(horizontal = 16.dp),
                )
            }
        }

        is ManifestBlock.MyClub -> HomeSection {
            MyClubCard(
                name = block.name,
                addressLine = block.addressLine,
                openingHoursToday = block.openingHoursToday,
                phoneNumber = block.phoneNumber,
                modifier = Modifier.padding(horizontal = 16.dp),
            )
        }

        is ManifestBlock.ClassCarousel -> {
            val clubId = (block.viewAllAction as? ActionRef.OpenTimetable)?.clubId
            HomeSection {
                SectionHeader(
                    title = block.title,
                    subtitle = "Your upcoming classes",
                    onViewAll = clubId?.let { id -> { onTimetable(id) } },
                )
                if (block.items.isEmpty()) {
                    CarouselEmptyState(
                        message = "No classes coming up right now. Browse the full timetable to find your next session.",
                        actionLabel = "Browse timetable",
                        onAction = { clubId?.let(onTimetable) },
                    )
                } else {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        items(block.items, key = { it.id }) { item ->
                            ClassCard(item, onClick = {
                                item.actionRef?.let { ref ->
                                    if (ref is ActionRef.OpenClass) onClassDetail(
                                        ref.clubId,
                                        ref.classId
                                    )
                                }
                            })
                        }
                    }
                }
            }
        }

        is ManifestBlock.MyRewards -> HomeSection {
            SectionHeader(
                title = block.title,
                subtitle = "Perks from your membership",
            )
            if (block.items.isEmpty()) {
                CarouselEmptyState(
                    message = "No rewards available at the moment.",
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(block.items, key = { it.id }) { RewardCard(it) }
                }
            }
        }

        is ManifestBlock.MyGoals -> HomeSection {
            SectionHeader(
                title = block.title,
                subtitle = "Track your progress",
            )
            if (block.items.isEmpty()) {
                CarouselEmptyState(
                    message = "No active goals yet.",
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(block.items, key = { it.id }) { GoalCard(it) }
                }
            }
        }

        is ManifestBlock.Promotion -> HomeSection {
            Card(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = White),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                border = BorderStroke(1.dp, BorderGray.copy(alpha = 0.6f)),
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.FitnessCenter,
                        contentDescription = null,
                        tint = Red,
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            block.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = Black
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            block.subtitle,
                            style = MaterialTheme.typography.bodySmall,
                            color = MediumGray
                        )
                    }
                }
            }
        }

        is ManifestBlock.Unknown -> {}
    }
}
