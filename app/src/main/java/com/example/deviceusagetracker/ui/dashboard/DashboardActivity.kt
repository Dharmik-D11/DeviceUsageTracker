package com.example.deviceusagetracker.ui.dashboard

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.Observer
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.deviceusagetracker.databinding.ActivityDashboardBinding
import com.example.deviceusagetracker.ui.dashboard.adapter.CategoryDashboardAdapter
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar

class DashboardActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDashboardBinding
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var adapter: CategoryDashboardAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        setupSwipeRefresh()
        setupObservers()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
    }

    private fun setupRecyclerView() {
        adapter = CategoryDashboardAdapter(
            onViewDetailsClick = { categoryUsage ->
                // Navigate to Category Detail Screen (Next step)
                showComingSoon("Category Details")
            },
            onManageLimitsClick = { categoryUsage ->
                // Navigate to Screen Time Settings (Next step)
                showComingSoon("Manage Limits")
            }
        )

        binding.rvCategories.layoutManager = LinearLayoutManager(this)
        binding.rvCategories.adapter = adapter
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refreshData()
        }
    }

    private fun setupObservers() {
        viewModel.categoryUsages.observe(this, Observer { categories ->
            adapter.submitList(categories)
            updateEmptyState(categories.isEmpty())
            binding.swipeRefresh.isRefreshing = false
        })

        viewModel.isLoading.observe(this, Observer { isLoading ->
            binding.progressLoading.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
        })

        viewModel.error.observe(this, Observer { errorMessage ->
            errorMessage?.let {
                showError(it)
                viewModel.clearError()
            }
        })
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.layoutEmpty.visibility = android.view.View.VISIBLE
            binding.rvCategories.visibility = android.view.View.GONE
        } else {
            binding.layoutEmpty.visibility = android.view.View.GONE
            binding.rvCategories.visibility = android.view.View.VISIBLE
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = android.view.View.VISIBLE
        binding.tvError.postDelayed({
            binding.tvError.visibility = android.view.View.GONE
        }, 3000)

        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun showComingSoon(feature: String) {
        MaterialAlertDialogBuilder(this)
            .setTitle(feature)
            .setMessage("This feature will be implemented in the next screen.")
            .setPositiveButton("OK", null)
            .show()
    }
}