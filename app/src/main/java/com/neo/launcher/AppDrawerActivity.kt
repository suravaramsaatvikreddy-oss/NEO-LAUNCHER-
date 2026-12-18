package com.neo.launcher

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import android.text.Editable
import android.text.TextWatcher
import android.view.inputmethod.EditorInfo
import android.view.inputmethod.InputMethodManager
import android.widget.EditText
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.neo.launcher.adapters.AppAdapter
import com.neo.launcher.models.AppInfo
import com.neo.launcher.utils.AppRepository
import com.neo.launcher.utils.PackageChangeReceiver
import com.neo.launcher.utils.Prefs
import com.neo.launcher.utils.dpF
import com.neo.launcher.utils.dpI
import com.neo.launcher.utils.toast
import com.neo.launcher.widgets.DotMatrixView
import java.util.Locale

class AppDrawerActivity : AppCompatActivity() {

    private lateinit var prefs: Prefs
    private lateinit var searchInput: EditText
    private lateinit var titleView: DotMatrixView
    private lateinit var adapter: AppAdapter

    private var allApps: List<AppInfo> = emptyList()
    private var shown: List<AppInfo> = emptyList()
    private val packageReceiver = PackageChangeReceiver { loadApps() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_drawer)
        prefs = Prefs(this)

        titleView = findViewById(R.id.drawer_title)
        titleView.cellSizePx = dpF(3f)
        searchInput = findViewById(R.id.search_input)
        val recycler: RecyclerView = findViewById(R.id.app_list)

        val iconPx = dpI(Prefs.ICON_DP[prefs.iconSizeIndex])
        val padPx = dpI(Prefs.SPACING_DP[prefs.gridSpacingIndex])
        val span = ((resources.displayMetrics.widthPixels - dpI(16)) / (iconPx + dpI(28))).coerceIn(3, 6)

        adapter = AppAdapter(
            iconPx, padPx, prefs.monochromeIcons,
            { app -> launchAndClose(app) },
            { app -> showAppMenu(app) }
        )
        recycler.layoutManager = GridLayoutManager(this, span)
        recycler.setHasFixedSize(true)
        recycler.adapter = adapter
        recycler.addOnScrollListener(object : RecyclerView.OnScrollListener() {
            override fun onScrollStateChanged(recyclerView: RecyclerView, newState: Int) {
                if (newState == RecyclerView.SCROLL_STATE_DRAGGING) hideKeyboard()
            }
        })

        searchInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                applyFilter()
            }
        })
        searchInput.setOnEditorActionListener { _, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_DONE || actionId == EditorInfo.IME_ACTION_SEARCH) {
                val first = shown.firstOrNull()
                if (first != null) launchAndClose(first)
                true
            } else {
                false
            }
        }
    }

    override fun onStart() {
        super.onStart()
        packageReceiver.register(this)
        loadApps()
    }

    override fun onStop() {
        packageReceiver.unregister(this)
        super.onStop()
    }

    @Suppress("DEPRECATION")
    override fun finish() {
        super.finish()
        overridePendingTransition(R.anim.stay, R.anim.slide_down_out)
    }

    private fun loadApps() {
        AppRepository.loadApps(this) { list ->
            if (!isFinishing && !isDestroyed) {
                allApps = list
                applyFilter()
            }
        }
    }

    private fun applyFilter() {
        val query = searchInput.text.toString().trim().lowercase(Locale.getDefault())
        val hidden = prefs.hiddenApps
        shown = allApps.filter {
            !hidden.contains(it.packageName) && (query.isEmpty() || it.labelLower.contains(query))
        }
        adapter.submit(shown)
        titleView.text = "APPS " + shown.size
    }

    private fun launchAndClose(app: AppInfo) {
        if (AppRepository.launch(this, app)) {
            finish()
        } else {
            toast("Unable to open " + app.label)
        }
    }

    private fun showAppMenu(app: AppInfo) {
        val items = arrayOf("HIDE FROM DRAWER", "APP INFO")
        AlertDialog.Builder(this, R.style.Theme_Neo_Dialog)
            .setTitle(app.label)
            .setItems(items) { _, which ->
                if (which == 0) {
                    prefs.hiddenApps = prefs.hiddenApps + app.packageName
                    applyFilter()
                } else {
                    try {
                        startActivity(
                            Intent(
                                Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", app.packageName, null)
                            )
                        )
                    } catch (e: Exception) {
                        toast("App info is not available")
                    }
                }
            }
            .setNegativeButton("CANCEL", null)
            .show()
    }

    private fun hideKeyboard() {
        val imm = getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
        imm.hideSoftInputFromWindow(searchInput.windowToken, 0)
        searchInput.clearFocus()
    }
}
