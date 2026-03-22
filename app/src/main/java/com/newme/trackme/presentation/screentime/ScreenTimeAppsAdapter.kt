package com.newme.trackme.presentation.screentime

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.newme.trackme.databinding.ItemTopAppBinding
import com.newme.trackme.domain.model.ScreenTimeEntry
import com.newme.trackme.util.DateUtils

class ScreenTimeAppsAdapter :
    ListAdapter<ScreenTimeEntry, ScreenTimeAppsAdapter.ViewHolder>(DiffCallback) {

    inner class ViewHolder(
        private val binding: ItemTopAppBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun bind(entry: ScreenTimeEntry) {
            binding.tvAppName.text  = entry.appLabel
            binding.tvDuration.text = DateUtils.formatDuration(entry.usageDurationMs)
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemTopAppBinding.inflate(
            LayoutInflater.from(parent.context), parent, false
        )
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    companion object DiffCallback : DiffUtil.ItemCallback<ScreenTimeEntry>() {
        override fun areItemsTheSame(a: ScreenTimeEntry, b: ScreenTimeEntry) =
            a.packageName == b.packageName && a.date == b.date

        override fun areContentsTheSame(a: ScreenTimeEntry, b: ScreenTimeEntry) = a == b
    }
}