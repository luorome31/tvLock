package com.tvlck.lock

import android.app.Activity
import android.app.AlertDialog
import android.app.TimePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.BaseAdapter
import android.widget.ListView
import android.widget.TextView
import com.tvlck.lock.model.TimeInterval
import java.util.Calendar

/**
 * Admin console: lists TV apps and lets the admin add/clear allowed intervals per app.
 * Entered only after passing the dynamic-password gate in LockActivity.
 */
class AdminSettingsActivity : Activity() {

    private lateinit var store: RuleStore
    private lateinit var listView: ListView
    private var apps: List<AppEntry> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_admin)
        store = RuleStore(this)
        listView = findViewById(R.id.app_list) as ListView
        reload()

        listView.setOnItemClickListener { _, _, position, _ ->
            showAppDialog(apps[position])
        }
    }

    private fun reload() {
        apps = AppListProvider.tvApps(this)
        listView.adapter = AppAdapter(this, apps, store)
    }

    private fun showAppDialog(entry: AppEntry) {
        val intervals = store.getIntervals(entry.packageName)
        val summary = if (intervals.isEmpty()) {
            getString(R.string.admin_unrestricted)
        } else {
            getString(
                R.string.admin_intervals_fmt,
                intervals.joinToString(", ") {
                    "${TimeUtil.formatMinute(it.startMinute)}-${TimeUtil.formatMinute(it.endMinute)}"
                }
            )
        }

        AlertDialog.Builder(this)
            .setTitle(entry.label)
            .setMessage(summary)
            .setPositiveButton(R.string.add_interval) { _, _ -> pickStart(entry) }
            .setNeutralButton(R.string.clear_rules) { _, _ -> confirmClear(entry) }
            .setNegativeButton(R.string.close, null)
            .show()
    }

    private fun pickStart(entry: AppEntry) {
        val now = Calendar.getInstance()
        val dialog = TimePickerDialog(
            this,
            { _, h, m -> pickEnd(entry, h * 60 + m) },
            now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true
        )
        dialog.setTitle(getString(R.string.pick_start))
        dialog.show()
    }

    private fun pickEnd(entry: AppEntry, startMinute: Int) {
        val now = Calendar.getInstance()
        val dialog = TimePickerDialog(
            this,
            { _, h, m ->
                val endMinute = h * 60 + m
                if (endMinute <= startMinute) {
                    showError("结束时间必须晚于开始时间")
                } else {
                    val intervals = store.getIntervals(entry.packageName).toMutableList()
                    intervals.add(TimeInterval(startMinute, endMinute))
                    intervals.sortBy { it.startMinute }
                    store.setIntervals(entry.packageName, intervals)
                    reload()
                }
            },
            now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true
        )
        dialog.setTitle(getString(R.string.pick_end))
        dialog.show()
    }

    private fun confirmClear(entry: AppEntry) {
        AlertDialog.Builder(this)
            .setMessage(R.string.confirm_clear)
            .setPositiveButton(R.string.confirm) { _, _ ->
                store.setIntervals(entry.packageName, emptyList())
                reload()
            }
            .setNegativeButton(R.string.cancel, null)
            .show()
    }

    private fun showError(msg: String) {
        AlertDialog.Builder(this)
            .setMessage(msg)
            .setPositiveButton(R.string.confirm, null)
            .show()
    }
}

private class AppAdapter(
    private val context: Context,
    private val apps: List<AppEntry>,
    private val store: RuleStore
) : BaseAdapter() {

    override fun getCount(): Int = apps.size
    override fun getItem(position: Int): Any = apps[position]
    override fun getItemId(position: Int): Long = position.toLong()

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val view = convertView
            ?: LayoutInflater.from(context).inflate(R.layout.item_app, parent, false)

        val label = view.findViewById(R.id.app_label) as TextView
        val subtitle = view.findViewById(R.id.app_subtitle) as TextView
        val entry = apps[position]

        label.text = entry.label
        val intervals = store.getIntervals(entry.packageName)
        subtitle.text = if (intervals.isEmpty()) {
            context.getString(R.string.admin_unrestricted)
        } else {
            context.getString(
                R.string.admin_intervals_fmt,
                intervals.joinToString(", ") {
                    "${TimeUtil.formatMinute(it.startMinute)}-${TimeUtil.formatMinute(it.endMinute)}"
                }
            )
        }
        return view
    }
}
