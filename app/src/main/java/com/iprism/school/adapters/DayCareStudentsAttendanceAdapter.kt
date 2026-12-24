
package com.iprism.school.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.iprism.school.R
import com.iprism.school.databinding.AttendanceItemBinding
import com.iprism.school.databinding.ItemLoadingBinding
import com.iprism.school.interfaces.OnDayCareStudentClickListener
import com.iprism.school.model.daycare.SelectedStudent
import com.iprism.school.model.daycare.Student
import com.iprism.school.utils.Constants
import com.iprism.school.viewholders.ItemLoadingViewHolder

class DayCareStudentsAttendanceAdapter(
    private val students: ArrayList<Student?>
) : RecyclerView.Adapter<RecyclerView.ViewHolder>() {

    var attendanceStatus: String = ""

    private var listener: OnDayCareStudentClickListener? = null

    private val selectedStudents = mutableSetOf<Int>()

    fun setupListener(listener: OnDayCareStudentClickListener) {
        this.listener = listener
    }

    /**
     * Sends only currently selected student IDs to Activity.
     */
    private fun notifySelection(type: String = "single") {
        listener?.onSelectionChanged(
            ArrayList(
                selectedStudents.map { SelectedStudent(it) }
            ),
            type
        )
    }

    /**
     * Set default selected students based on attendance status.
     */
    fun addPresentStudents(newStudents: List<Student?>) {

        newStudents.filterNotNull().forEach { student ->

            when {
                attendanceStatus.equals("attendance_not_given", true) -> {
                    // Select all students by default.
                    selectedStudents.add(student.id)
                }

                attendanceStatus.equals("attendance_given", true) -> {
                    // Select only students whose attendance is present.
                    if (student.attendance_status.equals("present", true)) {
                        selectedStudents.add(student.id)
                    }
                }
            }
        }

        // Sync selected students with Activity.
        notifySelection("single")
    }

    inner class DayCareStudentAttendanceViewHolder(
        val binding: AttendanceItemBinding
    ) : RecyclerView.ViewHolder(binding.root)

    companion object {
        private const val VIEW_TYPE_ITEM = 1
        private const val VIEW_TYPE_LOADING = 0
    }

    override fun getItemViewType(position: Int): Int {
        return if (students[position] == null) {
            VIEW_TYPE_LOADING
        } else {
            VIEW_TYPE_ITEM
        }
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): RecyclerView.ViewHolder {

        return if (viewType == VIEW_TYPE_ITEM) {

            val binding = AttendanceItemBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

            DayCareStudentAttendanceViewHolder(binding)

        } else {

            val itemLoadingBinding = ItemLoadingBinding.inflate(
                LayoutInflater.from(parent.context),
                parent,
                false
            )

            ItemLoadingViewHolder(itemLoadingBinding)
        }
    }

    override fun onBindViewHolder(
        holder: RecyclerView.ViewHolder,
        position: Int
    ) {

        if (holder is DayCareStudentAttendanceViewHolder) {

            val student = students[position] ?: return
            val context = holder.itemView.context

            holder.binding.apply {

                textView49.text =
                    "${student.first_name} ${student.middle_name} ${student.last_name}"

                // Load student image.
                if (student.child_image.isNotEmpty()) {

                    Glide.with(context)
                        .load(Constants.IMAGES_URL + student.child_image)
                        .error(R.drawable.cartoon_img)
                        .into(imageView17)

                } else {
                    imageView17.setImageResource(R.drawable.cartoon_img)
                }

                // Set selection image.
                val isSelected = selectedStudents.contains(student.id)

                if (isSelected) {
                    imageView21.setImageResource(R.drawable.present_img)
                } else {
                    imageView21.setImageResource(
                        R.drawable.attendance_un_select_img
                    )
                }

                // Handle student selection.
                root.setOnClickListener {

                    if (selectedStudents.contains(student.id)) {
                        selectedStudents.remove(student.id)
                    } else {
                        selectedStudents.add(student.id)
                    }

                    // Send only currently selected IDs.
                    notifySelection("single")

                    val adapterPosition = holder.adapterPosition

                    if (adapterPosition != RecyclerView.NO_POSITION) {
                        notifyItemChanged(adapterPosition)
                    }
                }
            }
        }
    }

    override fun getItemCount(): Int = students.size

    /**
     * Select all students.
     * Available when attendance is not given.
     */
    fun selectAll() {

        if (attendanceStatus.equals("attendance_not_given", true)) {

            selectedStudents.clear()

            students.filterNotNull().forEach { student ->
                selectedStudents.add(student.id)
            }

            notifyDataSetChanged()

            notifySelection("all")
        }
    }

    /**
     * Clear all selected students.
     */
    fun clearAll() {

        if (attendanceStatus.equals("attendance_not_given", true)) {

            selectedStudents.clear()

            notifyDataSetChanged()

            notifySelection("clear")
        }
    }

    /**
     * Add pagination loading footer.
     */
    fun showLoadingFooter() {
        students.add(null)
        notifyItemInserted(students.size - 1)
    }

    /**
     * Remove pagination loading footer.
     */
    fun removeLoadingFooter() {

        val index = students.indexOf(null)

        if (index != -1) {
            students.removeAt(index)
            notifyItemRemoved(index)
        }
    }

    /**
     * Reset student selection.
     */
    fun resetSelection() {
        selectedStudents.clear()
        notifyDataSetChanged()
    }

    /**
     * Get currently selected student IDs.
     */
    fun getSelectedStudents(): Set<Int> {
        return selectedStudents.toSet()
    }
}
