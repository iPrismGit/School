package com.iprism.school.model.trainingsessions

import com.google.gson.annotations.SerializedName

data class TrainingSessionsApiResponse(

	@field:SerializedName("response")
	val response: Response,

	@field:SerializedName("message")
	val message: String,

	@field:SerializedName("status")
	val status: Boolean
)

data class Pagination(

	@field:SerializedName("limit")
	val limit: Int,

	@field:SerializedName("total_pages")
	val totalPages: List<TotalPagesItem?>,

	@field:SerializedName("current_page")
	val currentPage: Int
)

data class Response(

	@field:SerializedName("pagination")
	val pagination: Pagination,

	@field:SerializedName("training_sessions")
	val trainingSessions: ArrayList<TrainingSessionsItem?>
)

data class TotalPagesItem(

	@field:SerializedName("page")
	val page: Int
)

data class TrainingSessionsItem(

	@field:SerializedName("from_date")
	val fromDate: String,

	@field:SerializedName("to_date")
	val toDate: String,

	@field:SerializedName("branch_id")
	val branchId: String,

	@field:SerializedName("cat_id")
	val catId: String,

	@field:SerializedName("link")
	val link: String,

	@field:SerializedName("description")
	val description: String,

	@field:SerializedName("training_type")
	val trainingType: String,

	@field:SerializedName("id")
	val id: String,

	@field:SerializedName("time")
	val time: String,

	@field:SerializedName("session_status")
	val sessionStatus: String
) : java.io.Serializable
