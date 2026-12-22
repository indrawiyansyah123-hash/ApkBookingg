package com.example.apkbooking.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.apkbooking.databinding.ListBookingBinding
import com.example.apkbooking.model.Booking
import com.example.apkbooking.model.Member

class BookingAdapter(): RecyclerView.Adapter<BookingAdapter.ViewHolder>() {

    private val listBooking = mutableListOf<Booking>()

    private var memberBoolean = false

    fun setData(listBooking: List<Booking>, cond: Boolean){
        this.listBooking.clear()
        this.listBooking.addAll(listBooking)
        memberBoolean = cond
        notifyDataSetChanged()
    }

    private var onItemClickCallback: OnItemClickCallback? = null

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    interface OnItemClickCallback {
        fun onItemClicked(booking: Booking)
    }

    private var onItemCRemovelickCallback: OnItemRemoveClickCallback? = null

    fun setOnItemRemoveClickCallback(onItemRemoveClickCallback: OnItemRemoveClickCallback) {
        this.onItemCRemovelickCallback = onItemRemoveClickCallback
    }

    interface OnItemRemoveClickCallback {
        fun onItemClicked(booking: Booking)
    }

    inner class ViewHolder(val binding: ListBookingBinding): RecyclerView.ViewHolder(binding.root) {
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BookingAdapter.ViewHolder {
        val view = ListBookingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = listBooking.size

    override fun onBindViewHolder(holder: BookingAdapter.ViewHolder, position: Int) {
        with(holder){
            with(listBooking[position]){

                if (memberBoolean){
                    binding.imgDeleteListBooking.visibility = View.GONE
                }

                binding.tvNameListBooking.text = mName.toString()
                binding.tvTableListBooking.text = aTable.toString()
                binding.tvTimeListBooking.text = bTimeBooking
                binding.tvPriceListBooking.text = bPrice.toString()
                binding.tvDurationListBooking.text = " - " + bDuration + " Jam"
                binding.tvStatusListBooking.text = bStatus

                binding.cardListBooking.setOnClickListener {
                    onItemClickCallback?.onItemClicked(listBooking[position])
                }

                binding.imgDeleteListBooking.setOnClickListener {
                    onItemCRemovelickCallback?.onItemClicked(listBooking[position])
                }

            }
        }
    }
}