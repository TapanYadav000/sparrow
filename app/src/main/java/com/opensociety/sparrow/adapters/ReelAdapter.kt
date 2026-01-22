package com.opensociety.sparrow.adapters

import com.opensociety.sparrow.Models.ReelPostData

import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.PopupMenu
import android.widget.TextView
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.RecyclerView
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.ReelDgBinding
import com.opensociety.sparrow.home.ReportRequest
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.opensociety.sparrow.fragments.UserProfileData
import com.squareup.picasso.Picasso
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException
import javax.inject.Inject

class ReelAdapter @Inject constructor(
    private val context: Context,
    private var reelList: List<UserProfileData>,
    private val apiService: ApiService,
    private val lifecycleOwner: LifecycleOwner,
    private val onUsernameClick: (String) -> Unit

) : RecyclerView.Adapter<ReelAdapter.ViewHolder>() {
    inner class ViewHolder(var binding: ReelDgBinding) : RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ReelDgBinding.inflate(LayoutInflater.from(context), parent, false)
        return ViewHolder(binding)
    }

    override fun getItemCount(): Int = reelList.size

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val userProfileData = reelList[position]  // Updated to use UserProfileData
        val profile = userProfileData.data  // Accessing ReelPostData from UserProfileData


        if (profile != null) {
            // Bind profile data if it exists
//            holder.binding.caption.text = profile.bio ?: "No bio available"
//            holder.binding.interest.text = profile.interest.joinToString(", ")
            holder.binding.username.text = profile.name

            holder.binding.college.text = profile.collegeName

            if (!profile.mainPhotoUrl.isNullOrEmpty()) {
                Picasso.get().load(profile.mainPhotoUrl).into(holder.binding.imageView)
            } else {
                // Load a placeholder image if the URL is empty
                holder.binding.imageView.setImageResource(R.drawable.placeholder_image)
            }
            holder.binding.progressBar.visibility = View.GONE

            holder.binding.username.setOnClickListener {
                // Pass the id to the activity
                onUsernameClick(reelList[position].id)
            }

            /*holder.binding.shareBtn.setOnClickListener {
                Log.d(
                    "ReelAdapter",
                    "Share button clicked for profile ID: ${reelList[position].id}"
                )
                shareImage(reelList[position].id)
            }*/

           /* holder.binding.messageBtn.setOnClickListener {
                onMessageClick(reelList[position].id)
            }

            holder.binding.likeBtn.setOnClickListener {
                onLikeClick(userProfileData, holder.binding.likeBtn)
            }*/

            holder.binding.moreBtn.setOnClickListener { view ->
                showPopupMenu(view, userProfileData.id, profile.mainPhotoUrl ?: "")
            }
        } else {
            Log.e("ReelAdapter", "Profile data is null at position: $position")
//            holder.binding.caption.text = "No profile data available"
            holder.binding.progressBar.visibility = View.GONE
            // You can also set some default or empty values here if needed
        }
    }

    private fun showPopupMenu(view: View, profileId: String, mainPhotoUrl: String) {
        val popupMenu = PopupMenu(context, view)
        popupMenu.menuInflater.inflate(R.menu.reel_post_menu, popupMenu.menu)

        // Set up menu item click listeners
        popupMenu.setOnMenuItemClickListener { menuItem ->
            when (menuItem.itemId) {
                R.id.menu_report_post -> {
                    Log.d("ReelAdapter", "Report Post clicked for profile ID: $profileId")
                    showReportBottomSheet(profileId, mainPhotoUrl)
                    true
                }

                R.id.menu_dating_suggestion -> {
                    Log.d("ReelAdapter", "Dating Suggestion clicked for profile ID: $profileId")
                    // Handle Dating Suggestion action
                    true
                }

                R.id.menu_request -> {
                    Log.d("ReelAdapter", "Request clicked for profile ID: $profileId")
                    // Handle Request action
                    true
                }

                else -> false
            }
        }

        // Show the popup menu
        popupMenu.show()
    }

    private fun showReportBottomSheet(reportedUserId: String, postId: String) {
        val bottomSheetDialog = BottomSheetDialog(context)
        val bottomSheetView =
            LayoutInflater.from(context).inflate(R.layout.report_bottom_sheet, null)

        bottomSheetDialog.setContentView(bottomSheetView)

        bottomSheetView.findViewById<TextView>(R.id.report_reason_inappropriate)
            .setOnClickListener {
                submitReport(reportedUserId, postId, "It's inappropriate")
                bottomSheetDialog.dismiss()
            }

        bottomSheetView.findViewById<TextView>(R.id.report_reason_spam).setOnClickListener {
            submitReport(reportedUserId, postId, "It's spam")
            bottomSheetDialog.dismiss()
        }

        bottomSheetView.findViewById<TextView>(R.id.report_reason_violence).setOnClickListener {
            submitReport(reportedUserId, postId, "Violence or threat")
            bottomSheetDialog.dismiss()
        }

        bottomSheetView.findViewById<TextView>(R.id.report_reason_other).setOnClickListener {
            submitReport(reportedUserId, postId, "Other")
            bottomSheetDialog.dismiss()
        }

        bottomSheetDialog.show()
    }

    private fun submitReport(reportedUserId: String, postId: String, reason: String) {
        Log.d(
            "ReelAdapter",
            "Submitting report for reportedUserId: $reportedUserId, postId: $postId, Reason: $reason"
        )

        lifecycleOwner.lifecycleScope.launch {
            try {
                val reportRequest = ReportRequest(
                    reportedUserId = reportedUserId,
                    reason = reason,
                    details = "",
                    postId = postId
                )

                val response = apiService.submitReport(reportRequest)
                if (response.isSuccessful) {
                    Log.d("ReelAdapter", "Report submitted successfully")
                } else {
                    Log.e(
                        "ReelAdapter",
                        "Failed to submit report: ${response.errorBody()?.string()}"
                    )
                }
            } catch (e: IOException) {
                Log.e("ReelAdapter", "IOException: ${e.message}")
            } catch (e: HttpException) {
                Log.e("ReelAdapter", "HttpException: ${e.message}")
            }
        }
    }

    fun updateReelList(newReelList: List<UserProfileData>) {  // Updated to use UserProfileData
        reelList = newReelList
        notifyDataSetChanged()
    }

/*    private fun shareImage(profileId: String) {
        // Construct the deep link manually
        val deepLinkUri =
            Uri.parse("https://sparrow.theopensociety.in/userprofile?username=$profileId")

        // Log the constructed deep link
        Log.d("ReelAdapter", "Deep link created: $deepLinkUri")

        // Create an intent to share the link
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out this profile: $deepLinkUri")
        }
        context.startActivity(Intent.createChooser(shareIntent, "Share via"))
    }*/

}




