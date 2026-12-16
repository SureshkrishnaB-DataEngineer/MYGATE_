package com.demo.mygate.models

import kotlinx.serialization.Serializable

@Serializable
data class FamilyMember(
    val id: String,
    val name: String,
    val gateId: String,
    val phone: String = "+91 98400 00000",
    val photoUri: String? = null,
)

@Serializable
data class PetItem(
    val id: String,
    val name: String,
    val breed: String = "",
)

@Serializable
data class DailyHelper(
    val id: String,
    val name: String,
    val role: String,
    val timings: String = "8:00 AM - 10:00 AM",
    val insideSociety: Boolean = false,
)

@Serializable
data class FlatItem(
    val id: String,
    val flatNumber: String,
    val societyName: String,
    val isActive: Boolean = true,
)

@Serializable
data class EntryUpdate(
    val id: String,
    val visitorName: String,
    val category: String,
    val timeLabel: String,
    val status: String,
    val passcode: String = "",
)

@Serializable
data class DemoAppState(
    val residentName: String = "Sureshkrishna",
    val myGateId: String = "286605",
    val flatNumber: String = "H H1901",
    val profileFlatTag: String = "H-H1901",
    val residentRole: String = "Tenant",
    val societyName: String = "Urbanrise Revolution One",
    val fullAddress: String = "19th Floor, H H1901, Urbanrise Revolution One, OMR Main Road Padur, Village, Chennai, Chennai-603103",
    val planLabel: String = "Ad-Supported",
    val profileCompletion: Int = 33,
    val callingEnabled: Boolean = true,
    val bio: String = "IT Professional",
    val work: String = "",
    val hometown: String = "",
    val interests: List<String> = emptyList(),
    val avatarUri: String? = null,
    val heroBannerUri: String? = null,
    val wifiBannerUri: String? = null,
    val darkMode: Boolean = false,
    val notificationsEnabled: Boolean = true,
    val visitorAlertsEnabled: Boolean = true,
    val communityUpdatesEnabled: Boolean = true,
    val familyMembers: List<FamilyMember> = defaultFamilyMembers(),
    val pets: List<PetItem> = emptyList(),
    val dailyHelpers: List<DailyHelper> = emptyList(),
    val extraFlats: List<FlatItem> = emptyList(),
    val entryUpdates: List<EntryUpdate> = emptyList(),
) {
    fun formattedGateIdWithSpace(): String {
        val clean = myGateId.replace(" ", "")
        return if (clean.length == 6) {
            "${clean.substring(0, 3)} ${clean.substring(3)}"
        } else {
            clean
        }
    }

    fun compactGateId(): String = myGateId.replace(" ", "")
}

fun defaultFamilyMembers(): List<FamilyMember> = listOf(
    FamilyMember(
        id = "fam_1",
        name = "Pandi Anbu",
        gateId = "252074",
        phone = "+91 98401 11223",
    ),
    FamilyMember(
        id = "fam_2",
        name = "Yogasathyandrun",
        gateId = "201204",
        phone = "+91 98402 44556",
    ),
    FamilyMember(
        id = "fam_3",
        name = "Darun N",
        gateId = "309939",
        phone = "+91 98403 77889",
    ),
)

fun defaultDemoState(): DemoAppState = DemoAppState()

data class SecondaryCardItem(
    val title: String,
    val subtitle: String,
    val badge: String,
    val priceOrMeta: String,
)