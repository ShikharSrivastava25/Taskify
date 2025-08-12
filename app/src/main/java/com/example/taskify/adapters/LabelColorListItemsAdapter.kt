package com.example.taskify.adapters

import android.content.Context
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.taskify.databinding.DialogListBinding
import com.example.taskify.databinding.ItemLabelColourBinding

class LabelColorListItemsAdapter(
    private val context : Context,
    private var list : ArrayList<String>,
    private val mSelectedColor : String) : RecyclerView.Adapter<LabelColorListItemsAdapter.MyViewHolder>() {

    var onItemClickListener: onItemCLickListener? = null
    class MyViewHolder (val binding : ItemLabelColourBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup , viewType: Int): MyViewHolder {
        val view = MyViewHolder(ItemLabelColourBinding.inflate(LayoutInflater.from(context), parent, false))
        return MyViewHolder(view.binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyViewHolder , position: Int) {
        val item = list[position]
        if (holder is MyViewHolder) {
            holder.binding.viewMain.setBackgroundColor(Color.parseColor(item))

            if (item == mSelectedColor) {
                holder.binding.ivSelectedColor.visibility = View.VISIBLE
            } else {
                holder.binding.ivSelectedColor.visibility = View.GONE
            }

            holder.itemView.setOnClickListener {
                if (onItemClickListener != null) {
                    onItemClickListener!!.onClick(position, item)
                }
            }
        }
    }

    interface onItemCLickListener {
        fun onClick(position: Int, color : String)
    }

}