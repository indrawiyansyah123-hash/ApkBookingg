package com.example.apkbooking.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.apkbooking.databinding.ListAvailabilityBinding
import com.example.apkbooking.model.Availability

class AvailabilityAdapter():RecyclerView.Adapter<AvailabilityAdapter.ViewHolder>() {
    private val availability = mutableListOf<Availability>()

    fun setData(mAvailability: List<Availability>){
        availability.clear()
        availability.addAll(mAvailability)
        notifyDataSetChanged()
    }

    private var onItemClickCallback: OnItemClickCallback? = null

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    interface OnItemClickCallback {
        fun onItemClicked(availability: Availability)
    }

    private var onItemCRemovelickCallback: OnItemRemoveClickCallback? = null

    fun setOnItemRemoveClickCallback(onItemRemoveClickCallback: OnItemRemoveClickCallback) {
        this.onItemCRemovelickCallback = onItemRemoveClickCallback
    }

    interface OnItemRemoveClickCallback {
        fun onItemClicked(availability: Availability)
    }

    inner class ViewHolder(val binding: ListAvailabilityBinding) : RecyclerView.ViewHolder(binding.root) {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AvailabilityAdapter.ViewHolder {
        val view = ListAvailabilityBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: AvailabilityAdapter.ViewHolder, position: Int) {
        with(holder){
            with(availability[position]) {
                binding.tvTableListAvailability.text = this.aTable.toString()
                binding.tvTypeListAvailability.text = this.aType
                binding.tvHargaListAvailability.text = this.aPrice.toString()
                binding.tvStatusListAvailability.text = this.aStatus

                binding.cardListAvailability.setOnClickListener {
                    onItemClickCallback?.onItemClicked(availability[position])
                }

                binding.imgDeleteListBooking.setOnClickListener {
                    onItemCRemovelickCallback?.onItemClicked(availability[position])
                }
            }
        }
    }

    override fun getItemCount(): Int = availability.size
}