package com.newme.trackme.presentation.dashboard

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import com.newme.trackme.databinding.FragmentDashboardBinding
import com.newme.trackme.util.DateUtils
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@AndroidEntryPoint
class DashboardFragment : Fragment() {

    private var _binding: FragmentDashboardBinding? = null
    private val binding get() = _binding!!
    private val viewModel: DashboardViewModel by viewModels()
    private lateinit var topAppsAdapter: TopAppsAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDashboardBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupSwipeRefresh()
        observeUiState()
        setDateHeader()
    }

    private fun setupRecyclerView() {
        topAppsAdapter = TopAppsAdapter()
        binding.rvTopApps.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter       = topAppsAdapter
        }
    }

    private fun setupSwipeRefresh() {
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.refresh()
        }
    }

    private fun setDateHeader() {
        val dateFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
        binding.tvDate.text = dateFormat.format(Date())

        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        binding.tvGreeting.text = when {
            hour < 12 -> "Good morning!"
            hour < 17 -> "Good afternoon!"
            else      -> "Good evening!"
        }
    }

    private fun observeUiState() {
        viewLifecycleOwner.lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                viewModel.uiState.collect { state ->

                    // swipe refresh
                    binding.swipeRefresh.isRefreshing = state.isLoading

                    // greeting with user name
                    state.user?.let { user ->
                        val hour = java.util.Calendar.getInstance()
                            .get(java.util.Calendar.HOUR_OF_DAY)
                        val greeting = when {
                            hour < 12 -> "Good morning"
                            hour < 17 -> "Good afternoon"
                            else      -> "Good evening"
                        }
                        binding.tvGreeting.text = "$greeting, ${user.displayName}!"
                    }

                    // total screen time
                    binding.tvTotalScreenTime.text =
                        DateUtils.formatDuration(state.totalScreenTimeMs)

                    // top apps
                    topAppsAdapter.submitList(state.topApps)

                    // steps
                    val stepCount = state.todaySteps?.stepCount ?: 0
                    binding.tvStepCount.text = stepCount.toString()
                    binding.progressSteps.progress =
                        ((stepCount.toFloat() / 10_000f) * 100).toInt().coerceIn(0, 100)
                    binding.tvStepGoal.text = "Goal: 10,000 steps ($stepCount / 10000)"

                    // error
                    state.errorMessage?.let { message ->
                        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
                        viewModel.clearError()
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}