package com.opensociety.sparrow.fragments

import androidx.fragment.app.Fragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OthersProfileFragment : Fragment() {
//
//    @Inject
//    lateinit var apiUtils: ApiUtils
//
//    private lateinit var viewPager: ViewPager2
//    private lateinit var profilePagerAdapter: OthersProfilePagerAdapter
//
//    override fun onCreateView(
//        inflater: LayoutInflater, container: ViewGroup?,
//        savedInstanceState: Bundle?
//    ): View? {
//        val view = inflater.inflate(R.layout.fragment_profile, container, false)
//
//        viewPager = view.findViewById(R.id.viewPager)
//        profilePagerAdapter = OthersProfilePagerAdapter(this)
//        viewPager.adapter = profilePagerAdapter
//
//        val username = arguments?.getString("username") ?: ""
//        if (username.isNotEmpty()) {
//            // Fetch and update profile data for the given username
//            fetchProfileData(username)
//        } else {
//            Toast.makeText(requireContext(), "Username not provided", Toast.LENGTH_SHORT).show()
//        }
//
//        return view
//    }
//
//    private fun fetchProfileData(username: String) {
//        viewLifecycleOwner.lifecycleScope.launch {
//            try {
//                val profileData = apiUtils.fetchOtherUserProfileData(username)
//                updateProfileUI(profileData.profile.data)
//                profilePagerAdapter.setPhotoUrls(profileData.profile.data.photosUrl)
//            } catch (e: Exception) {
//                Log.e("OthersProfileFragment", "Error: ${e.message}")
//                Toast.makeText(requireContext(), "Failed to fetch profile data", Toast.LENGTH_SHORT).show()
//            }
//        }
//    }
//
//    private fun updateProfileUI(profileDetails: ProfileDetails) {
//        view?.findViewById<ImageView>(R.id.profile_image)?.let {
//            Glide.with(it.context).load(profileDetails.mainPhotoUrl).into(it)
//        }
//        view?.findViewById<TextView>(R.id.name)?.text = profileDetails.name
//        view?.findViewById<TextView>(R.id.bio)?.text = profileDetails.bio
//        view?.findViewById<TextView>(R.id.college)?.text = profileDetails.college.collegeName
//        view?.findViewById<TextView>(R.id.interest)?.text = profileDetails.interest.toString()
//    }
}

