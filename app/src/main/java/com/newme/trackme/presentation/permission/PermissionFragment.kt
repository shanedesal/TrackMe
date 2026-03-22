package com.newme.trackme.presentation.permission

import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.newme.trackme.R
import com.newme.trackme.databinding.FragmentPermissionBinding
import com.newme.trackme.util.PermissionUtils

class PermissionFragment : Fragment() {

    private var _binding: FragmentPermissionBinding? = null
    private val binding get() = _binding!!

    // runtime permission launcher for ACTIVITY_RECOGNITION + POST_NOTIFICATIONS
    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) {
        // after runtime permissions responded — refresh UI
        updatePermissionStatuses()
        checkAndProceed()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentPermissionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupClickListeners()
        Log.d("PermissionFragment", "Usage granted: ${PermissionUtils.hasUsageStatsPermission(requireContext())}")
        Log.d("PermissionFragment", "Activity granted: ${PermissionUtils.hasActivityRecognitionPermission(requireContext())}")
        Log.d("PermissionFragment", "Notifications granted: ${PermissionUtils.hasNotificationPermission(requireContext())}")
    }

    override fun onResume() {
        super.onResume()
        Log.d("PermissionFragment", "onResume called")
        Log.d("PermissionFragment", "Usage granted: ${PermissionUtils.hasUsageStatsPermission(requireContext())}")
        Log.d("PermissionFragment", "Activity granted: ${PermissionUtils.hasActivityRecognitionPermission(requireContext())}")
        Log.d("PermissionFragment", "Notifications granted: ${PermissionUtils.hasNotificationPermission(requireContext())}")
        Log.d("PermissionFragment", "All granted: ${PermissionUtils.allPermissionsGranted(requireContext())}")

        updatePermissionStatuses()
        checkAndProceed()

    }

    private fun setupClickListeners() {
        binding.btnGrantPermissions.setOnClickListener {
            requestPermissions()
        }

        binding.btnContinue.setOnClickListener {
            proceedToDashboard()
        }
    }

    private fun requestPermissions() {
        // Usage Access — must open settings, can't request programmatically
        if (!PermissionUtils.hasUsageStatsPermission(requireContext())) {
            startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            return  // return here — onResume will handle next steps after user comes back
        }

        // Runtime permissions
        val runtimePermissions = mutableListOf<String>()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !PermissionUtils.hasActivityRecognitionPermission(requireContext())) {
            runtimePermissions.add(android.Manifest.permission.ACTIVITY_RECOGNITION)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            !PermissionUtils.hasNotificationPermission(requireContext())) {
            runtimePermissions.add(android.Manifest.permission.POST_NOTIFICATIONS)
        }

        if (runtimePermissions.isNotEmpty()) {
            permissionLauncher.launch(runtimePermissions.toTypedArray())
        }
    }

    private fun updatePermissionStatuses() {
        val context = requireContext()

        // Usage Access
        val hasUsage = PermissionUtils.hasUsageStatsPermission(context)
        binding.tvUsageStatus.text = if (hasUsage) "Granted ✓" else "Not granted"
        binding.tvUsageStatus.setTextColor(
            requireContext().getColor(
                if (hasUsage) android.R.color.holo_green_dark
                else com.google.android.material.R.color.design_error
            )
        )

        // Activity Recognition
        val hasActivity = PermissionUtils.hasActivityRecognitionPermission(context)
        binding.tvActivityStatus.text = if (hasActivity) "Granted ✓" else "Not granted"
        binding.tvActivityStatus.setTextColor(
            requireContext().getColor(
                if (hasActivity) android.R.color.holo_green_dark
                else com.google.android.material.R.color.design_error
            )
        )

        // Notifications
        val hasNotif = PermissionUtils.hasNotificationPermission(context)
        binding.tvNotificationStatus.text = if (hasNotif) "Granted ✓" else "Not granted"
        binding.tvNotificationStatus.setTextColor(
            requireContext().getColor(
                if (hasNotif) android.R.color.holo_green_dark
                else com.google.android.material.R.color.design_error
            )
        )

        // show Continue Anyway if at least usage is granted
        binding.btnContinue.isVisible = hasUsage
    }

    private fun checkAndProceed() {
        if (PermissionUtils.allPermissionsGranted(requireContext())) {
            proceedToDashboard()
        }
    }

    private fun proceedToDashboard() {
        startServices()
        findNavController().navigate(R.id.action_permission_to_dashboard)
    }

    private fun startServices() {
        val context = requireContext()

        if (PermissionUtils.hasUsageStatsPermission(context)) {
            val screenTimeIntent = Intent(
                context,
                com.newme.trackme.service.ScreenTimeService::class.java
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(screenTimeIntent)
            } else {
                context.startService(screenTimeIntent)
            }
        }

        if (PermissionUtils.hasActivityRecognitionPermission(context)) {
            val stepsIntent = Intent(
                context,
                com.newme.trackme.service.StepCounterService::class.java
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(stepsIntent)
            } else {
                context.startService(stepsIntent)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}