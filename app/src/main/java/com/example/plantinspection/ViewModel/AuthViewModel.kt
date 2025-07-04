package com.example.plantinspection.ViewModel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.ktx.firestore
import com.google.firebase.ktx.Firebase

class AuthViewModel : ViewModel() {

    private val auth: FirebaseAuth = FirebaseAuth.getInstance()
    private val firestore = Firebase.firestore

    private val _authState = MutableLiveData<AuthState>()
    val authState: LiveData<AuthState> = _authState

    private val _userRole = MutableLiveData<String?>()
    val userRole: LiveData<String?> = _userRole

    init {
        checkAuthStatus()
    }

    fun checkAuthStatus() {
        if (auth.currentUser == null) {
            _authState.value = AuthState.Unauthenticated
        } else {
            _authState.value = AuthState.Authenticated
            fetchUserRole() // Automatically fetch role if already logged in
        }
    }

    fun login(email: String, password: String) {
        if (email.isEmpty() || password.isEmpty()) {
            _authState.value = AuthState.Error("Email or password can't be empty")
            return
        }
        _authState.value = AuthState.Loading
        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    _authState.value = AuthState.Authenticated
                    fetchUserRole()
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Something went wrong")
                }
            }
    }

    //  Accepts 'role' as parameter and stores it in Firestore
    fun signup(name:String,email: String, password: String, role: String) {
        if (email.isEmpty() || password.isEmpty() || name.isEmpty()) {
            _authState.value = AuthState.Error("Email or password can't be empty")
            return
        }

        _authState.value = AuthState.Loading

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val uid = auth.currentUser?.uid
                    val userData = mapOf(
                        "name" to name,
                        "email" to email,
                        "role" to role
                    )

                    val collectionName = if (role == "admin") "admins" else "users"

                    firestore.collection(collectionName).document(uid!!)
                        .set(userData)
                        .addOnSuccessListener {
                            _authState.value = AuthState.Authenticated
                            _userRole.value = role
                        }
                        .addOnFailureListener { e ->
                            _authState.value = AuthState.Error("Signup succeeded but Firestore failed: ${e.message}")
                        }
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Something went wrong")
                }
            }
    }


    fun fetchUserRole() {
        val uid = auth.currentUser?.uid ?: return

        // First try 'admins'
        firestore.collection("admins").document(uid).get()
            .addOnSuccessListener { adminDoc ->
                if (adminDoc.exists()) {
                    _userRole.value = "admin"
                } else {
                    // 🔍 Then try 'users'
                    firestore.collection("users").document(uid).get()
                        .addOnSuccessListener { userDoc ->
                            if (userDoc.exists()) {
                                _userRole.value = "user"
                            } else {
                                _authState.value = AuthState.Error("User role not found in Firestore.")
                            }
                        }
                        .addOnFailureListener {
                            _authState.value = AuthState.Error("Failed to fetch user role: ${it.message}")
                        }
                }
            }
            .addOnFailureListener {
                _authState.value = AuthState.Error("Failed to fetch user role: ${it.message}")
            }
    }


    fun signout() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
        _userRole.value = null
    }
}

sealed class AuthState {
    object Authenticated : AuthState()
    object Unauthenticated : AuthState()
    object Loading : AuthState()
    data class Error(val message: String) : AuthState()
}
