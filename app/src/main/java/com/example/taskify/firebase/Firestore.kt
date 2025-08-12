package com.example.taskify.firebase

import android.app.Activity
import android.util.Log
import android.widget.Toast
import com.example.taskify.Activity.CardDetailsActivity
import com.example.taskify.Activity.CreateBoardActivity
import com.example.taskify.Activity.MainActivity
import com.example.taskify.Activity.MembersActivity
import com.example.taskify.Activity.MyProfileActivity
import com.example.taskify.Activity.SignInActivity
import com.example.taskify.Activity.SignUpActivity
import com.example.taskify.Activity.TaskListActivity
import com.example.taskify.models.Board
import com.example.taskify.models.Card
import com.example.taskify.models.User
import com.example.taskify.utils.CONSTANTS
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore

class Firestore {
    val db = Firebase.firestore

    // Save the users information in the firestore database
    fun registerUser(activity : SignUpActivity, userInfo : User) {
        db.collection("Users")
            .document(getUserId())
            .set(userInfo)
            .addOnSuccessListener {
                activity.userRegisteredSuccess()
            }
    }

    fun addUpdateTaskList(activity : Activity, board: Board) {
        val taskListHashMap = HashMap<String, Any>()
        taskListHashMap[CONSTANTS.TASK_LIST] = board.taskList

        db.collection("Boards")
            .document(board.documentId)
            .update(taskListHashMap)
            .addOnSuccessListener {
                Log.e("TAGY", "Task list updateed successfully")
                if (activity is TaskListActivity) {
                    activity.addUpdateTaskListSuccess()
                } else if (activity is CardDetailsActivity) {
                    activity.addUpdateTaskListSuccess()
                }
            }.addOnFailureListener {
                if (activity is TaskListActivity) {
                    activity.hideProgressDialog()
                } else if (activity is CardDetailsActivity) {
                    activity.hideProgressDialog()
                }
                Log.e("TAGY", "Error while creating a board")
            }
    }

    fun getBoardsList(activity : MainActivity) {
        db.collection("Boards")
            // Check in Boards collection,
            // This query fetches only the boards where the current user's
            // UID is present in the assignedTo array.
            .whereArrayContains("assignedTo", getUserId())
            .get()
            .addOnSuccessListener { document ->
                val boardsList : ArrayList<Board> = ArrayList()
                for (i in document.documents) {
                    val board = i.toObject(Board::class.java)!!
                    board.documentId = i.id
                    boardsList.add(board)
                }
                activity.populateBoardsListToUI(boardsList)
            }.addOnFailureListener {
                activity.hideProgressDialog()
            }
    }

    // Get the board details from the firestore database
    fun getBoardDetails(activity : TaskListActivity, documentId : String) {
        db.collection("Boards")
            .document(documentId)
            .get()
            .addOnSuccessListener { document ->
                val board = document.toObject(Board::class.java)!!
                board.documentId = document.id
                activity.boardDetails(board)
            }.addOnFailureListener {
                activity.hideProgressDialog()
            }
    }

    // Saving the information of the board in the firestore database
    fun createBoard(activity : CreateBoardActivity, board : Board) {
        db.collection("Boards")
            .document()
            .set(board, SetOptions.merge()) // merge if the data already exists
            .addOnSuccessListener {
                Toast.makeText(activity, "Board created successfully", Toast.LENGTH_SHORT).show()
                activity.boardCreatedSuccessfully()
            }.addOnFailureListener {
                activity.hideProgressDialog()
                Toast.makeText(activity, "Error while creating the board", Toast.LENGTH_SHORT).show()
            }
    }

    fun getAssignedMembersListDetails(activity : Activity , assignedTo : ArrayList<String>) {
        db.collection("Users")
            // retrieve only those user documents where the id field matches any value in the assignedTo list.
            .whereIn("id", assignedTo)
            .get()
            .addOnSuccessListener { document ->
                val usersList : ArrayList<User> = ArrayList()
                for (i in document.documents) {
                    val user = i.toObject(User::class.java)!!
                    usersList.add(user)
                }
                if (activity is MembersActivity) {
                    activity.setUpMembersList(usersList)
                } else if (activity is TaskListActivity) {
                    activity.boardMembersDetailsList(usersList)
                }
            }.addOnFailureListener {
                if (activity is MembersActivity) {
                    activity.hideProgressDialog()
                } else if (activity is TaskListActivity) {
                    activity.hideProgressDialog()
                }
            }
    }

    // Get the current user id
    fun getUserId() : String {
        var currentUser = Firebase.auth.currentUser
        var currentUserId = ""
        if (currentUser != null) {
            currentUserId = currentUser.uid
        }
        return currentUserId
    }

    // After signin, get the user information from the firestore database
    fun loadUserData(activity : Activity, readBoardsList : Boolean = false) {
        db.collection("Users")
            .document(getUserId())
            .get()
            .addOnSuccessListener {
                val loggedInUser = it.toObject(User::class.java)

                when(activity) {
                    is SignInActivity -> {
                        if (loggedInUser != null) {
                            activity.signInSuccess(loggedInUser)
                        } else {
                            activity.hideProgressDialog()
                        }
                    }
                    is MainActivity -> {
                        if (loggedInUser != null) {
                            activity.updateNavigationUserDetails(loggedInUser, readBoardsList)
                        }
                    }
                    is MyProfileActivity -> {
                        if (loggedInUser != null) {
                            activity.setUserDataInUI(loggedInUser)
                        }
                    }
                }
            }.addOnFailureListener {
                when(activity) {
                    is SignInActivity -> {
                        activity.hideProgressDialog()
                    }
                    is MainActivity -> {
                        activity.hideProgressDialog()
                    }
                }
            }
    }

    // Update the user profile data in the database
    fun updateUserProfileData(activity : MyProfileActivity, userHashMap : HashMap<String, Any>) {
        db.collection("Users")
            .document(getUserId())
            .update(userHashMap)
            .addOnSuccessListener {
                Log.e(activity.javaClass.simpleName, "Profile Data updated successfully!")
                Toast.makeText(activity, "Profile updated successfully!", Toast.LENGTH_SHORT).show()
                activity.profileUpdateSuccess()
            }.addOnFailureListener { e ->
                activity.hideProgressDialog()

                Log.e(activity.javaClass.simpleName, "Error while updating profile.", e)
                Toast.makeText(activity, "Error while updating profile.", Toast.LENGTH_SHORT).show()
            }
    }

    // This function only checks if that email is present in the database
    fun getMemberDetails(activity : MembersActivity, email : String) {
        db.collection("Users")
            .whereEqualTo("email", email)
            .get()
            .addOnSuccessListener { document ->
                if (document.documents.size > 0) {
                    val user = document.documents[0].toObject(User::class.java)!!
                    activity.memberDetails(user)
                } else {
                    activity.hideProgressDialog()
                    activity.showError("No such member found.")
                }
            }.addOnFailureListener {
                activity.hideProgressDialog()
            }
    }

    // This function will add that email
    fun assignMemberToBoard(activity : MembersActivity, board : Board, user : User) {
        activity.showProgressDialog("Please wait...")

        val assignedToHashMap = HashMap<String, Any>()
        assignedToHashMap["assignedTo"] = board.assignedTo

        db.collection(CONSTANTS.BOARDS)
            .document(board.documentId)
            .update(assignedToHashMap)
            .addOnSuccessListener {
                activity.memberAssignSuccess(user)
            }.addOnFailureListener {
                activity.hideProgressDialog()
            }
    }
}