package com.tvlck.lock

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.KeyEvent
import android.view.View
import android.widget.TextView
import com.tvlck.lock.model.Direction
import java.util.Calendar

/**
 * Full-screen lock. Covers a restricted app (EXTRA_PACKAGE set) or acts as the app's
 * main entry (no EXTRA_PACKAGE -> correct password opens the admin console).
 *
 * Password entry: D-pad UP/RIGHT accumulate direction keys; auto-checks at LENGTH keys.
 */
class LockActivity : Activity() {

    private val entered = ArrayList<Direction>()
    private var targetPackage: String? = null

    private lateinit var dotsView: TextView
    private lateinit var errorView: TextView
    private lateinit var timeView: TextView

    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            updateTime()
            maybeAutoDismiss()
            handler.postDelayed(this, TICK_MS)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_lock)

        dotsView = findViewById(R.id.lock_dots) as TextView
        errorView = findViewById(R.id.lock_error) as TextView
        timeView = findViewById(R.id.lock_time) as TextView

        targetPackage = intent.getStringExtra(EXTRA_PACKAGE)
        val pkgView = findViewById(R.id.lock_package) as TextView
        pkgView.text = targetPackage ?: ""

        updateTime()
        updateDots()
    }

    override fun onResume() {
        super.onResume()
        updateTime()
        maybeAutoDismiss()
        handler.postDelayed(ticker, TICK_MS)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    override fun onKeyDown(keyCode: Int, event: KeyEvent): Boolean {
        when (keyCode) {
            KeyEvent.KEYCODE_DPAD_UP -> { addKey(Direction.UP); return true }
            KeyEvent.KEYCODE_DPAD_RIGHT -> { addKey(Direction.RIGHT); return true }
            KeyEvent.KEYCODE_DPAD_DOWN, KeyEvent.KEYCODE_DPAD_LEFT -> return true // ignored
            KeyEvent.KEYCODE_DPAD_CENTER, KeyEvent.KEYCODE_ENTER -> { checkPassword(); return true }
            KeyEvent.KEYCODE_BACK -> return true // consumed: cannot exit the lock
        }
        return super.onKeyDown(keyCode, event)
    }

    private fun addKey(dir: Direction) {
        errorView.visibility = View.INVISIBLE
        entered.add(dir)
        if (entered.size >= DynamicPasswordGenerator.LENGTH) {
            checkPassword()
        } else {
            updateDots()
        }
    }

    private fun checkPassword() {
        if (entered == DynamicPasswordGenerator.generateNow()) {
            unlock()
        } else {
            entered.clear()
            updateDots()
            errorView.visibility = View.VISIBLE
        }
    }

    private fun unlock() {
        val target = targetPackage
        if (target == null) {
            // launched as the app's main entry -> open the admin console
            startActivity(Intent(this, AdminSettingsActivity::class.java))
            finish()
        } else {
            LockSession.unlockedPackage = target
            finish()
        }
    }

    /** If the covered app has become allowed (time rolled into an interval), dismiss. */
    private fun maybeAutoDismiss() {
        val target = targetPackage ?: return
        val store = RuleStore(this)
        if (!store.isEnabled()) return
        if (store.isAllowed(target, TimeUtil.minuteOfDay(System.currentTimeMillis()))) {
            finish()
        }
    }

    private fun updateTime() {
        val c = Calendar.getInstance()
        timeView.text = String.format("%02d:%02d", c.get(Calendar.HOUR_OF_DAY), c.get(Calendar.MINUTE))
    }

    private fun updateDots() {
        val sb = StringBuilder()
        for (i in 0 until DynamicPasswordGenerator.LENGTH) {
            sb.append(if (i < entered.size) "●" else "○")
            if (i < DynamicPasswordGenerator.LENGTH - 1) sb.append(' ')
        }
        dotsView.text = sb.toString()
    }

    companion object {
        const val EXTRA_PACKAGE = "extra_package"
        private const val TICK_MS = 30_000L
    }
}
