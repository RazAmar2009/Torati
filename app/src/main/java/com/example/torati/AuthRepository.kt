package com.example.torati

import android.util.Patterns
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await

/**
 * What the user typed in "אימייל או מספר טלפון".
 * Firebase email/password login needs an email, so a phone number
 * gets a hidden made-up email (e.g. 0501234567@phone.torati.app).
 */
data class LoginId(val email: String?, val phone: String?) {
    val authEmail: String get() = email ?: "$phone@$PHONE_DOMAIN"

    companion object {
        private const val PHONE_DOMAIN = "phone.torati.app"

        fun parse(input: String): LoginId? {
            val text = input.trim()
            if (Patterns.EMAIL_ADDRESS.matcher(text).matches()) {
                return LoginId(email = text.lowercase(), phone = null)
            }
            val looksLikePhone = text.isNotEmpty() && text.all { it.isDigit() || it in "+-() " }
            var digits = text.filter { it.isDigit() }
            if (digits.startsWith("972")) digits = "0" + digits.removePrefix("972") // +972 50... -> 050...
            return if (looksLikePhone && digits.length in 9..15) LoginId(email = null, phone = digits) else null
        }
    }
}

class AuthRepository {
    private val auth = FirebaseAuth.getInstance()
    private val users = FirebaseFirestore.getInstance().collection("users")

    val currentUser: FirebaseUser? get() = auth.currentUser

    suspend fun signUp(fullName: String, id: LoginId, password: String) {
        val user = auth.createUserWithEmailAndPassword(id.authEmail, password).await().user
            ?: error("Sign-up returned no user")
        user.updateProfile(UserProfileChangeRequest.Builder().setDisplayName(fullName).build()).await()
        saveProfile(user.uid, fullName, id.email, id.phone)
    }

    suspend fun signIn(id: LoginId, password: String) {
        auth.signInWithEmailAndPassword(id.authEmail, password).await()
    }

    suspend fun sendPasswordReset(email: String) {
        auth.sendPasswordResetEmail(email).await()
    }

    suspend fun loadFullName(): String? {
        val uid = auth.currentUser?.uid ?: return null
        return users.document(uid).get().await().getString("fullName")
    }

    fun signOut() = auth.signOut()

    // Never store the password here — Firebase Auth keeps it safely
    private suspend fun saveProfile(uid: String, fullName: String, email: String?, phone: String?) {
        val data = hashMapOf(
            "fullName" to fullName,
            "email" to email,
            "phone" to phone,
            "createdAt" to FieldValue.serverTimestamp(),
        )
        users.document(uid).set(data).await()
    }
}

/** Hebrew message for an error. */
fun authErrorMessage(e: Exception): String = when (e) {
    is FirebaseAuthUserCollisionException -> "כבר קיים חשבון עם הפרטים האלה"
    is FirebaseAuthWeakPasswordException -> "הסיסמה חלשה מדי – לפחות 6 תווים"
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> "האימייל/הטלפון או הסיסמה שגויים"
    is FirebaseNetworkException -> "אין חיבור לאינטרנט"
    else -> "משהו השתבש, נסו שוב (${e.message})"
}