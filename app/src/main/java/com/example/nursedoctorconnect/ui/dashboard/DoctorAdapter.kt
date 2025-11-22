package com.example.nursedoctorconnect.ui.dashboard

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.nursedoctorconnect.data.database.entities.Doctor
import com.example.nursedoctorconnect.databinding.ItemDoctorBinding

class DoctorAdapter(private val onItemClicked: (Doctor) -> Unit) :
    ListAdapter<Doctor, DoctorAdapter.DoctorViewHolder>(DiffCallback) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DoctorViewHolder {
        val binding = ItemDoctorBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return DoctorViewHolder(binding)
    }

    override fun onBindViewHolder(holder: DoctorViewHolder, position: Int) {
        val doctor = getItem(position)
        holder.bind(doctor)
        holder.itemView.setOnClickListener { onItemClicked(doctor) }
    }

    class DoctorViewHolder(private val binding: ItemDoctorBinding) : RecyclerView.ViewHolder(binding.root) {
        fun bind(doctor: Doctor) {
            binding.tvDoctorName.text = doctor.name
            binding.tvDoctorSpecialization.text = doctor.specialization
            binding.tvDoctorHospital.text = doctor.hospital
            binding.ivOnlineStatus.visibility = if (doctor.isOnline) View.VISIBLE else View.GONE
        }
    }

    object DiffCallback : DiffUtil.ItemCallback<Doctor>() {
        override fun areItemsTheSame(oldItem: Doctor, newItem: Doctor): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Doctor, newItem: Doctor): Boolean {
            return oldItem == newItem
        }
    }
}