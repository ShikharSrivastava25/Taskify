package com.example.taskify.adapters

import android.content.Context
import android.content.res.Resources
import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.taskify.databinding.ItemCardBinding
import com.example.taskify.databinding.ItemTaskBinding
import com.example.taskify.models.Card

class CardListItemsAdapter(val context : Context , private var list : ArrayList<Card>) : RecyclerView.Adapter<CardListItemsAdapter.MyViewHolder>() {
    class MyViewHolder(var binding : ItemCardBinding) : RecyclerView.ViewHolder(binding.root)

    private var onClickListener: OnClickListener? = null

    override fun onCreateViewHolder(parent: ViewGroup , viewType: Int): MyViewHolder {
        val view = MyViewHolder(ItemCardBinding.inflate(LayoutInflater.from(context), parent, false))
        return MyViewHolder(view.binding)
    }

    override fun getItemCount(): Int {
        return list.size
    }

    override fun onBindViewHolder(holder: MyViewHolder , position: Int) {
        val model = list[position]

        if (holder is MyViewHolder) {

            if (model.labelColor.isNotEmpty()) {
                holder.binding.viewLabelColor.visibility = View.VISIBLE
                holder.binding.viewLabelColor.setBackgroundColor(Color.parseColor(model.labelColor))
            } else {
                holder.binding.viewLabelColor.visibility = View.GONE
            }

            holder.binding.tvCardName.text = model.name
            holder.itemView.setOnClickListener {
                if (onClickListener != null) {
                    onClickListener!!.onClick(position)
                }
            }
        }
    }

    fun setOnClickListener(onClickListener: OnClickListener) {
        this.onClickListener = onClickListener
    }

    interface OnClickListener {
        fun onClick(position: Int)
    }

    // Get the density of the screen and convert it into a Integer,
    // so we can adjust the width of our adapter accordingly
    private fun Int.ToDp() : Int = (this / Resources.getSystem().displayMetrics.density).toInt()

    private fun Int.ToPx() : Int = (this * Resources.getSystem().displayMetrics.density).toInt()
}