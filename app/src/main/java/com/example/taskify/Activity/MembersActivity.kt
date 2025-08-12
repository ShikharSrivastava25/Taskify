package com.example.taskify.Activity

import android.app.Activity
import android.app.Dialog
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.taskify.R
import com.example.taskify.adapters.MembersListItemsAdapter
import com.example.taskify.databinding.ActivityMembersBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.Board
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS

class MembersActivity : BaseActivity() {

    private lateinit var binding : ActivityMembersBinding
    private lateinit var mBoardDetails : Board
    private lateinit var mAssignedMembersList : ArrayList<User>
    private var anyChangesMade : Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMembersBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (intent.hasExtra(CONSTANTS.BOARD_DETAIL)) {
            mBoardDetails = intent.getParcelableExtra(CONSTANTS.BOARD_DETAIL)!!
            showProgressDialog("Please wait...")
            Firestore().getAssignedMembersListDetails(this, mBoardDetails.assignedTo)
        }

        setupActionBar()
    }

    fun setUpMembersList(list : ArrayList<User>) {
        mAssignedMembersList = list
        hideProgressDialog()
        binding.rvMembersList.layoutManager = LinearLayoutManager(this)
        binding.rvMembersList.setHasFixedSize(true)

        val adapter = MembersListItemsAdapter(this, list)
        binding.rvMembersList.adapter = adapter
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(binding.toolbarMembersActivity.menu.getItem(0).itemId, menu)
        return super.onCreateOptionsMenu(menu)
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        when (item.itemId) {
            R.id.action_add_member -> {
                dialogSearchMember()
                return true
            }
        }
        return super.onOptionsItemSelected(item)
    }

    // This function just checks whether the user exists for the given email
    private fun dialogSearchMember() {
        val dialog = Dialog(this)
        dialog.setContentView(R.layout.dialog_search_member)
        val tvAdd = dialog.findViewById<TextView>(R.id.tv_add)
        tvAdd.setOnClickListener {
            val email = dialog.findViewById<TextView>(R.id.et_email_search_member).text.toString()
            if (email.isNotEmpty()) {
                dialog.dismiss()
                showProgressDialog("Please wait...")
                Firestore().getMemberDetails(this, email)
            } else {
                Toast.makeText(this, "Please enter members email address.", Toast.LENGTH_SHORT).show()
            }
        }

        val tvCancel = dialog.findViewById<TextView>(R.id.tv_cancel)
        tvCancel.setOnClickListener {
            dialog.dismiss()
        }
        dialog.show()
    }


    fun memberDetails(user : User) {
        mBoardDetails.assignedTo.add(user.id)
        Firestore().assignMemberToBoard(this, mBoardDetails, user)
    }

    // Call the adapter for the updated list
    fun memberAssignSuccess(user : User) {
        hideProgressDialog()
        mAssignedMembersList.add(user)
        anyChangesMade = true
        setUpMembersList(mAssignedMembersList)
    }

    override fun onBackPressed() {
        super.onBackPressed()

        if (anyChangesMade) {
            setResult(Activity.RESULT_OK)
        }
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.toolbarMembersActivity)
        val actionBar = supportActionBar
        if (actionBar != null) {
            // Enables the back button
            actionBar.setDisplayHomeAsUpEnabled(true)
            // Sets the back button drawable
            actionBar.setHomeAsUpIndicator(R.drawable.baseline_arrow_back_ios_24)
            // Sets the title of the action bar
            actionBar.title = "Members"
        }
        binding.toolbarMembersActivity.setNavigationOnClickListener {
            onBackPressed()
        }
    }
}