package com.demo.mygate.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Call
import androidx.compose.material.icons.outlined.CleaningServices
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.NearMe
import androidx.compose.material.icons.outlined.Pets
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.demo.mygate.R
import com.demo.mygate.components.ProfileAvatar
import com.demo.mygate.components.SheetHeaderRow
import com.demo.mygate.components.SimpleBackTopBar
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.models.FamilyMember
import com.demo.mygate.theme.MyGateThemeTokens

private enum class HouseholdAddSheet {
    NONE,
    FAMILY,
    PET,
    HELPER,
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HouseholdScreen(
    state: DemoAppState,
    onBack: () -> Unit,
    onAddFamily: (name: String, gateId: String, phone: String) -> Unit,
    onAddPet: (name: String, breed: String) -> Unit,
    onAddHelper: (name: String, role: String) -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val context = LocalContext.current
    var addSheet by remember { mutableStateOf(HouseholdAddSheet.NONE) }

    var inputPrimary by remember { mutableStateOf("") }
    var inputSecondary by remember { mutableStateOf("") }
    var inputThird by remember { mutableStateOf("") }

    val shareSubject = stringResource(R.string.settings_share_address_subject)

    fun shareAddress() {
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_SUBJECT, shareSubject)
            putExtra(Intent.EXTRA_TEXT, state.fullAddress)
        }
        context.startActivity(Intent.createChooser(intent, shareSubject))
    }

    fun dialNumber(phone: String) {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$phone"))
        context.startActivity(intent)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.surfaceCard),
    ) {
        SimpleBackTopBar(
            title = stringResource(R.string.household_title),
            onBack = onBack,
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 28.dp),
        ) {
            // Resident (Me) Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = colors.surfaceCard,
                shadowElevation = 4.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        ProfileAvatar(
                            photoUri = state.avatarUri,
                            name = state.residentName,
                            size = 64.dp,
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = stringResource(R.string.household_me_format, state.residentName),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Medium,
                                color = colors.textPrimary,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(colors.idPillBlue)
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                            ) {
                                Text(
                                    text = stringResource(R.string.household_id_tag, state.compactGateId()),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = colors.textPrimary,
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = colors.border, thickness = 0.7.dp)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = ::shareAddress)
                            .padding(horizontal = 16.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.NearMe,
                            contentDescription = stringResource(R.string.cd_share),
                            tint = colors.textSecondary,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = stringResource(R.string.household_share_my_address),
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                    }
                }
            }

            // My Family Section
            HouseholdSectionHeader(
                title = stringResource(R.string.household_my_family),
                onAddClick = {
                    inputPrimary = ""
                    inputSecondary = ""
                    inputThird = ""
                    addSheet = HouseholdAddSheet.FAMILY
                },
            )

            if (state.familyMembers.isEmpty()) {
                Text(
                    text = stringResource(R.string.household_empty_family),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                )
            } else {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    items(state.familyMembers, key = { it.id }) { member ->
                        FamilyMemberCard(
                            member = member,
                            onCall = { dialNumber(member.phone) },
                        )
                    }

                    // Dashed trailing + circle matching screenshot
                    item {
                        val dashColor = colors.textPrimary
                        Box(
                            modifier = Modifier
                                .padding(horizontal = 14.dp)
                                .size(66.dp)
                                .clip(CircleShape)
                                .drawBehind {
                                    drawCircle(
                                        color = dashColor,
                                        style = Stroke(
                                            width = 1.6.dp.toPx(),
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 10f), 0f),
                                        ),
                                    )
                                }
                                .clickable {
                                    inputPrimary = ""
                                    inputSecondary = ""
                                    inputThird = ""
                                    addSheet = HouseholdAddSheet.FAMILY
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Add,
                                contentDescription = stringResource(R.string.cd_add),
                                tint = colors.textPrimary,
                                modifier = Modifier.size(28.dp),
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // My Pets Section
            HouseholdSectionHeader(
                title = stringResource(R.string.household_my_pets),
                onAddClick = {
                    inputPrimary = ""
                    inputSecondary = ""
                    addSheet = HouseholdAddSheet.PET
                },
            )

            if (state.pets.isEmpty()) {
                EmptyAddRowCard(
                    icon = Icons.Outlined.Pets,
                    buttonLabel = stringResource(R.string.household_add_pet),
                    promptText = stringResource(R.string.household_pets_prompt),
                    onClick = {
                        inputPrimary = ""
                        inputSecondary = ""
                        addSheet = HouseholdAddSheet.PET
                    },
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.pets.forEach { pet ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.sectionGapBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Pets,
                                    contentDescription = null,
                                    tint = colors.textPrimary,
                                    modifier = Modifier.size(22.dp),
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = pet.name,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary,
                                    )
                                    if (pet.breed.isNotBlank()) {
                                        Text(
                                            text = pet.breed,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // My Daily help Section
            HouseholdSectionHeader(
                title = stringResource(R.string.household_my_daily_help),
                onAddClick = {
                    inputPrimary = ""
                    inputSecondary = ""
                    addSheet = HouseholdAddSheet.HELPER
                },
            )

            if (state.dailyHelpers.isEmpty()) {
                EmptyAddRowCard(
                    icon = Icons.Outlined.CleaningServices,
                    buttonLabel = stringResource(R.string.household_add_helper),
                    promptText = stringResource(R.string.household_daily_help_prompt),
                    onClick = {
                        inputPrimary = ""
                        inputSecondary = ""
                        addSheet = HouseholdAddSheet.HELPER
                    },
                )
            } else {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.dailyHelpers.forEach { helper ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.sectionGapBg,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Outlined.CleaningServices,
                                        contentDescription = null,
                                        tint = colors.badgeBlue,
                                        modifier = Modifier.size(22.dp),
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = helper.name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = colors.textPrimary,
                                        )
                                        Text(
                                            text = "${helper.role} • ${helper.timings}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary,
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(colors.activeGreenBg)
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                ) {
                                    Text(
                                        text = if (helper.insideSociety) "Inside" else "Outside",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.activeGreenText,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (addSheet != HouseholdAddSheet.NONE) {
        ModalBottomSheet(
            onDismissRequest = { addSheet = HouseholdAddSheet.NONE },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.surfaceCard,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                when (addSheet) {
                    HouseholdAddSheet.FAMILY -> {
                        SheetHeaderRow(title = stringResource(R.string.customizer_add_family))
                        OutlinedTextField(
                            value = inputPrimary,
                            onValueChange = { inputPrimary = it },
                            label = { Text(stringResource(R.string.customizer_field_member_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = inputSecondary,
                            onValueChange = { inputSecondary = it },
                            label = { Text(stringResource(R.string.customizer_field_member_id)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = inputThird,
                            onValueChange = { inputThird = it },
                            label = { Text(stringResource(R.string.customizer_field_member_phone)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddFamily(inputPrimary, inputSecondary, inputThird)
                                addSheet = HouseholdAddSheet.NONE
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_save))
                        }
                    }

                    HouseholdAddSheet.PET -> {
                        SheetHeaderRow(title = stringResource(R.string.customizer_add_pet))
                        OutlinedTextField(
                            value = inputPrimary,
                            onValueChange = { inputPrimary = it },
                            label = { Text(stringResource(R.string.customizer_field_pet_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = inputSecondary,
                            onValueChange = { inputSecondary = it },
                            label = { Text("Breed / Type (optional)") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddPet(inputPrimary, inputSecondary)
                                addSheet = HouseholdAddSheet.NONE
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_save))
                        }
                    }

                    HouseholdAddSheet.HELPER -> {
                        SheetHeaderRow(title = stringResource(R.string.customizer_add_helper))
                        OutlinedTextField(
                            value = inputPrimary,
                            onValueChange = { inputPrimary = it },
                            label = { Text(stringResource(R.string.customizer_field_helper_name)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        OutlinedTextField(
                            value = inputSecondary,
                            onValueChange = { inputSecondary = it },
                            label = { Text(stringResource(R.string.customizer_field_helper_role)) },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Button(
                            onClick = {
                                onAddHelper(inputPrimary, inputSecondary)
                                addSheet = HouseholdAddSheet.NONE
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(text = stringResource(R.string.action_save))
                        }
                    }

                    HouseholdAddSheet.NONE -> Unit
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun HouseholdSectionHeader(
    title: String,
    onAddClick: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            color = colors.textPrimary,
        )
        Text(
            text = stringResource(R.string.action_add),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
            color = colors.textPrimary,
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .clickable(onClick = onAddClick)
                .padding(horizontal = 6.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun FamilyMemberCard(
    member: FamilyMember,
    onCall: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = colors.surfaceCard,
        shadowElevation = 2.dp,
        modifier = Modifier.width(156.dp),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            if (!member.photoUri.isNullOrBlank()) {
                ProfileAvatar(
                    photoUri = member.photoUri,
                    name = member.name,
                    size = 64.dp,
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(colors.noticeBeige),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Groups,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = member.name,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium,
                color = colors.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(horizontal = 10.dp),
            )

            Spacer(modifier = Modifier.height(8.dp))

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(colors.idPillBlue)
                    .padding(horizontal = 10.dp, vertical = 4.dp),
            ) {
                Text(
                    text = stringResource(R.string.household_id_tag, member.gateId),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                    color = colors.textPrimary,
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = colors.border, thickness = 0.7.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onCall)
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Outlined.Call,
                    contentDescription = stringResource(R.string.cd_call),
                    tint = colors.callGreen,
                    modifier = Modifier.size(22.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyAddRowCard(
    icon: ImageVector,
    buttonLabel: String,
    promptText: String,
    onClick: () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    val dashColor = colors.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = colors.surfaceCard,
            shadowElevation = 2.dp,
            modifier = Modifier
                .width(154.dp)
                .clickable(onClick = onClick),
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Spacer(modifier = Modifier.height(18.dp))
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .drawBehind {
                            drawCircle(
                                color = dashColor,
                                style = Stroke(
                                    width = 1.4.dp.toPx(),
                                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f),
                                ),
                            )
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(30.dp),
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = colors.border, thickness = 0.7.dp)
                Text(
                    text = buttonLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(vertical = 12.dp),
                )
            }
        }

        Spacer(modifier = Modifier.width(16.dp))

        Text(
            text = promptText,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.textSecondary,
            modifier = Modifier.weight(1f),
        )
    }
}
// END OF FILE