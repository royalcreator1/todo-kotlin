package com.todo.app.data.keka.models

import com.google.gson.annotations.SerializedName

data class KekaGoal(
    @SerializedName("id")
    val id: String,
    @SerializedName("title")
    val title: String,
    @SerializedName("description")
    val description: String? = null,
    @SerializedName("status")
    val status: String? = null,
    @SerializedName("progress")
    val progress: Double? = null,
    @SerializedName("dueDate")
    val dueDate: String? = null,
    @SerializedName("createdDate")
    val createdDate: String? = null,
    @SerializedName("owner")
    val owner: KekaUser? = null
)

data class KekaUser(
    @SerializedName("id")
    val id: String,
    @SerializedName("name")
    val name: String,
    @SerializedName("email")
    val email: String
)

data class KekaGoalsResponse(
    @SerializedName("data")
    val data: List<KekaGoal>? = null,
    @SerializedName("message")
    val message: String? = null,
    @SerializedName("status")
    val status: String? = null
)

