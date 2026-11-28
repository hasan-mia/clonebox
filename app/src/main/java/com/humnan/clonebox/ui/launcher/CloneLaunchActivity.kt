package com.humnan.clonebox.ui.launcher

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import com.humnan.clonebox.data.repository.CloneRepository
import com.humnan.clonebox.virtual.VirtualResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Trampoline activity invoked when the user taps a pinned home-screen shortcut.
 */
@AndroidEntryPoint
class CloneLaunchActivity : ComponentActivity() {

    @Inject
    lateinit var cloneRepository: CloneRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val cloneId = intent.getLongExtra(EXTRA_CLONE_ID, -1L)
        val packageName = intent.getStringExtra(EXTRA_PACKAGE_NAME)
        val userId = intent.getIntExtra(EXTRA_USER_ID, 0)

        lifecycleScope.launch {
            val result = if (cloneId > 0L) {
                cloneRepository.launchClone(cloneId)
            } else if (!packageName.isNullOrBlank()) {
                cloneRepository.launchCloneByPackageAndUser(packageName, userId)
            } else {
                VirtualResult.Failure("Invalid clone shortcut.")
            }

            when (result) {
                is VirtualResult.Success -> {
                    Toast.makeText(this@CloneLaunchActivity, result.data, Toast.LENGTH_LONG).show()
                }
                is VirtualResult.Failure -> {
                    Toast.makeText(this@CloneLaunchActivity, result.message, Toast.LENGTH_LONG).show()
                }
            }
            finish()
        }
    }

    companion object {
        const val EXTRA_CLONE_ID = "extra_clone_id"
        const val EXTRA_PACKAGE_NAME = "extra_package_name"
        const val EXTRA_USER_ID = "extra_user_id"
        const val EXTRA_CLONE_LABEL = "extra_clone_label"
    }
}
