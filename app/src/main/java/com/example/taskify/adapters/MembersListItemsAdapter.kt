package com.example.taskify.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.taskify.R
import com.example.taskify.adapters.TaskListItemsAdapter.MyViewHolder
import com.example.taskify.databinding.ItemMemberBinding
import com.example.taskify.databinding.ItemTaskBinding
import com.example.taskify.models.User

class MembersListItemsAdapter(val context : Context, val list : ArrayList<User>) : RecyclerView.Adapter<MembersListItemsAdapter.MyViewHolder>() {
    class MyViewHolder(var binding : ItemMemberBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup , viewType: Int): MyViewHolder {
        val view = MyViewHolder(ItemMemberBinding.inflate(LayoutInflater.from(context), parent, false))
        return MyViewHolder(view.binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyViewHolder , position: Int) {
        val model = list[position]

        if (holder is MyViewHolder) {
            Glide.with(context).load(model.image).centerCrop().placeholder(R.drawable.ic_user_place_holder).into(holder.binding.ivMemberImage).view

            holder.binding.tvMemberName.text = model.name
            holder.binding.tvMemberEmail.text = model.email
        }
    }

}