package com.example.ucp2.ui.viewmodel

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.CreationExtras
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.ucp2.TernakApplication

fun CreationExtras.ternakApplication(): TernakApplication =
    (this[APPLICATION_KEY] as TernakApplication)

object AppViewModelProvider {
    val Factory = viewModelFactory {
        initializer {
            AuthViewModel(ternakApplication().container.repository)
        }
        initializer {
            HomeViewModel(ternakApplication().container.repository)
        }
        initializer {
            DetailViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.repository
            )
        }
        initializer {
            FormViewModel(
                this.createSavedStateHandle(),
                ternakApplication().container.repository
            )
        }
    }
}

/** Argumen navigasi "id" (Int) otomatis masuk ke SavedStateHandle. -1 = tidak ada. */
internal fun SavedStateHandle.idArg(): Int = this.get<Int>("id") ?: -1