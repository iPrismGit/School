package com.iprism.school.model.trainingsessions

import com.google.gson.annotations.SerializedName

data class TrainingSessionsRequest(

	@field:SerializedName("branch_id")
	val branchId: String,

	@field:SerializedName("user_id")
	val userId: String,

	@field:SerializedName("view_type")
	val viewType: String,

	@field:SerializedName("page")
	val page: Int
)
