package com.example.data

import com.example.R
import com.example.model.ChatMessage
import com.example.model.ChatThread
import com.example.model.FacilityIconType
import com.example.model.GameInvite
import com.example.model.OpenMatchItem
import com.example.model.SportCategory
import com.example.model.StableList
import com.example.model.TimeSlotOption
import com.example.model.TurfFacility
import com.example.model.TurfStation
import com.example.model.UpcomingGame
import com.example.model.stableListOf

object TurfRepository {

    val availableLocations: StableList<String> = stableListOf(
        "Tambaram, Chennai",
        "Chromepet, Chennai",
        "Velachery, Chennai",
        "Adyar, Chennai",
        "Anna Nagar, Chennai"
    )

    val slotOptions: StableList<TimeSlotOption> = stableListOf(
        TimeSlotOption(id = "slot_04_06", displayLabel = "04:00-06:00", passTimeLabel = "16:00-18:00"),
        TimeSlotOption(id = "slot_06_08", displayLabel = "06:00-08:00", passTimeLabel = "18:00-20:00"),
        TimeSlotOption(id = "slot_08_10", displayLabel = "08:00-10:00", passTimeLabel = "20:00-22:00"),
        TimeSlotOption(id = "slot_10_12", displayLabel = "10:00-12:00", passTimeLabel = "22:00-00:00")
    )

    val peopleCountOptions: StableList<Int> = stableListOf(2, 4, 6, 8, 10, 12, 14, 16, 18, 20)

    val initialUpcomingGame = UpcomingGame(
        id = "game_sat_21",
        dayOfWeek = "SAT",
        dayNumber = "21",
        month = "NOV",
        sportTitle = "Football · 5-a-side",
        venueSubtitle = "SwiftPlay Sports Hub · Turf 2",
        timeRange = "7:00 – 8:00 PM",
        extraPlayersCount = 7,
        ticketCode = "#AT-49281",
        playerCount = 16,
        totalPaid = 1200,
        locationLabel = "Tambaram, Chennai",
        latitude = 12.9249,
        longitude = 80.1000,
        thumbnailRes = R.drawable.img_turf_apex
    )

    val initialOpenMatches: StableList<OpenMatchItem> = stableListOf(
        OpenMatchItem(
            id = "match_1",
            title = "5-a-side Friendly Knockabout",
            turfName = "Apex Arena Tambaram",
            timeSlot = "Today · 7:30 PM",
            spotsLeft = 2,
            hostName = "Karthik R.",
            lastChatMessage = "Need 2 defenders/keepers, bibs ready!"
        ),
        OpenMatchItem(
            id = "match_2",
            title = "Box Cricket Night League",
            turfName = "GreenField Turf Hub",
            timeSlot = "Tomorrow · 8:00 PM",
            spotsLeft = 3,
            hostName = "Vikram S.",
            lastChatMessage = "Tennis ball + floodlights booked for 2 hrs."
        ),
        OpenMatchItem(
            id = "match_3",
            title = "Sunday Morning 7v7",
            turfName = "Grand Slam Multi-Turf",
            timeSlot = "Sun · 6:30 AM",
            spotsLeft = 4,
            hostName = "Arjun M.",
            lastChatMessage = "Water & cones arranged on Pitch A."
        )
    )

    val initialChatThreads: StableList<ChatThread> = stableListOf(
        ChatThread(
            id = "chat_adrian",
            name = "Adrian Cole",
            avatarRes = R.drawable.img_friend_1,
            isOnline = true,
            unreadCount = 2,
            lastMessagePreview = "Wanna go for basketball?",
            timestamp = "Just Now",
            isReadByAll = false,
            messages = stableListOf(
                ChatMessage("m1", "Adrian Cole", "Hey Ajith! Court 2 at Tiki Taka is free tonight.", "18:40", isFromMe = false),
                ChatMessage("m2", "You", "Nice! What time are you thinking?", "18:42", isFromMe = true),
                ChatMessage("m3", "Adrian Cole", "Wanna go for basketball?", "18:44", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_gang",
            name = "The Football Gang",
            avatarRes = R.drawable.img_friend_2,
            isOnline = true,
            unreadCount = 10,
            lastMessagePreview = "Location is far, can we find another?",
            timestamp = "16:32",
            isReadByAll = false,
            messages = stableListOf(
                ChatMessage("g1", "Karthik", "Saturday 5-a-side is locked in!", "16:15", isFromMe = false),
                ChatMessage("g2", "Vikram", "Which turf are we booking?", "16:20", isFromMe = false),
                ChatMessage("g3", "Rohan", "Location is far, can we find another?", "16:32", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_mira",
            name = "Mira Lane",
            avatarRes = R.drawable.img_friend_3,
            isOnline = false,
            unreadCount = 0,
            lastMessagePreview = "Thanks! Let me know what you think.",
            timestamp = "12:25",
            isReadByAll = true,
            messages = stableListOf(
                ChatMessage("ml1", "Mira Lane", "Shared the HotFut Perungudi slot rates with you.", "12:20", isFromMe = false),
                ChatMessage("ml2", "Mira Lane", "Thanks! Let me know what you think.", "12:25", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_rowan",
            name = "Rowan Hale",
            avatarRes = R.drawable.img_friend_4,
            isOnline = true,
            unreadCount = 5,
            lastMessagePreview = "I've sent the details. Check when free.",
            timestamp = "09:32",
            isReadByAll = false,
            messages = stableListOf(
                ChatMessage("rh1", "Rowan Hale", "Booked floodlight pitch for Friday night.", "09:30", isFromMe = false),
                ChatMessage("rh2", "Rowan Hale", "I've sent the details. Check when free.", "09:32", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_ezra",
            name = "Ezra Knox",
            avatarRes = R.drawable.img_friend_5,
            isOnline = false,
            unreadCount = 0,
            lastMessagePreview = "KickOff Chromepet Arena is final",
            timestamp = "Yesterday",
            isReadByAll = true,
            messages = stableListOf(
                ChatMessage("ek1", "You", "Are we playing at Tambaram or Chromepet?", "Yesterday", isFromMe = true),
                ChatMessage("ek2", "Ezra Knox", "KickOff Chromepet Arena is final", "Yesterday", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_kai",
            name = "Kai Mercer",
            avatarRes = R.drawable.img_friend_6,
            isOnline = true,
            unreadCount = 3,
            lastMessagePreview = "What's the turf area?",
            timestamp = "02/12/25",
            isReadByAll = false,
            messages = stableListOf(
                ChatMessage("km1", "Kai Mercer", "Hey, joining the 7v7 match!", "02/12/25", isFromMe = false),
                ChatMessage("km2", "Kai Mercer", "What's the turf area?", "02/12/25", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_soren",
            name = "Soren Vale",
            avatarRes = R.drawable.img_friend_7,
            isOnline = false,
            unreadCount = 0,
            lastMessagePreview = "Got it, I'll update soon.",
            timestamp = "02/12/25",
            isReadByAll = true,
            messages = stableListOf(
                ChatMessage("sv1", "You", "Bring extra bibs if you can!", "02/12/25", isFromMe = true),
                ChatMessage("sv2", "Soren Vale", "Got it, I'll update soon.", "02/12/25", isFromMe = false)
            )
        ),
        ChatThread(
            id = "chat_eric",
            name = "Eric Quinn",
            avatarRes = R.drawable.img_friend_8,
            isOnline = false,
            unreadCount = 0,
            lastMessagePreview = "Are you coming for training?",
            timestamp = "02/12/25",
            isReadByAll = true,
            messages = stableListOf(
                ChatMessage("eq1", "Eric Quinn", "Morning drills start at 6:30 AM.", "02/12/25", isFromMe = false),
                ChatMessage("eq2", "Eric Quinn", "Are you coming for training?", "02/12/25", isFromMe = false)
            )
        )
    )

    val initialGameInvites: StableList<GameInvite> = stableListOf(
        GameInvite(
            id = "inv_1",
            inviterName = "Adrian Cole",
            inviterAvatarRes = R.drawable.img_friend_1,
            sport = SportCategory.FOOTBALL,
            turfName = "Tiki Taka · T. Nagar",
            dateLabel = "Fri, 18 DEC",
            timeSlot = "18:00 – 20:00",
            spotsInfo = "2 spots left • 10/12 joined"
        ),
        GameInvite(
            id = "inv_2",
            inviterName = "Mira Lane",
            inviterAvatarRes = R.drawable.img_friend_3,
            sport = SportCategory.CRICKET,
            turfName = "HotFut · Perungudi OMR",
            dateLabel = "Sat, 19 DEC",
            timeSlot = "20:00 – 22:00",
            spotsInfo = "3 spots left • Box Cricket"
        ),
        GameInvite(
            id = "inv_3",
            inviterName = "Rowan Hale",
            inviterAvatarRes = R.drawable.img_friend_4,
            sport = SportCategory.BADMINTON,
            turfName = "Offside Arena · Anna Nagar",
            dateLabel = "Sun, 20 DEC",
            timeSlot = "07:00 – 09:00",
            spotsInfo = "1 spot left • Doubles"
        ),
        GameInvite(
            id = "inv_4",
            inviterName = "Ezra Knox",
            inviterAvatarRes = R.drawable.img_friend_5,
            sport = SportCategory.FOOTBALL,
            turfName = "KickOff / Turff 11 · Chromepet",
            dateLabel = "Mon, 21 DEC",
            timeSlot = "19:00 – 21:00",
            spotsInfo = "4 spots left • 7v7 Floodlit"
        ),
        GameInvite(
            id = "inv_5",
            inviterName = "Kai Mercer",
            inviterAvatarRes = R.drawable.img_friend_6,
            sport = SportCategory.CRICKET,
            turfName = "Backyard Arena · Velachery",
            dateLabel = "Tue, 22 DEC",
            timeSlot = "18:00 – 20:00",
            spotsInfo = "2 spots left • Night Turf"
        )
    )

    val turfStations: StableList<TurfStation> = stableListOf(
        TurfStation(
            id = "apex_arena",
            name = "Apex Arena Tambaram",
            detailTitle = "Apex Arena & Ground",
            area = "Tambaram West, Chennai",
            city = "Tambaram, Chennai",
            detailLocation = "Tambaram West, Chennai",
            pricePerHour = 800,
            rating = 4.7,
            distanceKm = 1.2,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 6 AM – 11 PM",
            bookedCountLabel = "850+ People",
            thumbnailRes = R.drawable.img_turf_apex,
            heroImageRes = R.drawable.img_turf_apex,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET, SportCategory.BADMINTON),
            isNearYou = true,
            isPopular = false,
            isMapFeatured = false,
            latitude = 12.9249,
            longitude = 80.1000,
            mapXFraction = 0.28f,
            mapYFraction = 0.42f,
            facilities = stableListOf(
                TurfFacility("90x55ft", FacilityIconType.DIMENSIONS),
                TurfFacility("FIFA Pro Turf", FacilityIconType.TURF_SURFACE),
                TurfFacility("16 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 8 slots", FacilityIconType.PARKING),
                TurfFacility("16ft Side Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("LED Floodlights", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "greenfield_hub",
            name = "GreenField Turf Hub",
            detailTitle = "Greenfield Hub",
            area = "East Tambaram, Chennai",
            city = "Tambaram, Chennai",
            detailLocation = "Tambaram, Chennai",
            pricePerHour = 1200,
            rating = 4.8,
            distanceKm = 0.8,
            minHours = 1,
            maxHours = 4,
            openHours = "Open 5 AM – 11:30 PM",
            bookedCountLabel = "1k+ People",
            thumbnailRes = R.drawable.img_turf_greenfield,
            heroImageRes = R.drawable.img_turf_greenfield_hero,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET, SportCategory.TENNIS, SportCategory.BASKETBALL),
            isNearYou = true,
            isPopular = false,
            isMapFeatured = false,
            latitude = 12.9278,
            longitude = 80.1188,
            mapXFraction = 0.62f,
            mapYFraction = 0.34f,
            facilities = stableListOf(
                TurfFacility("100x65ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Synthetic Grass", FacilityIconType.TURF_SURFACE),
                TurfFacility("25 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 12 slots", FacilityIconType.PARKING),
                TurfFacility("18ft Boundary Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("LED Floodlights", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "velocity_park",
            name = "Velocity Sports Park",
            detailTitle = "Velocity Sports Park",
            area = "Selaiyur, Tambaram",
            city = "Tambaram, Chennai",
            detailLocation = "Selaiyur, Tambaram",
            pricePerHour = 650,
            rating = 4.6,
            distanceKm = 1.9,
            minHours = 1,
            maxHours = 2,
            openHours = "Open 6 AM – 10 PM",
            bookedCountLabel = "620+ People",
            thumbnailRes = R.drawable.img_turf_velocity,
            heroImageRes = R.drawable.img_turf_velocity,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.BASKETBALL, SportCategory.SWIMMING, SportCategory.BADMINTON),
            isNearYou = true,
            isPopular = false,
            isMapFeatured = false,
            latitude = 12.9122,
            longitude = 80.1432,
            mapXFraction = 0.74f,
            mapYFraction = 0.66f,
            facilities = stableListOf(
                TurfFacility("85x50ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Hybrid Grass", FacilityIconType.TURF_SURFACE),
                TurfFacility("14 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 10 slots", FacilityIconType.PARKING),
                TurfFacility("15ft Mesh Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("Halogen Lights", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "grand_slam",
            name = "Grand Slam Multi-Turf",
            detailTitle = "Grand Slam Multi-Turf",
            area = "Chromepet, Chennai",
            city = "Chromepet, Chennai",
            detailLocation = "Chromepet, Chennai",
            pricePerHour = 950,
            rating = 4.9,
            distanceKm = 2.4,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 6 AM – 11 PM",
            bookedCountLabel = "1.4k+ People",
            thumbnailRes = R.drawable.img_turf_grandslam,
            heroImageRes = R.drawable.img_turf_grandslam,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET, SportCategory.TENNIS, SportCategory.SWIMMING),
            isNearYou = false,
            isPopular = true,
            isMapFeatured = false,
            latitude = 12.9516,
            longitude = 80.1462,
            mapXFraction = 0.44f,
            mapYFraction = 0.22f,
            facilities = stableListOf(
                TurfFacility("110x70ft", FacilityIconType.DIMENSIONS),
                TurfFacility("FIFA Quality Pro", FacilityIconType.TURF_SURFACE),
                TurfFacility("22 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 20 slots", FacilityIconType.PARKING),
                TurfFacility("20ft Roof Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("Stadium LEDs", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "kicks_sticks",
            name = "Kicks & Sticks Arena",
            detailTitle = "Kicks & Sticks Arena",
            area = "Pallavaram, Chennai",
            city = "Tambaram, Chennai",
            detailLocation = "Pallavaram, Chennai",
            pricePerHour = 1100,
            rating = 4.7,
            distanceKm = 3.1,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 5:30 AM – 11 PM",
            bookedCountLabel = "940+ People",
            thumbnailRes = R.drawable.img_turf_kicks,
            heroImageRes = R.drawable.img_turf_kicks,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.BASKETBALL, SportCategory.BADMINTON, SportCategory.TENNIS),
            isNearYou = false,
            isPopular = true,
            isMapFeatured = false,
            latitude = 12.9675,
            longitude = 80.1491,
            mapXFraction = 0.22f,
            mapYFraction = 0.72f,
            facilities = stableListOf(
                TurfFacility("95x60ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Shock-Pad Turf", FacilityIconType.TURF_SURFACE),
                TurfFacility("18 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 15 slots", FacilityIconType.PARKING),
                TurfFacility("18ft Safety Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("Glare-Free LEDs", FacilityIconType.FLOODLIGHTS)
            )
        ),
        // 5 Real-World Chennai Turfs for OpenStreetMap Explore Screen
        TurfStation(
            id = "tiki_taka",
            name = "Tiki Taka",
            detailTitle = "Tiki Taka Turf",
            area = "T. Nagar / Nungambakkam",
            city = "Chennai",
            detailLocation = "Nungambakkam, Chennai",
            pricePerHour = 1200,
            rating = 4.8,
            distanceKm = 3.6,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 6 AM – 11:30 PM",
            bookedCountLabel = "2.1k+ People",
            thumbnailRes = R.drawable.img_turf_apex,
            heroImageRes = R.drawable.img_turf_greenfield_hero,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET),
            isNearYou = false,
            isPopular = true,
            isMapFeatured = true,
            latitude = 13.0569,
            longitude = 80.2425,
            mapXFraction = 0.50f,
            mapYFraction = 0.35f,
            facilities = stableListOf(
                TurfFacility("105x65ft", FacilityIconType.DIMENSIONS),
                TurfFacility("FIFA Pro Grass", FacilityIconType.TURF_SURFACE),
                TurfFacility("18 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 14 slots", FacilityIconType.PARKING),
                TurfFacility("18ft Side Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("LED Floodlights", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "hotfut_omr",
            name = "HotFut",
            detailTitle = "HotFut Perungudi",
            area = "Perungudi / OMR",
            city = "Chennai",
            detailLocation = "Perungudi, OMR, Chennai",
            pricePerHour = 1400,
            rating = 4.9,
            distanceKm = 5.2,
            minHours = 1,
            maxHours = 4,
            openHours = "Open 5:30 AM – 12 AM",
            bookedCountLabel = "3k+ People",
            thumbnailRes = R.drawable.img_turf_grandslam,
            heroImageRes = R.drawable.img_turf_grandslam,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET, SportCategory.BADMINTON),
            isNearYou = false,
            isPopular = true,
            isMapFeatured = true,
            latitude = 12.9654,
            longitude = 80.2461,
            mapXFraction = 0.65f,
            mapYFraction = 0.60f,
            facilities = stableListOf(
                TurfFacility("115x70ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Rooftop Pro Turf", FacilityIconType.TURF_SURFACE),
                TurfFacility("22 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 25 slots", FacilityIconType.PARKING),
                TurfFacility("20ft Boundary Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("Stadium LEDs", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "offside_arena",
            name = "Offside Arena",
            detailTitle = "Offside Arena",
            area = "Anna Nagar, Chennai",
            city = "Chennai",
            detailLocation = "Anna Nagar, Chennai",
            pricePerHour = 1100,
            rating = 4.7,
            distanceKm = 6.4,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 6 AM – 11 PM",
            bookedCountLabel = "1.3k+ People",
            thumbnailRes = R.drawable.img_turf_greenfield,
            heroImageRes = R.drawable.img_turf_greenfield_hero,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.BADMINTON),
            isNearYou = false,
            isPopular = false,
            isMapFeatured = true,
            latitude = 13.0850,
            longitude = 80.2101,
            mapXFraction = 0.35f,
            mapYFraction = 0.20f,
            facilities = stableListOf(
                TurfFacility("95x60ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Synthetic Grass", FacilityIconType.TURF_SURFACE),
                TurfFacility("16 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 10 slots", FacilityIconType.PARKING),
                TurfFacility("18ft Mesh Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("LED Floodlights", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "kickoff_turff11",
            name = "KickOff / Turff 11",
            detailTitle = "KickOff Turff 11",
            area = "Tambaram / Chromepet",
            city = "Chennai",
            detailLocation = "Chromepet, Tambaram",
            pricePerHour = 950,
            rating = 4.8,
            distanceKm = 1.5,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 5 AM – 11 PM",
            bookedCountLabel = "1.7k+ People",
            thumbnailRes = R.drawable.img_turf_velocity,
            heroImageRes = R.drawable.img_turf_velocity,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET),
            isNearYou = false,
            isPopular = false,
            isMapFeatured = true,
            latitude = 12.9462,
            longitude = 80.1376,
            mapXFraction = 0.25f,
            mapYFraction = 0.78f,
            facilities = stableListOf(
                TurfFacility("100x60ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Shock-Pad Grass", FacilityIconType.TURF_SURFACE),
                TurfFacility("20 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 16 slots", FacilityIconType.PARKING),
                TurfFacility("18ft Boundary Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("Glare-Free LEDs", FacilityIconType.FLOODLIGHTS)
            )
        ),
        TurfStation(
            id = "backyard_arena",
            name = "Backyard Arena",
            detailTitle = "Backyard Arena",
            area = "Velachery / Adyar",
            city = "Chennai",
            detailLocation = "Velachery - Adyar, Chennai",
            pricePerHour = 1050,
            rating = 4.6,
            distanceKm = 4.1,
            minHours = 1,
            maxHours = 3,
            openHours = "Open 6 AM – 11 PM",
            bookedCountLabel = "980+ People",
            thumbnailRes = R.drawable.img_turf_kicks,
            heroImageRes = R.drawable.img_turf_kicks,
            sports = stableListOf(SportCategory.FOOTBALL, SportCategory.CRICKET, SportCategory.BADMINTON),
            isNearYou = false,
            isPopular = false,
            isMapFeatured = true,
            latitude = 12.9896,
            longitude = 80.2206,
            mapXFraction = 0.58f,
            mapYFraction = 0.52f,
            facilities = stableListOf(
                TurfFacility("92x56ft", FacilityIconType.DIMENSIONS),
                TurfFacility("Hybrid Turf", FacilityIconType.TURF_SURFACE),
                TurfFacility("16 People", FacilityIconType.CAPACITY),
                TurfFacility("Free - 12 slots", FacilityIconType.PARKING),
                TurfFacility("16ft Side Net", FacilityIconType.BOUNDARY_NET),
                TurfFacility("LED Floodlights", FacilityIconType.FLOODLIGHTS)
            )
        )
    )

    val mapFeaturedTurfs: StableList<TurfStation>
        get() = StableList(turfStations.filter { it.isMapFeatured })

    fun getTurfById(id: String): TurfStation {
        return turfStations.firstOrNull { it.id == id } ?: turfStations[1]
    }
}
