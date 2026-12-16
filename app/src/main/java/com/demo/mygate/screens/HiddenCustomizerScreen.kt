package com.demo.mygate.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.demo.mygate.R
import com.demo.mygate.components.SimpleBackTopBar
import com.demo.mygate.models.DemoAppState
import com.demo.mygate.theme.MyGateThemeTokens
import com.demo.mygate.viewmodels.ImageSlot
import com.demo.mygate.viewmodels.MainViewModel

@Composable
fun HiddenCustomizerScreen(
    state: DemoAppState,
    onBack: () -> Unit,
    viewModel: MainViewModel,
) {
    val colors = MyGateThemeTokens.colors

    // Resident & Flat form state
    var residentName by remember(state.residentName) { mutableStateOf(state.residentName) }
    var myGateId by remember(state.myGateId) { mutableStateOf(state.myGateId) }
    var flatNumber by remember(state.flatNumber) { mutableStateOf(state.flatNumber) }
    var residentRole by remember(state.residentRole) { mutableStateOf(state.residentRole) }
    var societyName by remember(state.societyName) { mutableStateOf(state.societyName) }
    var fullAddress by remember(state.fullAddress) { mutableStateOf(state.fullAddress) }
    var planLabel by remember(state.planLabel) { mutableStateOf(state.planLabel) }
    var completionText by remember(state.profileCompletion) {
        mutableStateOf(state.profileCompletion.toString())
    }

    // Bio & Profile form state
    var bio by remember(state.bio) { mutableStateOf(state.bio) }
    var work by remember(state.work) { mutableStateOf(state.work) }
    var hometown by remember(state.hometown) { mutableStateOf(state.hometown) }
    var interestsText by remember(state.interests) {
        mutableStateOf(state.interests.joinToString(", "))
    }

    // Quick-add form states
    var newFamilyName by remember { mutableStateOf("") }
    var newFamilyId by remember { mutableStateOf("") }
    var newFamilyPhone by remember { mutableStateOf("") }

    var newPetName by remember { mutableStateOf("") }
    var newHelperName by remember { mutableStateOf("") }
    var newHelperRole by remember { mutableStateOf("") }

    var statusBanner by remember { mutableStateOf<String?>(null) }

    // Android Photo Pickers (zero storage permissions required)
    val avatarPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.savePickedImage(ImageSlot.AVATAR, uri)
            statusBanner = "Profile photo updated."
        }
    }

    val heroPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.savePickedImage(ImageSlot.HERO_BANNER, uri)
            statusBanner = "Home hero banner updated."
        }
    }

    val wifiPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri ->
        if (uri != null) {
            viewModel.savePickedImage(ImageSlot.WIFI_BANNER, uri)
            statusBanner = "Wi-Fi strip banner updated."
        }
    }

    fun saveAllTextFields() {
        viewModel.updateResidentDetails(
            residentName = residentName,
            myGateId = myGateId,
            flatNumber = flatNumber,
            residentRole = residentRole,
            societyName = societyName,
            fullAddress = fullAddress,
            planLabel = planLabel,
            profileCompletion = completionText.toIntOrNull() ?: state.profileCompletion,
        )
        val parsedInterests = interestsText
            .split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
        viewModel.updateProfileDetails(
            bio = bio,
            work = work,
            hometown = hometown,
            interests = parsedInterests,
        )
        statusBanner = "All text changes saved offline."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.sectionGapBg),
    ) {
        SimpleBackTopBar(
            title = stringResource(R.string.customizer_title),
            onBack = onBack,
            trailingContent = {
                Button(
                    onClick = {
                        saveAllTextFields()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.padding(end = 8.dp),
                ) {
                    Text(text = stringResource(R.string.action_done))
                }
            },
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = stringResource(R.string.customizer_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
            )

            if (!statusBanner.isNullOrBlank()) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = colors.activeGreenBg,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = statusBanner.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = colors.activeGreenText,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }

            // 1. Resident & Flat Section
            CustomizerCard(title = stringResource(R.string.customizer_section_resident)) {
                OutlinedTextField(
                    value = residentName,
                    onValueChange = { residentName = it },
                    label = { Text(stringResource(R.string.customizer_field_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = myGateId,
                    onValueChange = { myGateId = it },
                    label = { Text(stringResource(R.string.customizer_field_id)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = flatNumber,
                    onValueChange = { flatNumber = it },
                    label = { Text(stringResource(R.string.customizer_field_flat)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = residentRole,
                    onValueChange = { residentRole = it },
                    label = { Text(stringResource(R.string.customizer_field_role)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = societyName,
                    onValueChange = { societyName = it },
                    label = { Text(stringResource(R.string.customizer_field_society)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = fullAddress,
                    onValueChange = { fullAddress = it },
                    label = { Text(stringResource(R.string.customizer_field_address)) },
                    minLines = 2,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = planLabel,
                        onValueChange = { planLabel = it },
                        label = { Text(stringResource(R.string.customizer_field_plan)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = completionText,
                        onValueChange = { completionText = it.filter { ch -> ch.isDigit() }.take(3) },
                        label = { Text(stringResource(R.string.customizer_field_completion)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = ::saveAllTextFields,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_save))
                }
            }

            // 2. Bio & Profile Section
            CustomizerCard(title = stringResource(R.string.customizer_section_profile)) {
                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text(stringResource(R.string.customizer_field_bio)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = work,
                    onValueChange = { work = it },
                    label = { Text(stringResource(R.string.customizer_field_work)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = hometown,
                    onValueChange = { hometown = it },
                    label = { Text(stringResource(R.string.customizer_field_hometown)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedTextField(
                    value = interestsText,
                    onValueChange = { interestsText = it },
                    label = { Text(stringResource(R.string.customizer_field_interests)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Button(
                    onClick = ::saveAllTextFields,
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.action_save))
                }
            }

            // 3. Photos & Banners Picker Section
            CustomizerCard(title = stringResource(R.string.customizer_section_media)) {
                OutlinedButton(
                    onClick = {
                        avatarPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.customizer_pick_avatar))
                }
                OutlinedButton(
                    onClick = {
                        heroPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.customizer_pick_hero))
                }
                OutlinedButton(
                    onClick = {
                        wifiPicker.launch(
                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly),
                        )
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(Icons.Outlined.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.customizer_pick_wifi))
                }
                OutlinedButton(
                    onClick = {
                        viewModel.clearCustomPhotos()
                        statusBanner = "Custom photos cleared."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = stringResource(R.string.customizer_clear_photos),
                        color = colors.badgeRed,
                    )
                }
            }

            // 4. Family Members Editor
            CustomizerCard(title = stringResource(R.string.customizer_section_family)) {
                state.familyMembers.forEach { member ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.textPrimary,
                            )
                            Text(
                                text = "#${member.gateId} • ${member.phone}",
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                            )
                        }
                        IconButton(onClick = { viewModel.deleteFamilyMember(member.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = colors.badgeRed,
                            )
                        }
                    }
                    HorizontalDivider(color = colors.border, thickness = 0.6.dp)
                }
                OutlinedTextField(
                    value = newFamilyName,
                    onValueChange = { newFamilyName = it },
                    label = { Text(stringResource(R.string.customizer_field_member_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newFamilyId,
                        onValueChange = { newFamilyId = it },
                        label = { Text(stringResource(R.string.customizer_field_member_id)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = newFamilyPhone,
                        onValueChange = { newFamilyPhone = it },
                        label = { Text(stringResource(R.string.customizer_field_member_phone)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                Button(
                    onClick = {
                        viewModel.addFamilyMember(newFamilyName, newFamilyId, newFamilyPhone)
                        newFamilyName = ""
                        newFamilyId = ""
                        newFamilyPhone = ""
                        statusBanner = "Family member added."
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.toggleDarkTeal),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.customizer_add_family))
                }
            }

            // 5. Pets & Daily Help Editor
            CustomizerCard(title = stringResource(R.string.customizer_section_pets)) {
                state.pets.forEach { pet ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = if (pet.breed.isBlank()) pet.name else "${pet.name} (${pet.breed})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                        IconButton(onClick = { viewModel.deletePet(pet.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = colors.badgeRed,
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = newPetName,
                    onValueChange = { newPetName = it },
                    label = { Text(stringResource(R.string.customizer_field_pet_name)) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                )
                OutlinedButton(
                    onClick = {
                        viewModel.addPet(newPetName, "")
                        newPetName = ""
                        statusBanner = "Pet added."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.customizer_add_pet))
                }
            }

            CustomizerCard(title = stringResource(R.string.customizer_section_helpers)) {
                state.dailyHelpers.forEach { helper ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = "${helper.name} (${helper.role})",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                        )
                        IconButton(onClick = { viewModel.deleteDailyHelper(helper.id) }) {
                            Icon(
                                imageVector = Icons.Outlined.DeleteOutline,
                                contentDescription = stringResource(R.string.action_delete),
                                tint = colors.badgeRed,
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = newHelperName,
                        onValueChange = { newHelperName = it },
                        label = { Text(stringResource(R.string.customizer_field_helper_name)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                    OutlinedTextField(
                        value = newHelperRole,
                        onValueChange = { newHelperRole = it },
                        label = { Text(stringResource(R.string.customizer_field_helper_role)) },
                        singleLine = true,
                        modifier = Modifier.weight(1f),
                    )
                }
                OutlinedButton(
                    onClick = {
                        viewModel.addDailyHelper(newHelperName, newHelperRole)
                        newHelperName = ""
                        newHelperRole = ""
                        statusBanner = "Daily helper added."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(text = stringResource(R.string.customizer_add_helper))
                }
            }

            // 6. Live Demo Tools
            CustomizerCard(title = stringResource(R.string.customizer_section_tools)) {
                Button(
                    onClick = {
                        viewModel.scheduleIncomingVisitorAlert()
                        onBack()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = colors.badgeBlue),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.NotificationsActive,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(text = stringResource(R.string.customizer_simulate_visitor))
                }

                OutlinedButton(
                    onClick = {
                        viewModel.resetAllData()
                        statusBanner = "All demo data reset to defaults."
                    },
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        tint = colors.badgeRed,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = stringResource(R.string.customizer_reset_defaults),
                        color = colors.badgeRed,
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@Composable
private fun CustomizerCard(
    title: String,
    content: @Composable () -> Unit,
) {
    val colors = MyGateThemeTokens.colors
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surfaceCard,
        shadowElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = colors.textPrimary,
            )
            content()
        }
    }
}