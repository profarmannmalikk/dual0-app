package com.example.dualspaceapp

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.GridLayoutManager
import com.example.dualspaceapp.data.AppItem
import com.example.dualspaceapp.data.AppRepository
import com.example.dualspaceapp.data.Space
import com.example.dualspaceapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private var allApps: List<AppItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Space selector tabs
        binding.tabMain.setOnClickListener { showSpace(Space.SPACE_MAIN) }
        binding.tabPrivate.setOnClickListener { showSpace(Space.SPACE_SECONDARY) }

        binding.btnOpenOsPrivateSpace.setOnClickListener { openOsPrivateSpaceSettings() }

        showSpace(Space.SPACE_MAIN)
    }

    override fun onResume() {
        super.onResume()
        refreshApps()
    }

    private fun refreshApps() {
        allApps = AppRepository.loadLaunchableApps(this)
        binding.tvAppCount.text =
            getString(R.string.app_count_format, allApps.size)
        renderCurrentSpace()
    }

    private fun showSpace(spaceId: Int) {
        updateTabs(spaceId)
        binding.spaceHeader.text = Space.of(spaceId).name
        renderCurrentSpace()
    }

    private fun updateTabs(selectedId: Int) {
        val mainSelected = selectedId == Space.SPACE_MAIN
        // Rounded backgrounds for both tabs; dimmed when not selected
        val mainBg = androidx.core.content.ContextCompat.getDrawable(
            this, R.drawable.tab_main_bg
        )?.mutate()
        mainBg?.alpha = if (mainSelected) 255 else 70
        binding.tabMain.background = mainBg

        val privBg = androidx.core.content.ContextCompat.getDrawable(
            this, R.drawable.tab_private_bg
        )?.mutate()
        privBg?.alpha = if (!mainSelected) 255 else 70
        binding.tabPrivate.background = privBg

        binding.tabMain.isSelected = mainSelected
        binding.tabPrivate.isSelected = !mainSelected
    }

    private fun currentSpaceId(): Int =
        if (binding.tabPrivate.isSelected) Space.SPACE_SECONDARY else Space.SPACE_MAIN

    private fun renderCurrentSpace() {
        val spaceId = currentSpaceId()
        val pinned = com.example.dualspaceapp.data.SpacePrefs(this).getPackages(spaceId)
        val displayList = if (pinned.isEmpty()) allApps
        else allApps.filter { it.packageName in pinned }

        binding.rvApps.layoutManager = GridLayoutManager(this, 4)
        binding.rvApps.adapter = AppGridAdapter(displayList) { app ->
            launchApp(app.packageName)
        }

        binding.tvEmpty.visibility =
            if (displayList.isEmpty()) android.view.View.VISIBLE
            else android.view.View.GONE
    }

    private fun launchApp(packageName: String) {
        val intent = packageManager.getLaunchIntentForPackage(packageName)
        if (intent != null) {
            startActivity(intent)
        } else {
            android.widget.Toast.makeText(
                this, "Cannot launch $packageName", android.widget.Toast.LENGTH_SHORT
            ).show()
        }
    }

    /**
     * Deep-link into the system Private Space settings on Android 15+.
     */
    private fun openOsPrivateSpaceSettings() {
        if (!AppRepository.supportsOsPrivateSpace()) {
            android.widget.Toast.makeText(
                this,
                "Android Private Spaces require Android 15+ (this device: API ${android.os.Build.VERSION.SDK_INT})",
                android.widget.Toast.LENGTH_LONG
            ).show()
            return
        }
        val candidates = listOf(
            Intent("android.settings.PRIVATE_SPACE_SETTINGS"),
            Intent(Settings.ACTION_SECURITY_SETTINGS)
        )
        for (intent in candidates) {
            try {
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                return
            } catch (_: Exception) {
                // try next
            }
        }
        android.widget.Toast.makeText(
            this, "Could not open Private Space settings", android.widget.Toast.LENGTH_SHORT
        ).show()
    }
}
