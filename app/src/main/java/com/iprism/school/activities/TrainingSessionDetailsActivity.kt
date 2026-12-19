package com.iprism.school.activities

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.transition.Visibility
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
        copyLink()
        joinMeeting()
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
                meetingLl.visibility = View.GONE
                trainingStatusTxt.text = "Completed"
                trainingStatusTxt.setTextColor(trainingStatusTxt.resources.getColor(R.color.light_green))
            } else {
                meetingLl.visibility = View.VISIBLE
                trainingStatusTxt.text = "Ongoing"
                trainingStatusTxt.setTextColor(trainingStatusTxt.context.resources.getColor(R.color.blue))
            }
        }
    }

    private fun copyLink() {
        binding.copyLinkBtn.setOnClickListener {
            copyMeetingLink("https://meet.google.com/knk-ajnd-evj")
        }
    }

    private fun joinMeeting() {
        binding.joinMeetingBtn.setOnClickListener {
            joinMeeting("https://meet.google.com/knk-ajnd-evj")
        }
    }

    private fun copyMeetingLink(link: String) {
        if (link.isBlank()) {
            Toast.makeText(this, "Meeting link not available", Toast.LENGTH_SHORT).show()
            return
        }

        val clipboard = getSystemService(Context.CLIPBOARD_SERVICE)
                as ClipboardManager

        val clip = ClipData.newPlainText("Meeting Link", link)
        clipboard.setPrimaryClip(clip)

        Toast.makeText(this, "Link copied successfully", Toast.LENGTH_SHORT).show()
    }

    private fun joinMeeting(link: String) {
        if (link.isBlank()) {
            Toast.makeText(this, "Meeting link not available", Toast.LENGTH_SHORT).show()
            return
        }

        try {
            val meetingUrl = if (
                link.startsWith("https://", true) ||
                link.startsWith("http://", true)
            ) link else "https://$link"

            val intent = Intent(Intent.ACTION_VIEW, Uri.parse(meetingUrl))
            startActivity(intent)

        } catch (e: ActivityNotFoundException) {
            Toast.makeText(
                this,
                "No browser or meeting app installed",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to join meeting",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}