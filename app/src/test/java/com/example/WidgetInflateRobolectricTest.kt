package com.example

import android.appwidget.AppWidgetManager
import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.RemoteViews
import android.widget.TextView
import androidx.test.core.app.ApplicationProvider
import com.example.widget.ScheduleWidgetProvider
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class WidgetInflateRobolectricTest {

    @Test
    fun `every view in widget_schedule layout is RemoteView-annotated and provider updates cleanly`() {
        val context = ApplicationProvider.getApplicationContext<Context>()

        // Strictly mimic Android's AppWidgetHostView RemoteViews.Filter check
        val inflater = LayoutInflater.from(context).cloneInContext(context)
        inflater.filter = LayoutInflater.Filter { clazz ->
            clazz.isAnnotationPresent(RemoteViews.RemoteView::class.java)
        }
        val parent = FrameLayout(context)
        val root = inflater.inflate(R.layout.widget_schedule, parent, false)
        assertNotNull(root)

        // Verify all views recursively belong to @RemoteView classes
        fun assertAllRemoteViews(view: View) {
            assertTrue(
                "Class ${view.javaClass.name} must be @RemoteView",
                view.javaClass.isAnnotationPresent(RemoteViews.RemoteView::class.java)
            )
            if (view is ViewGroup) {
                for (i in 0 until view.childCount) {
                    assertAllRemoteViews(view.getChildAt(i))
                }
            }
        }
        assertAllRemoteViews(root)

        // Verify ScheduleWidgetProvider updates the widget cleanly via ShadowAppWidgetManager
        val manager = AppWidgetManager.getInstance(context)
        val shadowManager = Shadows.shadowOf(manager)
        val widgetId = shadowManager.createWidget(
            ScheduleWidgetProvider::class.java,
            R.layout.widget_schedule
        )
        ScheduleWidgetProvider().onUpdate(context, manager, intArrayOf(widgetId))
        val widgetView = shadowManager.getViewFor(widgetId)
        assertNotNull(widgetView)
        val titleView = widgetView.findViewById<TextView>(R.id.tv_subject_title)
        assertNotNull(titleView)
        assertTrue(titleView.text.isNotBlank())
    }
}
