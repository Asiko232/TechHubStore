package com.asylan.techhub.ui.splash

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.asylan.techhub.R
import com.asylan.techhub.databinding.FragmentSplashBinding

class SplashFragment : Fragment() {

    private var _binding: FragmentSplashBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSplashBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            if (isAdded && view != null) {
                try {
                    val prefs = requireContext().getSharedPreferences("techhub_prefs", Context.MODE_PRIVATE)
                    val isLoggedIn = prefs.getBoolean("is_logged_in", false)

                    if (isLoggedIn) {
                        findNavController().navigate(R.id.action_splash_to_home)
                    } else {
                        findNavController().navigate(R.id.action_splash_to_auth)
                    }
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }, 1200)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
