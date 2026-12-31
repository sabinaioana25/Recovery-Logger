package com.example.recoverylogger.android.data

import android.content.Context
import androidx.core.content.edit
import com.example.recoverylogger.domain.user.CurrentUserProvider
import com.google.firebase.Firebase
import com.google.firebase.auth.auth
import java.util.UUID

/**
 * Uses the signed-in Firebase user. Before sign-in it falls back to a random ID created once per
 * install, so entries made on this phone still belong to one consistent patient.
 */
class AndroidCurrentUserProvider(context: Context) : CurrentUserProvider {

    private val preferences =
        context.getSharedPreferences("current_user", Context.MODE_PRIVATE)

    override fun currentUserId(): String = Firebase.auth.currentUser?.uid ?: installUserId()

    @Synchronized
    private fun installUserId(): String =
        preferences.getString(KEY_INSTALL_USER_ID, null)
            ?: "local-${UUID.randomUUID()}".also { id ->
                preferences.edit { putString(KEY_INSTALL_USER_ID, id) }
            }

    private companion object {
        const val KEY_INSTALL_USER_ID = "install_user_id"
    }
}
