package com.ashu.tetrisblockblast2.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ashu.tetrisblockblast2.ui.databinding.ActivityMainBinding
import com.ashu.tetrisblockblast2.ui.fragments.MenuFragment
import dagger.hilt.android.AndroidEntryPoint

/**
 * Single-activity host. Navigation is handled purely via FragmentManager.
 * Fragments: MenuFragment → GameFragment (with optional SettingsFragment overlay).
 */

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction().setCustomAnimations(
                    android.R.anim.fade_in,
                    android.R.anim.fade_out,
                    android.R.anim.fade_in,
                    android.R.anim.fade_out
                )
                .replace(R.id.fragment_container, MenuFragment())
                .apply {
                    if (isAddToBackStackAllowed) addToBackStack(null)
                }
                .commit()
        }
    }
}