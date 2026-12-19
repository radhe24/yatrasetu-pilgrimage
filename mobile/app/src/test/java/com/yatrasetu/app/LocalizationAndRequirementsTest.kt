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
    }
}
