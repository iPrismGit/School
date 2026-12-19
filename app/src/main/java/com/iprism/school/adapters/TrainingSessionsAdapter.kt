package com.iprism.school.adapters

import android.annotation.SuppressLint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.iprism.school.R
import com.iprism.school.databinding.ItemLoadingBinding
import com.iprism.school.databinding.TrainingSessionItemBinding
import com.iprism.school.interfaces.OnFeeStudentClickListener
import com.iprism.school.interfaces.OnSessionClickListener
import com.iprism.school.model.trainingsessions.TrainingSessionsItem
import com.iprism.school.viewholders.ItemLoadingViewHolder
import com.iprism.school.viewholders.TrainingSessionViewHolder

class TrainingSessionsAdapter(var bookings: ArrayList<TrainingSessionsItem?>) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {


    private lateinit var listener: OnSessionClickListener

    fun setupListener(listener: OnSessionClickListener){
        this.listener = listener
    }


    companion object {
        private const val VIEW_TYPE_ITEM = 1
        private const val VIEW_TYPE_LOADING = 0
    }

    override fun getItemViewType(position: Int): Int {
        return if (bookings[position] == null) VIEW_TYPE_LOADING else VIEW_TYPE_ITEM
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val binding = TrainingSessionItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        val itemLoadingBinding = ItemLoadingBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return if (viewType == VIEW_TYPE_ITEM) {
            TrainingSessionViewHolder(binding)
        } else {
            ItemLoadingViewHolder(itemLoadingBinding)
        }
    }

    @SuppressLint("SetTextI18n")
    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        if (holder is TrainingSessionViewHolder) {
            val trainingSession = bookings[position]!!
            holder.binding.apply {
                tvTrainingTitle.text = trainingSession.catId.replaceFirstChar { it.uppercase() } + " Training"
                if (trainingSession.trainingType.equals("offline", true)) {
                    ivTrainingType.setImageResource(R.drawable.location_img)
                    tvTrainingType.text = "Offline Training"
                } else {
                    ivTrainingType.setImageResource(R.drawable.meeting)
                    tvTrainingType.text = "Online Training"
                }
                tvDateRange.text = trainingSession.fromDate + " - " + bookings[position]!!.toDate
                tvTime.text = trainingSession.time
                tvSessionId.text = "Branch ID: " + trainingSession.id
                if (trainingSession.sessionStatus.equals("completed", true)) {
                    tvStatus.text = "Completed"
                    tvStatus.setTextColor(tvStatus.context.resources.getColor(R.color.light_green))
                } else {
                    tvStatus.text = "Ongoing"
                    tvStatus.setTextColor(tvStatus.context.resources.getColor(R.color.blue))
                }
                root.setOnClickListener(View.OnClickListener {
                    listener.onSessionClick(trainingSession)
                })
            }
        }
    }

    override fun getItemCount(): Int {
        return bookings.size
    }

    fun showLoadingFooter() {
        bookings.add(null)
        notifyItemInserted(bookings.size - 1)
    }

    fun removeLoadingFooter() {
        val index = bookings.indexOf(null)
        if (index != -1) {
            bookings.removeAt(index)
            notifyItemRemoved(index)
        }
    }
}