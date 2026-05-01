package com.ashu.tetrisblockblast2.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.ashu.tetrisblockblast2.ui.databinding.ActivityMainBinding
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
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, MenuFragment())
                .commit()
        }
    }
}