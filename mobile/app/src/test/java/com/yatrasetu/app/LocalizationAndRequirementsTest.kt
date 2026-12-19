package com.yatrasetu.app

import com.yatrasetu.app.domain.model.AppLanguage
import com.yatrasetu.app.domain.model.HelpRequestRecord
import com.yatrasetu.app.domain.model.LiveCrowd
import com.yatrasetu.app.domain.model.UserProfile
import com.yatrasetu.app.ui.i18n.AppTranslations
import com.yatrasetu.app.ui.i18n.stringsFor
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class LocalizationAndRequirementsTest {

    @Test
    fun `all supported languages provide distinct non-blank core UI translations`() {
        val en = stringsFor(AppLanguage.ENGLISH)
        val te = stringsFor(AppLanguage.TELUGU)
        val hi = stringsFor(AppLanguage.HINDI)
        val ta = stringsFor(AppLanguage.TAMIL)

        listOf(te, hi, ta).forEach { localized ->
            assertTrue(localized.navHome.isNotBlank())
            assertTrue(localized.navBookings.isNotBlank())
            assertTrue(localized.navPlanner.isNotBlank())
            assertTrue(localized.navCommunity.isNotBlank())
            assertTrue(localized.navProfile.isNotBlank())
            assertTrue(localized.helpAndSosTitle.isNotBlank())
            assertTrue(localized.sendHelpRequest.isNotBlank())
            assertTrue(localized.elderlyModeTitle.isNotBlank())
            assertTrue(localized.privacyNoticeTitle.isNotBlank())

            assertNotEquals(en.navHome, localized.navHome)
            assertNotEquals(en.navBookings, localized.navBookings)
            assertNotEquals(en.helpAndSosTitle, localized.helpAndSosTitle)
            assertNotEquals(en.elderlyModeTitle, localized.elderlyModeTitle)
            assertNotEquals(en.privacyNoticeTitle, localized.privacyNoticeTitle)
        }
    }

    @Test
    fun `phrase dictionary translates key app strings to Telugu and Hindi`() {
        val keyPhrases = listOf(
            "Book Darshan",
            "Add to Yatra",
            "Cancel Ticket",
            "Medical Aid",
            "Wheelchair / Elderly",
            "Safety & Advisories",
            "Share Ticket"
        )
        keyPhrases.forEach { phrase ->
            val te = AppTranslations.translate(phrase, AppLanguage.TELUGU)
            val hi = AppTranslations.translate(phrase, AppLanguage.HINDI)
            assertTrue("Missing Telugu for $phrase", te.isNotBlank() && te != phrase)
            assertTrue("Missing Hindi for $phrase", hi.isNotBlank() && hi != phrase)
        }
    }

    @Test
    fun `help request defaults and rbac user role defaults match requirements`() {
        val req = HelpRequestRecord(
            requestId = "HELP-1",
            uid = "u1",
            userName = "Ramesh",
            templeId = "tirumala_tirupati",
            templeName = "Tirumala",
            category = "Medical Aid",
            locationNote = "Queue Gate 2"
        )
        assertEquals("Active", req.status)
        assertEquals("Medical Aid", req.category)

        val pilgrim = UserProfile(uid = "u1", name = "Ramesh")
        assertEquals("PILGRIM", pilgrim.role)

        val admin = UserProfile(uid = "u2", name = "Admin", role = "TEMPLE_ADMIN")
        assertEquals("TEMPLE_ADMIN", admin.role)

        val crowd = LiveCrowd(templeId = "tirumala_tirupati", status = "MODERATE", waitMins = 35)
        assertEquals("MODERATE", crowd.status)
        assertEquals(35, crowd.waitMins)

        // RBAC permission checks (R4)
        assertTrue(!com.yatrasetu.app.domain.model.RolePermissions.canViewAdminTelemetry("PILGRIM"))
        assertTrue(com.yatrasetu.app.domain.model.RolePermissions.canViewAdminTelemetry("TEMPLE_ADMIN"))
        assertTrue(com.yatrasetu.app.domain.model.RolePermissions.canViewAdminTelemetry("SECURITY_STAFF"))
        assertTrue(!com.yatrasetu.app.domain.model.RolePermissions.canExportPresenceData("SECURITY_STAFF"))
        assertTrue(com.yatrasetu.app.domain.model.RolePermissions.canExportPresenceData("TEMPLE_ADMIN"))

        // Visitor presence PII sanitization check (R4)
        val rawTelemetry = mapOf<String, Any?>(
            "totalEntries" to 120,
            "totalExits" to 95,
            "currentlyInside" to 25,
            "visitorName" to "Aarav",
            "faceEncoding" to listOf(0.1, 0.2),
            "phone" to "9876543210",
            "email" to "test@example.com"
        )
        val sanitized = com.yatrasetu.app.domain.model.RolePermissions.sanitizePresencePayload(rawTelemetry)
        assertEquals(120, sanitized["totalEntries"])
        assertEquals(25, sanitized["currentlyInside"])
        assertTrue(!sanitized.containsKey("visitorName"))
        assertTrue(!sanitized.containsKey("faceEncoding"))
        assertTrue(!sanitized.containsKey("phone"))
        assertTrue(!sanitized.containsKey("email"))

        // Incognito Identity Shield checks (R4)
        val masked = com.yatrasetu.app.domain.model.RolePermissions.anonymizeIdentity(
            uid = "user_9876ab",
            realName = "Aarav Sharma",
            incognitoEnabled = true
        )
        assertEquals("Anonymous Pilgrim #76AB", masked)
        assertEquals(
            "Aarav Sharma",
            com.yatrasetu.app.domain.model.RolePermissions.anonymizeIdentity("user_9876ab", "Aarav Sharma", false)
        )
        assertEquals(
            "hidden@incognito.pilgrim",
            com.yatrasetu.app.domain.model.RolePermissions.maskEmail("aarav@example.com", true)
        )
    }
}
