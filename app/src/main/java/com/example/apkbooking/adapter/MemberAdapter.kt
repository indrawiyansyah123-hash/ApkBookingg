package com.example.apkbooking.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.apkbooking.databinding.ActivityMemberBinding
import com.example.apkbooking.databinding.ListMemberBinding
import com.example.apkbooking.model.Member

class MemberAdapter(): RecyclerView.Adapter<MemberAdapter.ViewHolder>() {

    private val member = mutableListOf<Member>()

    fun setData(mMember: List<Member>){
        member.clear()
        member.addAll(mMember)
        notifyDataSetChanged()
    }

    private var onItemClickCallback: OnItemClickCallback? = null

    fun setOnItemClickCallback(onItemClickCallback: OnItemClickCallback) {
        this.onItemClickCallback = onItemClickCallback
    }

    interface OnItemClickCallback {
        fun onItemClicked(member: Member)
    }

    private var onItemCRemovelickCallback: OnItemRemoveClickCallback? = null

    fun setOnItemRemoveClickCallback(onItemRemoveClickCallback: OnItemRemoveClickCallback) {
        this.onItemCRemovelickCallback = onItemRemoveClickCallback
    }

    interface OnItemRemoveClickCallback {
        fun onItemClicked(member: Member)
    }

    inner class ViewHolder(val binding: ListMemberBinding) : RecyclerView.ViewHolder(binding.root) {}

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MemberAdapter.ViewHolder {
        val view = ListMemberBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(view)
    }

    override fun getItemCount(): Int = member.size

    override fun onBindViewHolder(holder: MemberAdapter.ViewHolder, position: Int) {
        with(holder){
            with(member[position]){
                binding.tvNameListMember.text = this.mName
                binding.tvAlamatListMember.text = this.mAlamat
                binding.tvNoHpListMember.text = this.mPhone

                binding.cardListMember.setOnClickListener {
                    onItemClickCallback?.onItemClicked(member[position])
                }

                binding.imgDeleteListMember.setOnClickListener {
                    onItemCRemovelickCallback?.onItemClicked(member[position])
                }
            }
        }
    }
}