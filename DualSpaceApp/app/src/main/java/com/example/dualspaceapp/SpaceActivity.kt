package com.example.dualspaceapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.example.dualspaceapp.data.AppItem
import com.example.dualspaceapp.data.AppRepository
import com.example.dualspaceapp.data.Space
import com.example.dualspaceapp.data.SpacePrefs
import com.example.dualspaceapp.databinding.ActivitySpaceBinding

/**
 * Full-screen view of a single space with lock toggle and app picker.
 */
class SpaceActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySpaceBinding
    private lateinit var space: Space
    private lateinit var prefs: SpacePrefs
    private var allApps: List<AppItem> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySpaceBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val spaceId = intent.getIntExtra(EXTRA_SPACE_ID, Space.SPACE_MAIN)
        space = Space.of(spaceId)
        prefs = SpacePrefs(this)

        binding.tvSpaceName.text = space.name
        binding.swLock.isChecked = prefs.isLocked(space.id)
        binding.swLock.setOnCheckedChangeListener { _, checked ->
            prefs.setLocked(space.id, checked)
        }

        binding.btnAddApp.setOnClickListener { showAppPicker() }
        binding.btnBack.setOnClickListener { finish() }

        allApps = AppRepository.loadLaunchableApps(this)
        render()
    }

    private fun render() {
        val pinned = prefs.getPackages(space.id)
        val list = allApps.filter { it.packageName in pinned }
        binding.rvSpaceApps.layoutManager = GridLayoutManager(this, 4)
        binding.rvSpaceApps.adapter = AppGridAdapter(list) { app ->
            val launch = packageManager.getLaunchIntentForPackage(app.packageName)
            if (launch != null) startActivity(launch)
        }
        binding.tvEmptySpace.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
        binding.tvPinnedCount.text = getString(R.string.app_count_format, list.size)
    }

    private fun showAppPicker() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_app_picker, null)
        val rv = dialogView.findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvPicker)
        val search = dialogView.findViewById<androidx.appcompat.widget.SearchView>(R.id.searchPicker)

        val adapter = AppGridAdapter(allApps) { app ->
            prefs.addPackage(space.id, app.packageName)
            render()
            android.widget.Toast.makeText(
                this, "${app.label} added to ${space.name}",
                android.widget.Toast.LENGTH_SHORT
            ).show()
        }
        rv.layoutManager = GridLayoutManager(this, 4)
        rv.adapter = adapter

        search.setOnQueryTextListener(object :
            androidx.appcompat.widget.SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = filterPicker(query, adapter)
            override fun onQueryTextChange(newText: String?): Boolean = filterPicker(newText, adapter)
        })

        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle(R.string.picker_title)
            .setView(dialogView)
            .setPositiveButton(android.R.string.ok, null)
            .show()
    }

    private fun filterPicker(query: String?, adapter: AppGridAdapter): Boolean {
        val q = query?.trim()?.lowercase().orEmpty()
        val filtered = if (q.isEmpty()) allApps else allApps.filter {
            it.label.lowercase().contains(q) || it.packageName.lowercase().contains(q)
        }
        adapter.submitList(filtered)
        return true
    }

    companion object {
        const val EXTRA_SPACE_ID = "space_id"

        fun intentFor(context: android.content.Context, spaceId: Int): Intent =
            Intent(context, SpaceActivity::class.java).putExtra(EXTRA_SPACE_ID, spaceId)
    }
}
