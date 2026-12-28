package com.example.widget

import android.content.Intent
import android.widget.RemoteViews
import android.widget.RemoteViewsService
import com.example.R

class RecentFlightWidgetService : RemoteViewsService() {
    override fun onGetViewFactory(intent: Intent): RemoteViewsService.RemoteViewsFactory = object : RemoteViewsService.RemoteViewsFactory {
        private var flights = emptyList<WidgetDataBridge.FlightWidgetSnapshot>()
        override fun onCreate() { reload() }
        override fun onDataSetChanged() { reload() }
        private fun reload() { flights = WidgetDataBridge.readRecentFlights(applicationContext) }
        override fun onDestroy() { flights = emptyList() }
        override fun getCount() = flights.size
        override fun getViewAt(position: Int): RemoteViews? {
            val flight = flights.getOrNull(position) ?: return null
            return RemoteViews(packageName, R.layout.widget_recent_flight_row).apply {
                setTextViewText(R.id.recent_flight_title, flight.title)
                setTextViewText(R.id.recent_flight_subtitle, flight.subtitle)
                if (flight.scheduleLabel.isNotBlank()) {
                    setTextViewText(R.id.recent_flight_schedule, flight.scheduleLabel)
                    setViewVisibility(R.id.recent_flight_schedule, android.view.View.VISIBLE)
                } else {
                    setViewVisibility(R.id.recent_flight_schedule, android.view.View.GONE)
                }
            }
        }
        override fun getLoadingView(): RemoteViews? = null
        override fun getViewTypeCount() = 1
        override fun getItemId(position: Int) = position.toLong()
        override fun hasStableIds() = false
    }
}
