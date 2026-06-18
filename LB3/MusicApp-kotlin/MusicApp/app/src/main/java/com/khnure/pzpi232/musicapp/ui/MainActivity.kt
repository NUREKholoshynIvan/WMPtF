package com.khnure.pzpi232.musicapp.ui

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.khnure.pzpi232.musicapp.MusicApplication
import com.khnure.pzpi232.musicapp.R
import com.khnure.pzpi232.musicapp.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {

    private lateinit var b: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        b = ActivityMainBinding.inflate(layoutInflater)
        setContentView(b.root)

        val navHost = supportFragmentManager.findFragmentById(R.id.navHostFragment) as NavHostFragment
        val navController = navHost.navController

        b.bottomNav.setupWithNavController(navController)

        // Hide bottom nav on auth screens
        navController.addOnDestinationChangedListener { _, dest, _ ->
            val hide = dest.id in listOf(R.id.loginFragment, R.id.registerFragment)
            b.bottomNav.visibility = if (hide) android.view.View.GONE else android.view.View.VISIBLE
        }

        // Navigate to login if not logged in
        val session = (application as MusicApplication).session
        if (!session.isLoggedIn()) {
            navController.navigate(R.id.loginFragment)
        }
    }
}
