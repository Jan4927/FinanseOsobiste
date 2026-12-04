package com.example.finanseapp.util

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException

fun authErrorMessage(e: Exception): String {
    return when (e) {
        is FirebaseNetworkException -> "Brak połączenia z internetem"
        is FirebaseAuthUserCollisionException -> "Konto z tym adresem e-mail już istnieje"
        is FirebaseAuthWeakPasswordException -> "Hasło jest za słabe"
        is FirebaseAuthInvalidCredentialsException -> "Nieprawidłowy e-mail lub hasło"
        is FirebaseAuthInvalidUserException -> "Nie znaleziono takiego konta"
        is FirebaseTooManyRequestsException -> "Za dużo prób. Spróbuj ponownie później"
        else -> "Nie udało się zalogować. Spróbuj ponownie"
    }
}
