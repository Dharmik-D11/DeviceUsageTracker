package com.example.deviceusagetracker.ui.permission

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.deviceusagetracker.databinding.ActivityPermissionBinding
import com.example.deviceusagetracker.ui.dashboard.DashboardActivity
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PermissionActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPermissionBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityPermissionBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupViews()
        checkPermission()
    }

    private fun setupViews() {
        binding.btnGrantPermission.setOnClickListener {
            openUsageAccessSettings()
        }
    }

    private fun checkPermission() {
        if (hasUsageStatsPermission()) {
            // Permission already granted, navigate to Dashboard
            navigateToDashboard()
        }
    }

    private fun hasUsageStatsPermission(): Boolean {
        val appOps = getSystemService(Context.APP_OPS_SERVICE) as android.app.AppOpsManager
        val mode = appOps.checkOpNoThrow(
            android.app.AppOpsManager.OPSTR_GET_USAGE_STATS,
            android.os.Process.myUid(),
            packageName
        )
        return mode == android.app.AppOpsManager.MODE_ALLOWED
    }

    private fun openUsageAccessSettings() {
        val intent = Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
        startActivity(intent)
    }

    override fun onResume() {
        super.onResume()
        // Check again when returning from settings
        lifecycleScope.launch {
            delay(500)
            if (hasUsageStatsPermission()) {
                showPermissionGrantedDialog()
            }
        }
    }

    private fun showPermissionGrantedDialog() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Permission Granted")
            .setMessage("Thank you! You can now track your app usage.")
            .setPositiveButton("Continue") { _, _ ->
                navigateToDashboard()
            }
            .setCancelable(false)
            .show()
    }


    private fun navigateToDashboard() {
        val intent = Intent(this, DashboardActivity::class.java)
        startActivity(intent)
        finish()
    }
}