package com.example.taskify.Activity

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.view.MenuItem
import android.view.View
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.taskify.R
import com.example.taskify.adapters.BoardItemsAdapter
import com.example.taskify.databinding.ActivityMainBinding
import com.example.taskify.firebase.Firestore
import com.example.taskify.models.Board
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS
import com.google.android.material.navigation.NavigationView
import com.google.firebase.auth.FirebaseAuth
import de.hdodenhof.circleimageview.CircleImageView

class MainActivity : BaseActivity(), NavigationView.OnNavigationItemSelectedListener {

    private lateinit var binding : ActivityMainBinding
    private lateinit var mUserName : String

    companion object {
        const val MY_PROFILE_REQUEST_CODE : Int = 11
        const val CREATE_BOARD_REQUEST_CODE : Int = 12
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)

        setupActionBar()
        binding.navView.setNavigationItemSelectedListener(this)
        
        Firestore().loadUserData(this, true)

        binding.appBar.fabCreateBoard.setOnClickListener {
            val intent = Intent(this, CreateBoardActivity::class.java)
            intent.putExtra("name", mUserName)
            startActivityForResult(intent, CREATE_BOARD_REQUEST_CODE)
        }

        setContentView(binding.root)
    }

    private fun setupActionBar() {
        setSupportActionBar(binding.appBar.toolbarMainActivity)
        // add the 3 bars to the appbar
        binding.appBar.toolbarMainActivity.setNavigationIcon(R.drawable.ic_action_navigation_menu)
        binding.appBar.toolbarMainActivity.setNavigationOnClickListener {
            // Toggle the drawer(open the navigation drawer)
            toggleDrawer()
        }
    }

    // If navigation drawer is open, close it and vice versa
    private fun toggleDrawer() {
        // GravityCompat.Start check if the navigation drawer is open from the left/start side
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            binding.drawerLayout.openDrawer(GravityCompat.START)
        }
    }

    fun populateBoardsListToUI(boardsList : ArrayList<Board>) {
        hideProgressDialog()

        if(boardsList.size > 0) {
            binding.appBar.mainContent.rvBoardsList.visibility = View.VISIBLE
            binding.appBar.mainContent.tvNoBoardsAvailable.visibility = View.GONE

            binding.appBar.mainContent.rvBoardsList.layoutManager = LinearLayoutManager(this)
            binding.appBar.mainContent.rvBoardsList.setHasFixedSize(true)

            val adapter = BoardItemsAdapter(this, boardsList)
            binding.appBar.mainContent.rvBoardsList.adapter = adapter

            // adding to onclick listener to each and every item in the recycler view
            adapter.setOnClickListener(object : BoardItemsAdapter.OnClickListener {
                override fun onClick(position: Int, model: Board) {
                    val intent = Intent(this@MainActivity, TaskListActivity::class.java)
                    intent.putExtra(CONSTANTS.DOCUMENT_ID, model.documentId)
                    startActivity(intent)
                }
            })
        } else {
            binding.appBar.mainContent.rvBoardsList.visibility = View.GONE
            binding.appBar.mainContent.tvNoBoardsAvailable.visibility = View.VISIBLE
        }
    }

    // If the user clicks on the back button or swipes back, close the navigation drawer
    override fun onBackPressed() {
        super.onBackPressed()
        if (binding.drawerLayout.isDrawerOpen(GravityCompat.START)) {
            binding.drawerLayout.closeDrawer(GravityCompat.START)
        } else {
            doubleBackToExit()
        }
    }

    override fun onActivityResult(requestCode: Int , resultCode: Int , data: Intent?) {
        super.onActivityResult(requestCode , resultCode , data)
        if (resultCode == Activity.RESULT_OK && requestCode == MY_PROFILE_REQUEST_CODE) {
            Firestore().loadUserData(this)
        } else if(resultCode == Activity.RESULT_OK && requestCode == CREATE_BOARD_REQUEST_CODE) {
            Firestore().getBoardsList(this)
        } else {
            Log.e("Cancelled", "Cancelled")
        }
    }

    override fun onNavigationItemSelected(item: MenuItem): Boolean {
        when(item.itemId) {
            // When user clicks on the My Profile button
            binding.navView.menu.getItem(0).itemId -> {
                // We send the request code, so that when user updates his profile,
                // we can change it in the main activity as well
                startActivityForResult(Intent(this, MyProfileActivity::class.java), MY_PROFILE_REQUEST_CODE)
            }

            // When user clicks on the Sign Out Button
            binding.navView.menu.getItem(1).itemId -> {
                FirebaseAuth.getInstance().signOut()

                val intent = Intent(this, IntroActivity::class.java)
                // Basically dont start the Intro Activity again if we already have one in the stack
                intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK)
                startActivity(intent)
                finish()
            }
        }
        binding.drawerLayout.closeDrawer(GravityCompat.START)
        return true
    }

    fun updateNavigationUserDetails(user: User, readBoardsList : Boolean) {
        mUserName = user.name

        val image = binding.navView.getHeaderView(0).findViewById<CircleImageView>(R.id.iv_user_image)
        Glide.with(this).load(user.image).centerCrop().placeholder(R.drawable.ic_user_place_holder).into(image)

        binding.navView.getHeaderView(0).findViewById<TextView>(R.id.tv_username).text = user.name

        if (readBoardsList) {
            showProgressDialog("Please wait...")
            Firestore().getBoardsList(this)
        }
    }
}