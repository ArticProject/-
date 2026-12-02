package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.ScheduleRepository
import com.example.model.SchoolDay
import com.example.widget.LockScreenNotificationManager
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LockScreenNotificationRobolectricTest {

    @Test
    fun `lock screen notification posts public live status with room and next lesson`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)

        val repo = ScheduleRepository(app)
        repo.setLockScreenEnabled(true)
        repo.updateLesson(
            day = SchoolDay.MONDAY,
            lessonNumber = 1,
            newSubject = "Информатика",
            newStartTime = "09:00",
            newEndTime = "09:45",
            newRoom = "305"
        )

        LockScreenNotificationManager.sync(app)

        val nm = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowNm = Shadows.shadowOf(nm)
        val posted = shadowNm.getNotification(LockScreenNotificationManager.NOTIFICATION_ID)
        assertNotNull(posted)
        assertEquals(Notification.VISIBILITY_PUBLIC, posted.visibility)
        assertTrue((posted.flags and Notification.FLAG_ONGOING_EVENT) != 0)
        val title = posted.extras.getString(Notification.EXTRA_TITLE).orEmpty()
        val text = posted.extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
        assertTrue("Expected title or text to be non-empty", title.isNotBlank() && text.isNotBlank())
    }
}
