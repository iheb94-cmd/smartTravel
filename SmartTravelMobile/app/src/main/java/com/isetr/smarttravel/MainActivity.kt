package com.isetr.smarttravel

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
<<<<<<< HEAD
import androidx.navigation.NavOptions
=======
>>>>>>> origin/main
import androidx.navigation.fragment.NavHostFragment
import androidx.navigation.ui.setupWithNavController
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.isetr.smarttravel.data.local.SessionManager
import com.isetr.smarttravel.data.remote.RetrofitClient

class MainActivity : AppCompatActivity() {

    private lateinit var btnGlobalAuth: Button
    private lateinit var appBarLayout: LinearLayout
<<<<<<< HEAD
    private lateinit var bottomNav: BottomNavigationView
=======
>>>>>>> origin/main

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        RetrofitClient.init(applicationContext)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        btnGlobalAuth = findViewById(R.id.btnGlobalAuth)
        appBarLayout = findViewById(R.id.appBarLayout)
<<<<<<< HEAD
        bottomNav = findViewById(R.id.bottomNav)

=======

        
        btnGlobalAuth = findViewById(R.id.btnGlobalAuth)
        appBarLayout = findViewById(R.id.appBarLayout)

        // Insets: status bar fil AppBar, clavier / nav bar fil bottom
>>>>>>> origin/main
        val baseTop = appBarLayout.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.root)) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())

            appBarLayout.updatePadding(top = baseTop + bars.top)
<<<<<<< HEAD

            val bottomInset = maxOf(bars.bottom, ime.bottom)
            if (bottomNav.visibility == View.VISIBLE) {
                bottomNav.updatePadding(bottom = bottomInset)
                v.setPadding(bars.left, 0, bars.right, 0)
            } else {
                bottomNav.updatePadding(bottom = 0)
                v.setPadding(bars.left, 0, bars.right, bottomInset)
            }
=======
            v.setPadding(bars.left, 0, bars.right, maxOf(bars.bottom, ime.bottom))
>>>>>>> origin/main
            WindowInsetsCompat.CONSUMED
        }

        updateAuthButtonState()

        val navHost = supportFragmentManager.findFragmentById(R.id.main) as NavHostFragment
        val navController = navHost.navController
        val graph = navController.navInflater.inflate(R.navigation.nav_graph)
        navController.graph = graph

<<<<<<< HEAD
        bottomNav.setupWithNavController(navController)

        bottomNav.setOnItemSelectedListener { item ->
            val opts = NavOptions.Builder()
                .setLaunchSingleTop(true)
                .setPopUpTo(navController.graph.startDestinationId, false)
                .build()
            navController.navigate(item.itemId, null, opts)
            true
        }

        bottomNav.setOnItemReselectedListener { item ->
            navController.popBackStack(item.itemId, false)
        }

        updateAuthButtonState()

        navController.addOnDestinationChangedListener { _, destination, _ ->
            updateAuthButtonState()

            if (destination.id == R.id.offerDetailsFragment) {
                bottomNav.menu.findItem(R.id.offersFragment)?.isChecked = true
            }

=======
        navController.addOnDestinationChangedListener { _, destination, _ ->
            updateAuthButtonState()

>>>>>>> origin/main
            if (destination.id == R.id.loginFragment || destination.id == R.id.registerFragment
                || destination.id == R.id.forgotPasswordFragment || destination.id == R.id.resetPasswordFragment) {
                appBarLayout.visibility = View.GONE
            } else {
                appBarLayout.visibility = View.VISIBLE
            }
        }
    }

    private fun updateAuthButtonState() {
        val session = SessionManager(this)
        val navHost = supportFragmentManager.findFragmentById(R.id.main) as NavHostFragment
        val navController = navHost.navController
<<<<<<< HEAD
        val currentDestId = navController.currentDestination?.id

        val isMainTab = currentDestId in setOf(
            R.id.offersFragment,
            R.id.offerDetailsFragment,
            R.id.mesReservationsFragment
        )
=======
>>>>>>> origin/main

        if (session.isLoggedIn()) {
            btnGlobalAuth.text = "Déconnexion"
            btnGlobalAuth.setOnClickListener {
                session.clear()
                Toast.makeText(this, "Déconnecté avec succès", Toast.LENGTH_SHORT).show()
                updateAuthButtonState()
                navController.navigate(R.id.offersFragment)
            }
        } else {
            btnGlobalAuth.text = "Connexion"
            btnGlobalAuth.setOnClickListener {
                navController.navigate(R.id.loginFragment)
            }
        }
<<<<<<< HEAD

        bottomNav.visibility = if (session.isLoggedIn() && isMainTab) View.VISIBLE else View.GONE
=======
>>>>>>> origin/main
    }
}
