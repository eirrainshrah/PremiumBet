package com.sports.premium.bet.fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.sports.premium.bet.R
import com.sports.premium.bet.adapter.SportCardAdapter
import com.sports.premium.bet.data.DataProvider
import com.sports.premium.bet.databinding.FragmentHomeBinding

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val sports = DataProvider.getSports()
        val adapter = SportCardAdapter(sports) { index ->
            val bundle = Bundle().apply { putInt("sportIndex", index) }
            findNavController().navigate(R.id.action_home_to_sportLeague, bundle)
        }

        binding.sportsRecycler.layoutManager = LinearLayoutManager(requireContext())
        binding.sportsRecycler.adapter = adapter

        binding.toolbar.setOnMenuItemClickListener { item ->
            if (item.itemId == R.id.action_settings) {
                findNavController().navigate(R.id.action_home_to_settings)
                true
            } else false
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
