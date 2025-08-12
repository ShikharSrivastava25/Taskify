package com.example.taskify.dialogs

import android.app.Dialog
import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskify.R
import com.example.taskify.adapters.LabelColorListItemsAdapter
import com.example.taskify.databinding.DialogListBinding

abstract class LabelColorListDialog(
    context : Context,
    private var list : ArrayList<String>,
    private val title : String = "",
    private var mSelectedColor : String,
) : Dialog(context) {

    private var adapter : LabelColorListItemsAdapter? = null
    private lateinit var binding : DialogListBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        val view = LayoutInflater.from(context).inflate(R.layout.dialog_list, null)
        binding = DialogListBinding.bind(view)

        setContentView(view)
        setCanceledOnTouchOutside(true)
        setCancelable(true)
        setUpRecyclerView(view)
        super.onCreate(savedInstanceState)
    }

    private fun setUpRecyclerView(view : View) {
        binding.tvTitle.text = title
        binding.rvList.layoutManager = LinearLayoutManager(context)
        adapter = LabelColorListItemsAdapter(context, list, mSelectedColor)
        binding.rvList.adapter = adapter

        adapter!!.onItemClickListener = object : LabelColorListItemsAdapter.onItemCLickListener {
            override fun onClick(position: Int, color: String) {
                onItemSelected(position, color)
                dismiss()
            }
        }
    }

    protected abstract fun onItemSelected(position: Int, color : String)
}