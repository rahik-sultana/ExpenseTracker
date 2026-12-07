package com.example.expensetracker

import android.app.Activity
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton

class ProfileFragment : Fragment() {

    private lateinit var ivProfileImage: ImageView
    private lateinit var tvProfileInitials: TextView
    private lateinit var tvAccountStatus: TextView
    private lateinit var etProfileName: EditText
    private lateinit var btnRemovePhoto: TextView
    private lateinit var btnProfileGoogleSignIn: MaterialButton
    private lateinit var btnResetProfile: MaterialButton
    private lateinit var rowCloudSync: View
    private lateinit var dividerCloudSync: View

    private val pickImageLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            UserManager.saveProfileImageUri(requireContext(), uri.toString())
            updateProfileAvatar(uri.toString())
            Toast.makeText(requireContext(), "Profile picture updated", Toast.LENGTH_SHORT).show()
        }
    }

    private val googleSignInLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            AuthManager.handleSignInResult(
                context = requireContext(),
                data = result.data,
                onSuccess = { user ->
                    val name = UserManager.getUserName(requireContext()).ifEmpty { user.displayName ?: "" }
                    etProfileName.setText(name)
                    updateInitials(name)
                    updateAuthUI()
                    Toast.makeText(requireContext(), "Signed in! Syncing data...", Toast.LENGTH_SHORT).show()
                    CloudSyncManager.syncNow(requireContext()) { ok, msg ->
                        if (isAdded) {
                            Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                        }
                    }
                },
                onError = { msg ->
                    if (isAdded) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
                }
            )
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_profile, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        view.applySystemBarInsets()

        ivProfileImage = view.findViewById(R.id.ivProfileImage)
        tvProfileInitials = view.findViewById(R.id.tvProfileInitials)
        tvAccountStatus = view.findViewById(R.id.tvAccountStatus)
        etProfileName = view.findViewById(R.id.etProfileName)
        btnRemovePhoto = view.findViewById(R.id.btnRemovePhoto)
        btnProfileGoogleSignIn = view.findViewById(R.id.btnProfileGoogleSignIn)
        btnResetProfile = view.findViewById(R.id.btnResetProfile)
        rowCloudSync = view.findViewById(R.id.rowCloudSync)
        dividerCloudSync = view.findViewById(R.id.dividerCloudSync)

        val fabChangePhoto = view.findViewById<FloatingActionButton>(R.id.fabChangePhoto)
        val btnSaveProfileName = view.findViewById<MaterialButton>(R.id.btnSaveProfileName)
        val btnProfileThemeToggle = view.findViewById<TextView>(R.id.btnProfileThemeToggle)
        val rowMonthlyBudget = view.findViewById<View>(R.id.rowMonthlyBudget)
        val tvProfileBudgetValue = view.findViewById<TextView>(R.id.tvProfileBudgetValue)

        // Theme toggle
        val isDark = UserManager.isDarkMode(requireContext())
        btnProfileThemeToggle.text = if (isDark) "🌙 Dark" else "☀️ Light"
        btnProfileThemeToggle.setOnClickListener {
            UserManager.setDarkMode(requireContext(), !isDark)
        }

        // Monthly budget dialog
        fun updateBudgetLabel() {
            val budget = UserManager.getMonthlyBudget(requireContext())
            tvProfileBudgetValue.text = "${Format.taka(budget)} ›"
        }
        updateBudgetLabel()

        rowMonthlyBudget.setOnClickListener {
            val input = EditText(requireContext()).apply {
                inputType = InputType.TYPE_CLASS_NUMBER
                setText(UserManager.getMonthlyBudget(requireContext()).toString())
                setSelection(text.length)
                setPadding(48, 32, 48, 24)
            }
            AlertDialog.Builder(requireContext())
                .setTitle("Monthly budget (BDT)")
                .setView(input)
                .setPositiveButton("Save") { _, _ ->
                    val newBudget = input.text.toString().trim().toLongOrNull()
                    if (newBudget != null && newBudget > 0) {
                        UserManager.saveMonthlyBudget(requireContext(), newBudget)
                        updateBudgetLabel()
                        CloudSyncManager.saveProfile(UserManager.getUserName(requireContext()), newBudget)
                        Toast.makeText(requireContext(), "Budget updated", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(requireContext(), "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        }

        // Populate current user info
        val currentName = UserManager.getUserName(requireContext())
        etProfileName.setText(currentName)
        updateProfileAvatar(UserManager.getProfileImageUri(requireContext()))
        updateAuthUI()

        fabChangePhoto.setOnClickListener { pickImageLauncher.launch("image/*") }

        btnRemovePhoto.setOnClickListener {
            UserManager.saveProfileImageUri(requireContext(), null)
            updateProfileAvatar(null)
            Toast.makeText(requireContext(), "Photo removed", Toast.LENGTH_SHORT).show()
        }

        btnSaveProfileName.setOnClickListener {
            val updatedName = etProfileName.text.toString().trim()
            if (updatedName.isEmpty()) {
                etProfileName.error = "Name cannot be empty"
                etProfileName.requestFocus()
                return@setOnClickListener
            }

            UserManager.saveUserName(requireContext(), updatedName)
            updateInitials(updatedName)
            CloudSyncManager.saveProfile(updatedName, UserManager.getMonthlyBudget(requireContext()))
            Toast.makeText(requireContext(), "Profile name saved!", Toast.LENGTH_SHORT).show()
        }

        btnProfileGoogleSignIn.setOnClickListener {
            googleSignInLauncher.launch(AuthManager.signInIntent(requireActivity()))
        }

        rowCloudSync.setOnClickListener {
            Toast.makeText(requireContext(), "Syncing with cloud...", Toast.LENGTH_SHORT).show()
            CloudSyncManager.syncNow(requireContext()) { _, msg ->
                if (isAdded) Toast.makeText(requireContext(), msg, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun updateAuthUI() {
        val user = AuthManager.currentUser()
        if (user != null) {
            val email = user.email ?: "Connected"
            tvAccountStatus.text = "$email · Cloud Sync On"
            btnProfileGoogleSignIn.visibility = View.GONE
            rowCloudSync.visibility = View.VISIBLE
            dividerCloudSync.visibility = View.VISIBLE
            btnResetProfile.text = "Log Out"
            btnResetProfile.setOnClickListener { confirmLogOut() }
        } else {
            tvAccountStatus.text = "Offline Mode · Guest"
            btnProfileGoogleSignIn.visibility = View.VISIBLE
            rowCloudSync.visibility = View.GONE
            dividerCloudSync.visibility = View.GONE
            btnResetProfile.text = "Reset Profile"
            btnResetProfile.setOnClickListener { confirmReset() }
        }
    }

    private fun confirmLogOut() {
        AlertDialog.Builder(requireContext())
            .setTitle("Log Out?")
            .setMessage("You will be signed out of Google. Your local transactions will stay on this device.")
            .setPositiveButton("Log Out") { _, _ ->
                AuthManager.signOut(requireContext()) {
                    if (isAdded) {
                        updateAuthUI()
                        Toast.makeText(requireContext(), "Logged out", Toast.LENGTH_SHORT).show()
                    }
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun confirmReset() {
        AlertDialog.Builder(requireContext())
            .setTitle("Reset Profile?")
            .setMessage("This will clear your name, photo, and all saved transactions on this device.")
            .setPositiveButton("Reset") { _, _ ->
                TransactionRepository.clearAll(requireContext())
                UserManager.resetUserData(requireContext())
                Toast.makeText(requireContext(), "Profile reset. Returning to onboarding...", Toast.LENGTH_SHORT).show()

                val intent = Intent(requireContext(), WelcomeActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                requireActivity().finish()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun updateProfileAvatar(uriString: String?) {
        val name = UserManager.getUserName(requireContext())
        if (!uriString.isNullOrEmpty()) {
            try {
                ivProfileImage.setImageURI(Uri.parse(uriString))
                ivProfileImage.visibility = View.VISIBLE
                tvProfileInitials.visibility = View.GONE
                btnRemovePhoto.visibility = View.VISIBLE
                return
            } catch (_: Exception) {
            }
        }

        ivProfileImage.visibility = View.GONE
        tvProfileInitials.visibility = View.VISIBLE
        btnRemovePhoto.visibility = View.GONE
        updateInitials(name)
    }

    private fun updateInitials(name: String) {
        val initials = name.split(" ")
            .filter { it.isNotEmpty() }
            .take(2)
            .joinToString("") { it.first().uppercase() }
        tvProfileInitials.text = initials.ifEmpty { "ET" }
    }
}
