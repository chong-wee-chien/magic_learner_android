package com.magiclearner.ui.auth

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInAccount
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.google.android.gms.tasks.Task
import com.google.android.material.snackbar.Snackbar
import com.magiclearner.R
import com.magiclearner.databinding.ActivityLoginBinding
import com.magiclearner.ui.profile.ParentSettingsActivity
import com.magiclearner.viewmodel.LoginViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()
    private lateinit var googleSignInClient: GoogleSignInClient

    companion object {
        private const val RC_SIGN_IN = 9001
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        setupClickListeners()
        observeViewModel()
    }

    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestEmail()
            .build()
        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun setupClickListeners() {
        binding.btnBack.setOnClickListener {
            finish()
        }

        binding.btnGoogleSignIn.setOnClickListener {
            signInWithGoogle()
        }

        binding.btnAppleSignIn.setOnClickListener {
            showComingSoonMessage("Apple Sign-In")
        }

        binding.btnLoginWithCode.setOnClickListener {
            showComingSoonMessage("Login with Code")
        }

        binding.tvForgotPassword.setOnClickListener {
            showComingSoonMessage("Forgot Password")
        }
    }

    private fun observeViewModel() {
        viewModel.authState.observe(this) { state ->
            when (state) {
                is LoginViewModel.AuthState.Loading -> {
                    binding.progressBar.visibility = View.VISIBLE
                    setButtonsEnabled(false)
                }
                is LoginViewModel.AuthState.Success -> {
                    binding.progressBar.visibility = View.GONE
                    navigateToParentSettings()
                }
                is LoginViewModel.AuthState.Error -> {
                    binding.progressBar.visibility = View.GONE
                    setButtonsEnabled(true)
                    showError(state.message)
                }
                is LoginViewModel.AuthState.Idle -> {
                    binding.progressBar.visibility = View.GONE
                    setButtonsEnabled(true)
                }
            }
        }
    }

    private fun signInWithGoogle() {
        val signInIntent = googleSignInClient.signInIntent
        startActivityForResult(signInIntent, RC_SIGN_IN)
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        if (requestCode == RC_SIGN_IN) {
            val task: Task<GoogleSignInAccount> = GoogleSignIn.getSignedInAccountFromIntent(data)
            try {
                val account = task.getResult(ApiException::class.java)
                account?.let {
                    viewModel.handleGoogleSignIn(it.id ?: "", it.displayName ?: "", it.email ?: "", it.photoUrl?.toString())
                }
            } catch (e: ApiException) {
                showError("Google Sign-In failed: ${e.message}")
            }
        }
    }

    private fun navigateToParentSettings() {
        val intent = Intent(this, ParentSettingsActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    private fun setButtonsEnabled(enabled: Boolean) {
        binding.btnGoogleSignIn.isEnabled = enabled
        binding.btnAppleSignIn.isEnabled = enabled
        binding.btnLoginWithCode.isEnabled = enabled
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG).show()
    }

    private fun showComingSoonMessage(feature: String) {
        Snackbar.make(binding.root, "$feature coming soon!", Snackbar.LENGTH_SHORT).show()
    }
}
