package com.iprism.school.activities

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.util.Log
import android.view.View
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.LinearLayoutManager
import com.iprism.school.adapters.LinksAdapter
import com.iprism.school.adapters.PlannerDetailsAdapter
import com.iprism.school.base.BaseActivity
import com.iprism.school.databinding.ActivityPlannerDetailsBinding
import com.iprism.school.interfaces.LinkClickListener
import com.iprism.school.interfaces.OnPlannerClickListener
import com.iprism.school.model.plannersandresources.Link
import com.iprism.school.model.plannersandresources.Pdf
import com.iprism.school.model.plannersandresources.PlannersAndResourcesApiRequest
import com.iprism.school.repositories.PlannersRepository
import com.iprism.school.utils.ToastUtils
import com.iprism.school.utils.UiState
import com.iprism.school.utils.User
import com.iprism.school.utils.hideProgress
import com.iprism.school.utils.showProgress
import com.iprism.school.viewModels.PLannersAndResourcesViewModel
import com.iprism.school.viewModels.ViewModelFactory

class PlannerDetailsActivity : BaseActivity() {

    private lateinit var binding: ActivityPlannerDetailsBinding
    private lateinit var plannersViewModel: PLannersAndResourcesViewModel
    private var category = ""
    private var id = ""
    private var classId = ""
    private var subject = ""
    private var subCategory = ""
    private var description = ""
    private var links: ArrayList<Link>? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPlannerDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
        category = intent.getStringExtra("category").toString()
        id = intent.getStringExtra("id").toString()
        classId = intent.getStringExtra("classId").toString()
        subject = intent.getStringExtra("subject").toString()
        subCategory = intent.getStringExtra("subCategory").toString()
        description = intent.getStringExtra("description").toString()
        links = intent.getSerializableExtra("links") as? ArrayList<Link>
        Log.d("links", links.toString())
        setupData()
        handleBack()
        initViewModel()
        observePlannerDetailsResponse()
        val request = PlannersAndResourcesApiRequest(
            userDetails[User.ACADEMIC_YEAR_ID].toString(),
            userDetails[User.SCHOOL_ID].toString(),
            "",
            1,
            id,
            userDetails[User.ID].toString(),
            "planner_images",
            classId
        )
        plannersViewModel.fetchPlannerDetails(request)
        Log.d("PlannerDetailsRequest", request.toString())
        if (links.isNullOrEmpty()) {
            binding.linksLl.visibility = View.GONE
        } else {
            binding.linksLl.visibility = View.VISIBLE
            setupLinks(links!!)
        }
    }

    private fun initViewModel() {
        val plannersRepository = PlannersRepository(this)
        val plannersFactory = ViewModelFactory { PLannersAndResourcesViewModel(plannersRepository) }
        plannersViewModel =
            ViewModelProvider(this, plannersFactory)[PLannersAndResourcesViewModel::class.java]
    }

    private fun observePlannerDetailsResponse() {
        plannersViewModel.plannerDetailsResponse.observe(this) { result ->
            when (result) {
                is UiState.Loading -> {
                    binding.progress.showProgress()
                    binding.noDataTxt.visibility = View.GONE
                }

                is UiState.Success -> {
                    binding.progress.hideProgress()
                    if (result.data.pdfs.isNotEmpty()) {
                        setupPlannerDetailsAdapter(result.data.pdfs)
                        binding.plannersRv.visibility = View.VISIBLE
                        binding.noDataTxt.visibility = View.GONE
                    } else {
                        binding.plannersRv.visibility = View.GONE
                        binding.noDataTxt.visibility = View.VISIBLE
                    }
                }

                is UiState.Error -> {
                    binding.progress.hideProgress()
                    binding.plannersRv.visibility = View.GONE
                    binding.noDataTxt.visibility = View.VISIBLE
                    ToastUtils.showErrorCustomToast(this, result.message)
                }
            }
        }
    }

    private fun setupPlannerDetailsAdapter(pdfs: List<Pdf>) {
        val plannerDetailsAdapter = PlannerDetailsAdapter(this, pdfs)
        binding.plannersRv.adapter = plannerDetailsAdapter
        val gridLayoutManager = GridLayoutManager(this, 2)
        binding.plannersRv.layoutManager = gridLayoutManager
        plannerDetailsAdapter.setupListener(object : OnPlannerClickListener {
            override fun onCategoryClick(id: String, catName: String) {

            }

            override fun onViewClick(pdfUrl: String) {
                if (pdfUrl.endsWith(".pdf")) {
                    val intent = Intent(this@PlannerDetailsActivity, PdfViewActivity::class.java)
                    intent.putExtra("pdfUrl", pdfUrl)
                    startActivity(intent)
                } else {
                    val intent = Intent(this@PlannerDetailsActivity, ViewImageActivity::class.java)
                    intent.putExtra("EventImage", pdfUrl)
                    intent.putExtra("EventName", "Review")
                    startActivity(intent)
                }
            }
        })
    }

    private fun setupLinks(links: ArrayList<Link>) {
        val linksAdapter = LinksAdapter(links)
        binding.linksRv.adapter = linksAdapter
        val gridLayoutManager = LinearLayoutManager(this, LinearLayoutManager.HORIZONTAL, false)
        binding.linksRv.layoutManager = gridLayoutManager
        linksAdapter.setupListener(object : LinkClickListener {
            override fun onLinkClick(link: String) {
                openLink(link)
            }
        })
    }

    private fun handleBack() {
        binding.backIv.setOnClickListener { view ->
            finish()
        }
    }

    private fun setupData() {
        binding.titleTxt.text = subject
        if (description.isEmpty()) {
            binding.messageTxt.text = "N/A"
        } else {
            binding.messageTxt.text = description
        }
    }

    private fun openLink(link: String) {
        if (link.isBlank()) {
            Toast.makeText(this, " Link not available", Toast.LENGTH_SHORT).show()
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
                "No supported app installed",
                Toast.LENGTH_LONG
            ).show()
        } catch (e: Exception) {
            Toast.makeText(
                this,
                "Unable to open Link",
                Toast.LENGTH_SHORT
            ).show()
        }
    }
}