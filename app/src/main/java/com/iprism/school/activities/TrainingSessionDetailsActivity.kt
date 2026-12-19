package com.iprism.school.activities

import android.annotation.SuppressLint
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.iprism.school.R
import com.iprism.school.databinding.ActivityTrainingSessionDetailsBinding
import com.iprism.school.model.trainingsessions.TrainingSessionsItem

class TrainingSessionDetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTrainingSessionDetailsBinding

    private var sessionDetails: TrainingSessionsItem? =  null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityTrainingSessionDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        if (intent.hasExtra("sessionDetails")) {
            sessionDetails = intent.getSerializableExtra("sessionDetails") as TrainingSessionsItem
            showDetails()
        }
        handleBack()
    }

    private fun handleBack() {
        binding.backIv.setOnClickListener {
            finish()
        }
    }

    @SuppressLint("SetTextI18n")
    private fun showDetails() {
        binding.apply {
            if (sessionDetails!!.trainingType.equals("offline", true)) {
                trainingModeIv.setImageResource(R.drawable.location_img)
                trainingModeTxt.text = "Offline Training"
            } else {
                trainingModeIv.setImageResource(R.drawable.meeting)
                trainingModeTxt.text = "Online Training"
            }
            trainingPeriodTxt.text = sessionDetails!!.fromDate + " - " + sessionDetails!!.toDate
            descriptionTxt.text = sessionDetails!!.description
            sessionTimeTxt.text = sessionDetails!!.time
            if (sessionDetails!!.sessionStatus.equals("completed", true)) {
                trainingStatusTxt.text = "Completed"
                trainingStatusTxt.setTextColor(trainingStatusTxt.resources.getColor(R.color.light_green))
            } else {
                trainingStatusTxt.text = "Ongoing"
                trainingStatusTxt.setTextColor(trainingStatusTxt.context.resources.getColor(R.color.blue))
            }
        }
    }
}