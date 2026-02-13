package com.example.deviceusagetracker.ui.categorydetail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.deviceusagetracker.data.model.AppCategory
import com.example.deviceusagetracker.data.model.AppUsage
import com.example.deviceusagetracker.databinding.FragmentCategoryDetailBinding
import com.example.deviceusagetracker.ui.categorydetail.adapter.AppUsageAdapter
import com.google.android.material.snackbar.Snackbar

class CategoryDetailFragment : Fragment() {

    private var _binding: FragmentCategoryDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: CategoryDetailViewModel by viewModels()
    private lateinit var adapter: AppUsageAdapter

    private var category: AppCategory? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        arguments?.let {
            category = it.getSerializable("category") as AppCategory?
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCategoryDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupObservers()

        category?.let {
            viewModel.loadCategoryData(it)
        } ?: run {
            showError("Category not found")
            findNavController().popBackStack()
        }
    }


    private fun setupRecyclerView() {
        adapter = AppUsageAdapter()
        binding.rvApps.layoutManager = LinearLayoutManager(requireContext())
        binding.rvApps.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.categoryName.observe(viewLifecycleOwner, Observer { name ->
            binding.toolbar.title = "$name Details"
            binding.tvCategoryTitle.text = name
        })

        viewModel.appUsages.observe(viewLifecycleOwner, Observer { apps ->
            adapter.submitList(apps)
            updateEmptyState(apps.isEmpty())
            updateUsageBars(apps)
        })

        viewModel.totalCategoryTime.observe(viewLifecycleOwner, Observer { total ->
            binding.tvTotalUsed.text = formatTime(total)
        })

        viewModel.categoryLimit.observe(viewLifecycleOwner, Observer { limit ->
            binding.tvDailyLimit.text = if (limit > 0) {
                formatTime(limit)
            } else {
                "No Limit"
            }

            // Update progress bar
            viewModel.totalCategoryTime.value?.let { total ->
                if (limit > 0) {
                    val progress = (total.toFloat() / limit * 100).toInt()
                    binding.progressBar.progress = minOf(progress, 100)
                } else {
                    binding.progressBar.progress = 0
                }
            }
        })

        viewModel.isLoading.observe(viewLifecycleOwner, Observer { isLoading ->
            binding.progressLoading.visibility = if (isLoading) View.VISIBLE else View.GONE
        })

        viewModel.error.observe(viewLifecycleOwner, Observer { errorMessage ->
            errorMessage?.let {
                showError(it)
                viewModel.clearError()
            }
        })
    }

    private fun updateEmptyState(isEmpty: Boolean) {
        if (isEmpty) {
            binding.layoutEmpty.visibility = View.VISIBLE
            binding.rvApps.visibility = View.GONE
        } else {
            binding.layoutEmpty.visibility = View.GONE
            binding.rvApps.visibility = View.VISIBLE
        }
    }

    private fun updateUsageBars(apps: List<AppUsage>) {
        val maxTime = apps.maxOfOrNull { it.usageTimeMinutes } ?: return
        if (maxTime == 0) return

        binding.rvApps.post {
            for (i in 0 until binding.rvApps.childCount) {
                val viewHolder = binding.rvApps.findViewHolderForAdapterPosition(i)
                if (viewHolder is AppUsageAdapter.AppUsageViewHolder) {
                    val usage = apps[i]
                    val percentage = usage.usageTimeMinutes.toFloat() / maxTime
                    viewHolder.setUsageBarWidth(percentage)
                }
            }
        }
    }

    private fun formatTime(minutes: Int): String {
        val hours = minutes / 60
        val mins = minutes % 60
        return when {
            hours > 0 -> String.format("%dh %dm", hours, mins)
            minutes > 0 -> "$minutes min"
            else -> "0 min"
        }
    }

    private fun showError(message: String) {
        binding.tvError.text = message
        binding.tvError.visibility = View.VISIBLE
        binding.tvError.postDelayed({
            binding.tvError.visibility = View.GONE
        }, 3000)

        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    companion object {
        fun newInstance(category: AppCategory): CategoryDetailFragment {
            return CategoryDetailFragment().apply {
                arguments = Bundle().apply {
                    putSerializable("category", category)
                }
            }
        }
    }
}