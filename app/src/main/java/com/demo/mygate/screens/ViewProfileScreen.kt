package com.demo.mygate.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.Apartment
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.WorkOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.mygate.R
import com.demo.mygate.components.ProfileAvatar
import com.demo.mygate.components.SectionGapDivider
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.components.SimpleBackTopBar
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.theme.MyGateThemeTokens

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ViewProfileScreen(
    state: DemoAppState,
    onBack: () -> Unit,
    onToggleCalling: (Boolean) -> Unit,
    onUpdateProfileDetails: (bio: String, work: String, hometown: String, interests: List<String>) -> Unit,
    onOpenHiddenCustomizer: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    var showEditSheet by remember { mutableStateOf(false) }

    var bioInput by remember(state.bio) { mutableStateOf(state.bio) }
    var workInput by remember(state.work) { mutableStateOf(state.work) }
    var hometownInput by remember(state.hometown) { mutableStateOf(state.hometown) }
    var interestsInput by remember(state.interests) { mutableStateOf(state.interests.joinToString(", ")) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceCard),
    ) {
        SimpleBackTopBar(
            title = "",
            onBack = onBack,
            trailingContent = {
                IconButton(onClick = { showEditSheet = true }) {
                    Icon(
                        imageVector = Icons.Outlined.Edit,
                        contentDescription = stringResource(R.string.profile_cd_edit_profile),
                        tint = colors.textPrimary,
                    )
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
        ) {
            // Cover gradient banner + overlapping profile photo
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .height(198.dp),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(colors.profileCoverStart, colors.profileCoverEnd),
                            ),
                        ),
                ) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.92f))
                            .clickable(onClick = onOpenHiddenCustomizer),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddAPhoto,
                            contentDescription = stringResource(R.string.profile_cd_cover_camera),
                            tint = Color(0xFF111827),
                            modifier = Modifier.size(18.dp),
                        )
                    }
                }

                // Overlapping avatar on bottom-left
                ProfileAvatar(
                    photoUri = state.avatarUri,
                    name = state.residentName,
                    size = 90.dp,
                    borderColor = colors.surfaceCard,
                    borderWidth = 4.dp,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 12.dp),
                )

                // Enable calling switch on bottom-right
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(bottom = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.profile_enable_calling),
                        style = MaterialTheme.typography.titleSmall,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Switch(
                        checked = state.callingEnabled,
                        onCheckedChange = onToggleCalling,
                        colors = SwitchDefaults.colors(
                            checkedTrackColor = colors.toggleDarkTeal,
                            checkedThumbColor = Color.White,
                            uncheckedTrackColor = colors.idPillGrey,
                            uncheckedThumbColor = Color.White,
                        ),
                    )
                }
            }

            // Resident identity & flat role
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable { showEditSheet = true },
                ) {
                    Text(
                        text = state.residentName,
                        style = MaterialTheme.typography.headlineSmall,
                        color = colors.textPrimary,
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(22.dp),
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Outlined.Apartment,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.profileFlatTag,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Icon(
                        imageVector = Icons.Outlined.Home,
                        contentDescription = null,
                        tint = colors.textSecondary,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = state.residentRole,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                    )
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Bio section
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.profile_bio),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Medium,
                        color = colors.textPrimary,
                    )
                    IconButton(onClick = { showEditSheet = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Edit,
                            contentDescription = stringResource(R.string.cd_edit),
                            tint = colors.textPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }

                Text(
                    text = state.bio.ifBlank { "Add a short bio about yourself" },
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textPrimary,
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Work row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEditSheet = true }
                        .padding(vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WorkOutline,
                        contentDescription = null,
                        tint = colors.badgeBlue.copy(alpha = 0.75f),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.work.ifBlank { stringResource(R.string.profile_add_work) },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (state.work.isBlank()) colors.textSecondary else colors.textPrimary,
                    )
                }

                // Hometown row
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { showEditSheet = true }
                        .padding(vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = null,
                        tint = colors.badgeBlue.copy(alpha = 0.75f),
                        modifier = Modifier.size(20.dp),
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(
                        text = state.hometown.ifBlank { stringResource(R.string.profile_add_hometown) },
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (state.hometown.isBlank()) colors.textSecondary else colors.textPrimary,
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            SectionGapDivider()

            // Interests Section
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
            ) {
                Text(
                    text = stringResource(R.string.profile_interests),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                )

                Spacer(modifier = Modifier.height(12.dp))

                if (state.interests.isNotEmpty()) {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        state.interests.forEach { interest ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(colors.entryTileTint)
                                    .padding(horizontal = 14.dp, vertical = 7.dp),
                            ) {
                                Text(
                                    text = interest,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(22.dp))
                        .border(1.dp, colors.textPrimary, RoundedCornerShape(22.dp))
                        .clickable { showEditSheet = true }
                        .padding(horizontal = 18.dp, vertical = 10.dp),
                ) {
                    Text(
                        text = stringResource(R.string.profile_add_interests),
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary,
                    )
                }
            }
        }
    }

    if (showEditSheet) {
        ModalBottomSheet(
            onDismissRequest = { showEditSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                SheetHeaderRow(
                    title = "Edit Profile Details",
                    subtitle = "Updates save offline immediately.",
                )
                OutlinedTextField(
                    value = bioInput,
                    onValueChange = { bioInput = it },
                    label = { Text(stringResource(R.string.customizer_field_bio)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = workInput,
                    onValueChange = { workInput = it },
                    label = { Text(stringResource(R.string.customizer_field_work)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = hometownInput,
                    onValueChange = { hometownInput = it },
                    label = { Text(stringResource(R.string.customizer_field_hometown)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = interestsInput,
                    onValueChange = { interestsInput = it },
                    label = { Text(stringResource(R.string.customizer_field_interests)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = {
                        val parsedInterests = interestsInput
                            .split(",")
                            .map { it.trim() }
                            .filter { it.isNotEmpty() }
                        onUpdateProfileDetails(bioInput, workInput, hometownInput, parsedInterests)
                        showEditSheet = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_save))
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}