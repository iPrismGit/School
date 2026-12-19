package com.iprism.school.interfaces

import com.iprism.school.model.trainingsessions.TrainingSessionsItem

interface OnSessionClickListener {

    fun onSessionClick(trainingSessionsItem: TrainingSessionsItem)
}