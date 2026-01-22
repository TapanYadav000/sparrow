package com.opensociety.sparrow.fragments

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.opensociety.sparrow.adapters.UserPostPagerAdapter
import com.opensociety.sparrow.databinding.FragmentUserPostViewerBinding
import com.opensociety.sparrow.profilemodels.PostData
import dagger.hilt.android.AndroidEntryPoint
import java.io.Serializable

@AndroidEntryPoint
class UserPostViewerFragment : Fragment() {

    private var _binding: FragmentUserPostViewerBinding? = null
    private val binding get() = _binding!!
    private lateinit var photoAdapter: UserPostPagerAdapter
    private var photoList: List<PostData> = emptyList()
    private var initialPosition: Int = 0

    companion object {
        private const val ARG_PHOTOS = "photos"
        private const val ARG_POSITION = "position"

        fun newInstance(photos: List<PostData>, position: Int): UserPostViewerFragment {
            val fragment = UserPostViewerFragment()
            val args = Bundle().apply {
                putSerializable(ARG_PHOTOS, ArrayList(photos) as Serializable)
                putInt(ARG_POSITION, position)
            }
            fragment.arguments = args
            return fragment
        }
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View? {
        _binding = FragmentUserPostViewerBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        arguments?.let {
            @Suppress("UNCHECKED_CAST")
            photoList = it.getSerializable(ARG_PHOTOS) as? List<PostData> ?: emptyList()
            initialPosition = it.getInt(ARG_POSITION, 0)
        }

        photoAdapter = UserPostPagerAdapter(photoList)
        binding.viewPager.adapter = photoAdapter
        binding.viewPager.setCurrentItem(initialPosition, false)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}




