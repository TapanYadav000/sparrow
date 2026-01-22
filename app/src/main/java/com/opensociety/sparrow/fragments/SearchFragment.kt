package com.opensociety.sparrow.fragments

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.opensociety.sparrow.Models.UserSearchViewModel
import com.opensociety.sparrow.adapters.SearchAdapter
import com.opensociety.sparrow.databinding.FragmentSearchBinding
import androidx.lifecycle.Observer
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SearchFragment : Fragment() {

    private lateinit var viewModel: UserSearchViewModel
    private lateinit var adapter: SearchAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val binding: FragmentSearchBinding = FragmentSearchBinding.inflate(
            inflater, container, false
        )

        // Initialize ViewModel using HiltViewModel
        viewModel = ViewModelProvider(this).get(UserSearchViewModel::class.java)

        adapter = SearchAdapter(requireContext(), emptyList()) // Initialize with an empty list

        binding.rv.adapter = adapter
        binding.rv.layoutManager = LinearLayoutManager(requireContext())

        // Observe LiveData from ViewModel
        viewModel.userProfiles.observe(viewLifecycleOwner, Observer { profiles ->
            Log.d("SearchFragment", "Observing user profiles. Profiles: $profiles")
            adapter.userList = profiles
            adapter.notifyDataSetChanged()
        })

        // Add TextWatcher to searchView
        binding.searchView.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}

            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                val username = s.toString().trim()
                if (username.isNotEmpty()) {
                    searchUser(username)
                } else {
                    adapter.userList = emptyList() // Clear the list if the search query is empty
                    adapter.notifyDataSetChanged()
                }
            }

            override fun afterTextChanged(s: Editable?) {}
        })


        return binding.root
    }

    private fun searchUser(username: String) {
        Log.d("SearchFragment", "searchUser called with username: $username")
        viewModel.searchUser(username)
    }
}






