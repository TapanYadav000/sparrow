package com.opensociety.sparrow.onboard

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.databinding.adapters.ViewBindingAdapter.setPadding
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.flexbox.FlexWrap
import com.google.android.flexbox.FlexboxLayout
import com.google.android.flexbox.JustifyContent
import com.google.gson.Gson
import com.opensociety.sparrow.Models.UploadProfileRequest
import com.opensociety.sparrow.R
import com.opensociety.sparrow.api.ApiService
import com.opensociety.sparrow.databinding.FragmentGetPersonalityBinding
import com.opensociety.sparrow.databinding.FragmentInterestBinding
import com.opensociety.sparrow.databinding.FragmentLoveLangBinding
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import javax.inject.Inject


@AndroidEntryPoint
class InterestFragment : Fragment() {
    private lateinit var binding: FragmentInterestBinding
    private val viewModel: SignUpViewModel by activityViewModels()

    private lateinit var selectedInterests: MutableList<String>
    private val interestsMap = mapOf(
        "Music" to listOf("Bollywood","Indie", "Punjabi", "Sufi","Lo-fi", "Ghazals", "Carnatic", "Devotional", "Folk", "Trap", "EDM", "Retro"),
        "Fashion" to listOf("Party Wear","Streetwear", "Traditional Indian Wear", "Vintage", "High Fashion",  "Western Fashion", "Casual", "Ethnic Wear", "Fusion Fashion"),
        "Fitness" to listOf("Gym", "Yoga", "Running", "Bodybuilding","Dance", "Zumba", "Martial Arts"),
        "Gaming" to listOf("Mobile", "Console", "PC", "Esports", "Multiplayer Games", "Strategy Games"),
        "Pets" to listOf("Dogs", "Cats", "Birds", "Exotic Pets", "Fish", "Puppies", "Cats & Kittens", "Pet Care"),
        "Food" to listOf("Fast Food", "Street Food","Italian", "Mexican", "Sushi", "Vegetarian", "Desserts", "BBQ"),
        "Movies" to listOf("Romantic","Action", "Comedy", "Drama", "Horror", "Sci-Fi",  "Documentary", "Animated"),
        "Books" to listOf( "Fantasy", "Fiction", "Non-fiction", "Mystery", "Biography","Science Fiction", "Self-Help", "Poetry"),
        "Sports" to listOf("Football","Cricket","Basketball", "Tennis", "Yoga", "Running", "Swimming", "Baseball"),
        "Art" to listOf("Painting", "Photography", "Sculpture", "Street Art", "Graffiti", "Drawing", "Design", "Traditional Indian Art", "Modern Art", "Madhubani", "Warli Art", "Abstract Art"),
        "Travel" to listOf("Beach", "Mountains", "City Tours", "Adventure", "Road Trips", "Cultural Exploration", "Nature"),
        "Technology" to listOf("AI", "Software Development", "Gaming", "Robotics", "VR", "AR", "Coding", "Blockchain"),
        "Cars & Bikes" to listOf("Cars", "Motorbikes", "Bike Rides", "Car Modifications", "Electric Vehicles", "Road Trips", "Sports Cars", "Classic Cars"),
        "Photography" to listOf("Photography", "Street Photography", "Landscape", "Portraits", "Travel Photography", "Food Photography", "Event Photography", "Wedding Photography")
    )


    @Inject
    lateinit var apiService: ApiService
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        selectedInterests = mutableListOf()
        Log.d("InterestFragment", "onCreate: Fragment created")
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        Log.d("InterestFragment", "onCreateView: Inflating view")
        binding = FragmentInterestBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View, savedInstanceState: Bundle?
    ) {
        Log.d("InterestFragment", "onViewCreated: View created")
        val interestsContainer = view.findViewById<LinearLayout>(R.id.interestsContainer)

        // Dynamically create buttons for each category and its interests
        interestsMap.forEach { (category, interests) ->
            Log.d("InterestFragment", "Adding category: $category")
            // Add category title
            val categoryTitle = TextView(context).apply {
                text = category
                textSize = 18f
                setTypeface(null, Typeface.BOLD)
                setTextColor(Color.WHITE)
            }
            interestsContainer.addView(categoryTitle)

            // Create FlexboxLayout for interests
            val flexboxLayout = FlexboxLayout(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                )
                justifyContent = JustifyContent.FLEX_START
                flexWrap = FlexWrap.WRAP
            }

            interests.forEach { interest ->
                Log.d("InterestFragment", "Adding interest: $interest")
                val button = Button(context).apply {
                    text = interest
                    setBackgroundResource(R.drawable.interest_background)

                        layoutParams = FlexboxLayout.LayoutParams(
                            FlexboxLayout.LayoutParams.WRAP_CONTENT,
                                    FlexboxLayout.LayoutParams.WRAP_CONTENT
                        ).apply {
                            marginEnd = 16
                            bottomMargin = 16
                        }
                    setOnClickListener {
                            toggleInterest(interest)
                            toggleButtonAppearance(this)
                        Log.d(
                            "InterestFragment",
                            "Toggled interest: $interest. Current selected: $selectedInterests"
                        )
                    }
                }
                flexboxLayout.addView(button)
            }
            interestsContainer.addView(flexboxLayout)
        }

        // Continue Button Action
       binding.nextButton.setOnClickListener {
            Log.d("InterestFragment", "Continue button clicked")
           // Check if the user has selected at least 3 interests
           if (selectedInterests.size < 3) {
               // Show a message prompting the user to select at least 3 interests
               Toast.makeText(requireContext(), "Select at least 3 Interests\uD83E\uDD0D", Toast.LENGTH_SHORT).show()
           } else {
            // Save selected interests before navigating to the next step
            saveInterests(selectedInterests)
            // Fetch all the user data stored in preferences
            val profileData = fetchUserProfileData()

            Log.d("InterestFragment", "Fetched profile data: $profileData")
            uploadProfileData(profileData)
        }
       }
    }

    private fun toggleInterest(interest: String) {
        if (selectedInterests.contains(interest)) {
            selectedInterests.remove(interest)
        } else {
            selectedInterests.add(interest)
        }
    }

    private fun toggleButtonAppearance(button: Button) {
        if (selectedInterests.contains(button.text.toString())) {
            button.setBackgroundResource(R.drawable.interest_selected_background)
            button.setTextColor(ContextCompat.getColor(button.context, android.R.color.white)) // Set text color to white
        } else {
            button.setBackgroundResource(R.drawable.interest_background)
            button.setTextColor(ContextCompat.getColor(button.context, android.R.color.black)) // Set text color to black or default
        }
    }

    private fun saveInterests(interests: List<String>) {
        val jsonString = Gson().toJson(interests)
        Log.d("InterestFragment", "Saving interests: $jsonString")
        PreferencesHelper.saveData(requireContext(), "user_interests", jsonString)

    }

    private fun fetchUserProfileData(): UploadProfileRequest {
        // Fetch all required data from preferences
        val name = PreferencesHelper.getData(requireContext(), "user_name") ?: ""
        val bio = PreferencesHelper.getData(requireContext(), "user_bio") ?: ""
        val dob = PreferencesHelper.getData(requireContext(), "user_dob") ?: ""
        val gender = PreferencesHelper.getData(requireContext(), "user_gender") ?: ""
        val orientation = PreferencesHelper.getData(requireContext(), "user_orientation") ?: ""
        val lovelang = PreferencesHelper.getData(requireContext(), "user_lovelang") ?: ""
        val personality = PreferencesHelper.getData(requireContext(), "user_personality") ?: ""
        val interestsJson = PreferencesHelper.getData(requireContext(), "user_interests") ?: "[]"
        val interests = Gson().fromJson(interestsJson, Array<String>::class.java).toList()

        Log.d("InterestFragment", "Profile data fetched: name=$name, interests=$interests")

        return UploadProfileRequest(
            name = name,
            bio = bio,
            dob = dob,
            gender = gender,
            lovelang = lovelang,
            interest = interests,
            personality = personality,
            orientation = orientation
        )
    }

    private fun uploadProfileData(profileData: UploadProfileRequest) {
        Log.d("InterestFragment", "Uploading profile data: $profileData")
        // Make an API call to upload the profile data
        GlobalScope.launch(Dispatchers.Main) {
            try {
                val response = apiService.createProfile(profileData)

                Log.d(
                    "InterestFragment",
                    "API call made to createProfile. Response Code: ${response.code()}"
                )
                if (response.isSuccessful) {
                    Log.d("InterestFragment", "Profile upload successful: ${response.body()}")
                    val sharedPreferences = requireContext().getSharedPreferences(
                        "app_preferences",
                        Context.MODE_PRIVATE
                    )
                    sharedPreferences.edit().putString("last_visited_fragment", "interestFragment")
                        .apply()
                    sharedPreferences.edit().putBoolean("interestsUploaded", true).apply()
                    // Successfully uploaded the profile, navigate to the next fragment
                    findNavController().navigate(R.id.action_interestFragment_to_getCollegeFragment)
                } else {
                    val errorBody = response.errorBody()?.string()
                    Log.e(
                        "InterestFragment",
                        "Profile upload failed. Code: ${response.code()}, Error Body: $errorBody"
                    )
                    // Handle failure (e.g., show error message)
                    Toast.makeText(
                        requireContext(),
                        "Please give it another shot.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } catch (e: Exception) {
                Log.e("InterestFragment", "Error uploading profile data: ${e.message}", e)
                Toast.makeText(
                    requireContext(),
                    "Please give it another shot.",
                    Toast.LENGTH_SHORT
                ).show()
                // Handle error
//                Toast.makeText(requireContext(), "Error: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
//    private fun navigateToGetPhotoFragment() {
//        val fragmentTransaction = parentFragmentManager.beginTransaction()
//        fragmentTransaction.replace(R.id.fragmentRegister, GetCollegeFragment())
//        fragmentTransaction.addToBackStack(null)
//        fragmentTransaction.commit()
//    }




