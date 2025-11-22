package com.example.nursedoctorconnect.ui.auth

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.nursedoctorconnect.R
import com.example.nursedoctorconnect.ui.dashboard.DashboardActivity
import com.example.nursedoctorconnect.utils.BiometricPromptManager
import com.example.nursedoctorconnect.utils.PrefManager

class SplashFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        Handler(Looper.getMainLooper()).postDelayed({
            checkLoginStatus()
        }, 2000)
    }

    private fun checkLoginStatus() {
        val prefManager = PrefManager(requireContext())
        if (prefManager.isLoggedIn()) {
            showBiometricPrompt()
        } else {
            findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
        }
    }

    private fun showBiometricPrompt() {
        val biometricManager = BiometricPromptManager(requireActivity())
        biometricManager.showPrompt(
            onSuccess = {
                val intent = Intent(requireActivity(), DashboardActivity::class.java)
                startActivity(intent)
                requireActivity().finish()
            },
            onFailed = { errorMessage ->
                                findNavController().navigate(R.id.action_splashFragment_to_loginFragment)
            }
        )
    }
}