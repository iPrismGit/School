package com.iprism.school.fragments

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout
import com.iprism.school.R
import com.iprism.school.activities.TrainingSessionDetailsActivity
import com.iprism.school.adapters.TrainingSessionsAdapter
import com.iprism.school.databinding.FragmentCompletedTrainingSessionsBinding
import com.iprism.school.databinding.FragmentOngoingTrainingSessionsBinding
import com.iprism.school.interfaces.OnSessionClickListener
import com.iprism.school.model.trainingsessions.TrainingSessionsItem
import com.iprism.school.model.trainingsessions.TrainingSessionsRequest
import com.iprism.school.repositories.TrainingSessionsRepository
import com.iprism.school.utils.UiState
import com.iprism.school.utils.User
import com.iprism.school.utils.getUserDetails
import com.iprism.school.utils.hideProgress
import com.iprism.school.utils.showProgress
import com.iprism.school.viewModels.TrainingSessionViewModel
import com.iprism.school.viewModels.ViewModelFactory


class CompletedTrainingSessionsFragment : Fragment() {

    private lateinit var binding: FragmentCompletedTrainingSessionsBinding
    private lateinit var viewModel: TrainingSessionViewModel
    private lateinit var bookingsAdapter: TrainingSessionsAdapter
    private var isLoading = false
    private var isLastPage = false
    private var currentPage = 1
    private var bookings = mutableListOf<TrainingSessionsItem?>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        binding = FragmentCompletedTrainingSessionsBinding.inflate(layoutInflater)
        setUpBookings()
        initViewModel()
        observeResponse()
        fetchBookings()
        refreshBookings()
        return binding.root
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun refreshBookings() {
        binding.refresh.setOnRefreshListener(SwipeRefreshLayout.OnRefreshListener {
            currentPage = 1
            isLastPage = false
            bookings.clear()
            bookingsAdapter.notifyDataSetChanged()
            fetchBookings()
            binding.refresh.isRefreshing = false
        })
    }

    private fun setUpBookings() {
        bookingsAdapter = TrainingSessionsAdapter(bookings as ArrayList<TrainingSessionsItem?>)
        val linearLayoutManager = LinearLayoutManager(requireContext())
        binding.bookingsRv.apply {
            layoutManager = linearLayoutManager
            adapter = bookingsAdapter
            addOnScrollListener(object : RecyclerView.OnScrollListener() {
                override fun onScrolled(recyclerView: RecyclerView, dx: Int, dy: Int) {
                    super.onScrolled(recyclerView, dx, dy)
                    val visibleItemCount = linearLayoutManager.childCount
                    val totalItemCount = linearLayoutManager.itemCount
                    val firstVisibleItemPosition =
                        linearLayoutManager.findFirstVisibleItemPosition()
                    if (!isLoading && !isLastPage) {
                        if ((visibleItemCount + firstVisibleItemPosition) >= totalItemCount && firstVisibleItemPosition >= 0) {
                            loadMoreBookings()
                        }
                    }
                }
            })
        }
        bookingsAdapter.setupListener(object :
            OnSessionClickListener {
            override fun onSessionClick(trainingSessionsItem: TrainingSessionsItem) {
                val intent = Intent(requireContext(), TrainingSessionDetailsActivity::class.java)
                intent.putExtra("sessionDetails", trainingSessionsItem)
                startActivity(intent)
            }
        })
    }

    private fun initViewModel() {
        val repository = TrainingSessionsRepository(requireContext())
        val factory = ViewModelFactory { TrainingSessionViewModel(repository) }
        viewModel = ViewModelProvider(this, factory)[TrainingSessionViewModel::class.java]
    }

    @SuppressLint("NotifyDataSetChanged")
    private fun observeResponse() {
        viewModel.response.observe(viewLifecycleOwner) { result ->
            when (result) {
                is UiState.Loading -> {
                    if (currentPage == 1) {
                        binding.progress.showProgress()
                        binding.noDataLl.visibility = View.GONE
                    }
                }

                is UiState.Success -> {
                    binding.progress.hideProgress()
                    binding.noDataLl.visibility = View.GONE
                    isLoading = false
                    bookingsAdapter.removeLoadingFooter()
                    val newBookings = result.data.response.trainingSessions
                    if (newBookings.isNotEmpty()) {
                        bookings.addAll(newBookings)
                        bookingsAdapter.notifyDataSetChanged()
                        if (result.data.response.pagination.totalPages.size == currentPage) {
                            isLastPage = true
                        }
                    }
                }

                is UiState.Error -> {
                    binding.progress.hideProgress()
                    isLoading = false
                    bookingsAdapter.removeLoadingFooter()
                    if (result.message.equals("no data found", true)) {
                        binding.noDataLl.visibility = View.VISIBLE
                    }
                }
            }
        }
    }

    private fun fetchBookings() {
        val userDetails = requireContext().getUserDetails()
        val request = TrainingSessionsRequest(userDetails[User.SCHOOL_ID].toString(), userDetails[User.ID]!!, "completed", currentPage)
        NetworkRetryHelper.checkAndCallWithRetry(requireContext(), request) { req ->
            viewModel.fetchTrainingSessions(req)
        }
        Log.d("requestLoading", request.toString())
    }

    private fun loadMoreBookings() {
        isLoading = true
        currentPage += 1
        bookingsAdapter.showLoadingFooter()
        fetchBookings()
    }
}