package com.example.taskify.adapters

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.taskify.R
import com.example.taskify.databinding.ItemBoardBinding
import com.example.taskify.models.Board

class BoardItemsAdapter(private val context  : Context, private var list : ArrayList<Board>) : RecyclerView.Adapter<BoardItemsAdapter.MyViewHolder>() {

    class MyViewHolder(val binding : ItemBoardBinding) : RecyclerView.ViewHolder(binding.root)

    private var onClickListener : OnClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup , viewType: Int): MyViewHolder {
        return MyViewHolder(ItemBoardBinding.inflate(LayoutInflater.from(context), parent, false))
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyViewHolder , position: Int) {
        val model = list[position]

        if (holder is MyViewHolder) {
            Glide.with(context).load(model.image).centerCrop().placeholder(R.drawable.ic_board_place_holder).into(holder.binding.ivBoardImage)
            holder.binding.tvName.text = model.name
            holder.binding.tvCreatedBy.text = "Created by ${model.createdBy}"

            holder.itemView.setOnClickListener {
                if (onClickListener != null) {
                    onClickListener!!.onClick(position, model)
                }
            }
        }
    }

    interface OnClickListener {
        fun onClick(position : Int, model : Board)
    }

    fun setOnClickListener(onClickListener: OnClickListener) {
        this.onClickListener = onClickListener
    }
}