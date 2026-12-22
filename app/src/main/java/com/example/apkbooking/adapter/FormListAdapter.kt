package com.example.apkbooking.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.apkbooking.databinding.ListFormBinding
import com.example.apkbooking.model.Availability
import com.example.apkbooking.model.Member

class FormListAdapter():RecyclerView.Adapter<FormListAdapter.ViewHolder>() {

    private val availability = mutableListOf<Availability>()

    fun setDataAvailability(mAvailability: List<Availability>){
        availability.clear()
        member.clear()
        availability.addAll(mAvailability)
        notifyDataSetChanged()
    }

    private val member = mutableListOf<Member>()

    fun setDataMember(mMember: List<Member>){
        member.clear()
        availability.clear()
        member.addAll(mMember)
        notifyDataSetChanged()
    }

    private var onItemMemberClickCallback: OnItemMemberClickCallback? = null

    fun setOnItemMemberClickCallback(onItemClickCallback: OnItemMemberClickCallback) {
        this.onItemMemberClickCallback = onItemClickCallback
    }

    interface OnItemMemberClickCallback {
        fun onItemClicked(member: Member)
    }

    private var onItemAvailabilityClickCallback: OnItemAvailabilityClickCallback? = null

    fun setOnItemAvailabilityClickCallback(onItemClickCallback: OnItemAvailabilityClickCallback) {
        this.onItemAvailabilityClickCallback = onItemClickCallback
    }

    interface OnItemAvailabilityClickCallback {
        fun onItemClicked(availability: Availability)
    }

    inner class ViewHolder(val binding: ListFormBinding):RecyclerView.ViewHolder(binding.root) {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FormListAdapter.ViewHolder {
        val view = ListFormBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = if(availability.size > member.size) availability.size else member.size

    override fun onBindViewHolder(holder: FormListAdapter.ViewHolder, position: Int) {
        if (availability.size > member.size){
            with(holder){
                with(availability[position]){

                    binding.tvListForm.text = this.aTable.toString() + " - " + this.aStatus

                    binding.tvListForm.setOnClickListener {
                        onItemAvailabilityClickCallback?.onItemClicked(this)
                    }
                }
            }
        }else{
            with(holder) {
                with(member[position]) {
                    binding.tvListForm.text = this.mName

                    binding.tvListForm.setOnClickListener {
                        onItemMemberClickCallback?.onItemClicked(this)
                    }
                }
            }
        }
    }

}