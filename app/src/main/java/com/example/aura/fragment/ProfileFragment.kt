package com.example.aura.fragment

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.aura.R
import com.example.aura.adapter.DashboardRecyclerAdapter
import com.example.aura.model.Profile

class ProfileFragment : Fragment() {

    lateinit var recyclerDashboard: RecyclerView
    lateinit var layoutManager: RecyclerView.LayoutManager
    lateinit var recyclerAdapter: DashboardRecyclerAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view=inflater.inflate(R.layout.fragment_profile, container, false)
        val preferences = requireContext().getSharedPreferences("UserPrefs", Context.MODE_PRIVATE)
        val profileList = arrayListOf(
            Profile("Name: ${preferences.getString("NAME", "Not provided")}", R.drawable.women, R.color.name),
            Profile("Mobile No: ${preferences.getString("MOBILE", "Not provided")}", R.drawable.phone, R.color.mobile),
            Profile("Email Id: ${preferences.getString("USERNAME", "Not provided")}", R.drawable.email, R.color.email),
            Profile("Blood Group: Not provided", R.drawable.blood, R.color.blood)
        )
        recyclerDashboard=view.findViewById(R.id.recyclerDashboard)
        layoutManager= LinearLayoutManager(activity)
        recyclerAdapter=DashboardRecyclerAdapter(activity as Context, profileList)
        recyclerDashboard.adapter=recyclerAdapter
        recyclerDashboard.layoutManager=layoutManager
        recyclerDashboard.addItemDecoration(DividerItemDecoration(recyclerDashboard.context,(layoutManager as LinearLayoutManager).orientation))
        return view
    }
}
