package com.opensociety.sparrow.fragments

import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.GridLayoutManager
import com.opensociety.sparrow.GridSpacingItemDecoration
import com.opensociety.sparrow.Models.UserPostReel
import com.opensociety.sparrow.R
import com.opensociety.sparrow.adapters.UserProfileAdapter
import com.opensociety.sparrow.databinding.FragmentUserLikesBinding
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class UserLikesFragment : Fragment() {

    private var _binding: FragmentUserLikesBinding? = null
    private val binding get() = _binding!!
    private lateinit var likesAdapter: UserProfileAdapter
    private var likes: List<UserPostReel> = emptyList()

    companion object {
        private const val ARG_LIKES = "likes"

        fun newInstance(likes: List<UserPostReel>): UserLikesFragment {
            val fragment = UserLikesFragment()
            val args = Bundle()
            args.putParcelableArrayList(ARG_LIKES, ArrayList(likes))
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentUserLikesBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val spanCount = 3
        val spacing = resources.getDimensionPixelSize(R.dimen.grid_item_margin)
        val includeEdge = false
        binding.likesRecyclerView.layoutManager = GridLayoutManager(requireContext(), spanCount)
        binding.likesRecyclerView.addItemDecoration(GridSpacingItemDecoration(spanCount, spacing, includeEdge))

        likes = arguments?.getParcelableArrayList<UserPostReel>(ARG_LIKES) ?: emptyList()

//        likesAdapter = UserProfileAdapter(likes) { position ->
//            val fragment = UserPostViewerFragment.newInstance(likes, position)
//            parentFragmentManager.beginTransaction()
//                .replace(R.id.fragment_profile_container, fragment)
//                .addToBackStack(null)
//                .commit()
//        }

        binding.likesRecyclerView.adapter = likesAdapter

        Log.d("UserLikesFragment", "Likes loaded successfully with ${likes.size} items")
    }

    fun updateLikes(newLikes: List<UserPostReel>) {
//        likes = newLikes
//        likesAdapter.updatePosts(likes)
        Log.d("UserLikesFragment", "Updated likes with ${likes.size} items")
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}













