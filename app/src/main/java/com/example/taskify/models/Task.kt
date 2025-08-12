package com.example.taskify.models

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class Task(
    var title : String = "",
    var createdBy : String = "",
    var cards : ArrayList<Card> = ArrayList(),
//    var taskList : ArrayList<TaskList> = ArrayList(),
//    var boardId : String = "",
//    var assignedTo : ArrayList<String> = ArrayList(),
//    var documentId : String = "",
//    var image : String = "",
//    var taskListPosition : Int = -1,
//    var createdByUserId : String = "",
//    var assignedToUserId : ArrayList<String> = ArrayList(),
//    var selectedMembers : ArrayList<User> = ArrayList(),
//    var labelColor : String = "",
//    var dueDate : Long = 0,
//    var description : String = "",
//    var subTasks : ArrayList<String> = ArrayList(),
//    var cardListPosition : Int = -1,
//    var id : String = ""
) : Parcelable
