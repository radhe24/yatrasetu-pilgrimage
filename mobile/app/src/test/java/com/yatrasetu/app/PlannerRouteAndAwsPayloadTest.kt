package com.yatrasetu.app

import com.google.gson.Gson
import com.yatrasetu.app.data.seed.FirestoreSeeder
import com.yatrasetu.app.domain.model.LambdaMemberProfile
import com.yatrasetu.app.domain.model.LambdaPlanRequest
import com.yatrasetu.app.domain.model.LambdaPlanResponse
import com.yatrasetu.app.domain.model.LambdaRerouteDayInput
import com.yatrasetu.app.domain.model.LambdaRerouteRequest
import com.yatrasetu.app.domain.model.LambdaTripDay
import com.yatrasetu.app.domain.model.LambdaTripLeg
import com.yatrasetu.app.ui.planner.AiPlannerInputState
import com.yatrasetu.app.ui.planner.CityGeoCatalog
import com.yatrasetu.app.ui.planner.PlannerMemberDraft
import com.yatrasetu.app.ui.planner.buildGoogleMapsUrlStringPure
import com.yatrasetu.app.ui.planner.buildPlannedItineraryWaypoints
import com.yatrasetu.app.ui.planner.buildSelectionRouteWaypoints
import com.yatrasetu.app.ui.planner.computeDirectFallbackRoute
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PlannerRouteAndAwsPayloadTest {

    @Test
    fun selectionWaypointsIncludeOriginSelectedTemplesAndCustomPlaceInOrder() {
        val waypoints = buildSelectionRouteWaypoints(
            originCity = "Hyderabad",
            selectedTempleIds = listOf("tirupati", "srikalahasti"),
            temples = FirestoreSeeder.temples,
            customPlaces = listOf("Puri")
        )

        assertEquals(4, waypoints.size)
        assertTrue(waypoints[0].isOrigin)
        assertEquals("Hyderabad", waypoints[0].label)
        assertEquals("tirupati", waypoints[1].id)
        assertEquals(1, waypoints[1].orderNumber)
        assertEquals("srikalahasti", waypoints[2].id)
        assertEquals(2, waypoints[2].orderNumber)
        assertEquals("Puri", waypoints[3].label)
        assertEquals(3, waypoints[3].orderNumber)
    }

    @Test
    fun plannedItineraryWaypointsAndGoogleMapsUrlCoverWholeTripRoute() {
        val plan = LambdaPlanResponse(
            recommendedDates = "2026-12-20 (3 Days)",
            days = listOf(
                LambdaTripDay(
                    dayNumber = 1,
                    title = "Tirupati Arrival",
                    legs = listOf(
                        LambdaTripLeg(legType = "TRAIN", title = "12734 Narayanadri Express"),
                        LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "tirupati", title = "Tirupati Temple")
                    )
                ),
                LambdaTripDay(
                    dayNumber = 2,
                    title = "Srikalahasti & Kanipakam",
                    legs = listOf(
                        LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "srikalahasti", title = "Srikalahasti Temple"),
                        LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "kanipakam", title = "Kanipakam Temple")
                    )
                )
            )
        )

        val waypoints = buildPlannedItineraryWaypoints(
            originCity = "Visakhapatnam",
            plan = plan,
            temples = FirestoreSeeder.temples,
            fallbackTempleIds = listOf("tirupati", "srikalahasti")
        )

        assertEquals(4, waypoints.size)
        val url = buildGoogleMapsUrlStringPure(waypoints)
        assertNotNull(url)
        assertTrue(url!!.contains("origin=17.6868,83.2185"))
        assertTrue(url.contains("destination=13.2797,79.0439"))
        assertTrue(url.contains("waypoints=13.6833,79.3472|13.7498,79.6984"))
        assertTrue(url.contains("travelmode=driving"))

        val routeSummary = computeDirectFallbackRoute(waypoints)
        assertTrue(routeSummary.totalDistanceKm > 500.0)
        assertTrue(routeSummary.polylineCoords.size > 10)
    }

    @Test
    fun plannerInputAndAwsPayloadReflectMembersGendersAgesDaysAndTemplesPerDay() {
        val input = AiPlannerInputState(
            originCity = "Visakhapatnam",
            startDate = "2026-12-20",
            selectedTempleIds = listOf("tirupati", "srikalahasti", "kanipakam"),
            totalDays = 4,
            templesPerDay = 2,
            memberProfiles = listOf(
                PlannerMemberDraft(1, "Male", 38),
                PlannerMemberDraft(2, "Female", 35),
                PlannerMemberDraft(3, "Female", 66),
                PlannerMemberDraft(4, "Male", 9)
            ),
            maxBudgetInr = 25000,
            wheelchairOrPalkiNeeded = true
        )

        assertEquals(4, input.totalMembers)
        assertEquals(2, input.maleCount)
        assertEquals(2, input.femaleCount)
        assertEquals(1, input.seniorsCount)
        assertEquals(1, input.childrenCount)
        assertEquals(3, input.adults)
        assertTrue(input.hasSeniors)
        assertEquals(listOf(38, 35, 66, 9), input.ages)

        val req = LambdaPlanRequest(
            originCity = input.originCity,
            originCoords = CityGeoCatalog.resolveOriginLngLat(input.originCity),
            templeIds = input.selectedTempleIds,
            customPlaces = input.customPlaces,
            startDate = input.startDate,
            totalDays = input.totalDays,
            templesPerDay = input.templesPerDay,
            totalMembers = input.totalMembers,
            adults = input.adults,
            childrenCount = input.childrenCount,
            seniorsCount = input.seniorsCount,
            maleCount = input.maleCount,
            femaleCount = input.femaleCount,
            ages = input.ages,
            members = input.memberProfiles.map {
                LambdaMemberProfile(it.memberIndex, it.gender, it.age, it.ageCategory)
            },
            hasSeniors = input.hasSeniors,
            maxBudgetInr = input.maxBudgetInr,
            preferredTransport = input.preferredMode,
            travelPace = input.travelPace,
            accommodationType = input.accommodationType,
            wheelchairOrPalkiNeeded = input.wheelchairOrPalkiNeeded,
            pureVegMealsOnly = input.pureVegMealsOnly,
            includeLocalGuide = input.includeLocalGuide,
            specialNotes = input.specialNotes
        )

        val json = Gson().toJson(req)
        assertTrue(json.contains("\"totalDays\":4"))
        assertTrue(json.contains("\"templesPerDay\":2"))
        assertTrue(json.contains("\"maleCount\":2"))
        assertTrue(json.contains("\"femaleCount\":2"))
        assertTrue(json.contains("\"ages\":[38,35,66,9]"))
        assertTrue(json.contains("\"wheelchairOrPalkiNeeded\":true"))
    }

    @Test
    fun reroutePayloadIncludesActionAndReorderedDays() {
        val rerouteReq = LambdaRerouteRequest(
            action = "REROUTE_PLAN",
            originCity = "Visakhapatnam",
            originCoords = listOf(83.2185, 17.6868),
            templeIds = listOf("srikalahasti", "tirupati", "kanipakam"),
            totalDays = 2,
            maxBudgetInr = 18000,
            changeSummary = "Moved 'Tirupati Temple' from Day 1 to Day 2",
            reorderedDays = listOf(
                LambdaRerouteDayInput(
                    dayNumber = 1,
                    title = "Srikalahasti",
                    templeIds = listOf("srikalahasti"),
                    legs = listOf(LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "srikalahasti", title = "Sri Kalahasteeswara Temple"))
                ),
                LambdaRerouteDayInput(
                    dayNumber = 2,
                    title = "Tirupati & Kanipakam",
                    templeIds = listOf("tirupati", "kanipakam"),
                    legs = listOf(
                        LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "tirupati", title = "Tirupati Temple"),
                        LambdaTripLeg(legType = "DARSHAN", inventoryDocId = "kanipakam", title = "Kanipakam Temple")
                    )
                )
            )
        )

        val json = Gson().toJson(rerouteReq)
        assertTrue(json.contains("\"action\":\"REROUTE_PLAN\""))
        assertTrue(json.contains("\"reorderedDays\""))
        assertTrue(json.contains("\"changeSummary\":\"Moved \\u0027Tirupati Temple\\u0027 from Day 1 to Day 2\"") || json.contains("Moved"))
    }
}
