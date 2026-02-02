package com.example.wellbeats

import android.content.Intent
import android.os.Bundle
import android.widget.ImageView
import android.widget.ProgressBar
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.activity.addCallback
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.bottomnavigation.BottomNavigationView
import com.google.android.material.navigation.NavigationView
import java.util.UUID
class DashboardActivity : AppCompatActivity() {

    lateinit var bottomNavigation: BottomNavigationView
    private lateinit var fabAddHabit: ImageView
    private lateinit var navigationDrawer: NavigationView
    private lateinit var recyclerView: RecyclerView
    private lateinit var habitsAdapter: HabitsAdapter
    private lateinit var habitsManager: HabitsManager
    private lateinit var homeImage: ImageView
    private lateinit var cardHabitProgress: com.google.android.material.card.MaterialCardView
    private lateinit var cardMoodJournal: com.google.android.material.card.MaterialCardView
    private lateinit var cardStepCount: com.google.android.material.card.MaterialCardView
    private var isTablet: Boolean = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        android.util.Log.d("DashboardActivity", "onCreate started")
        
        enableEdgeToEdge()
        android.util.Log.d("DashboardActivity", "Edge to edge enabled")
        
        setContentView(R.layout.activity_dashboard)
        android.util.Log.d("DashboardActivity", "Content view set")

        try {
            android.util.Log.d("DashboardActivity", "Starting setupViews...")
            setupViews()
            android.util.Log.d("DashboardActivity", "setupViews completed")
            
            android.util.Log.d("DashboardActivity", "Starting setupHabitsList...")
            setupHabitsList()
            android.util.Log.d("DashboardActivity", "setupHabitsList completed")
            
            android.util.Log.d("DashboardActivity", "Starting setupBottomNavigation...")
            setupBottomNavigation()
            android.util.Log.d("DashboardActivity", "setupBottomNavigation completed")
            
            android.util.Log.d("DashboardActivity", "Starting updateProgress...")
            updateProgress()
            android.util.Log.d("DashboardActivity", "updateProgress completed")

            // 🔙 Handle system back (new way)
            onBackPressedDispatcher.addCallback(this) {
                if (recyclerView.visibility == android.view.View.GONE) {
                    // If fragment showing → go back to habits list
                    showHabitsList()
                    bottomNavigation.selectedItemId = R.id.nav_habits
                } else {
                    // Otherwise exit app
                    finish()
                }
            }
            android.util.Log.d("DashboardActivity", "onCreate completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error in onCreate", e)
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error initializing app: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun setupViews() {
        try {
            android.util.Log.d("DashboardActivity", "Finding recyclerView...")
            recyclerView = findViewById(R.id.recycler_view_habits)
            android.util.Log.d("DashboardActivity", "recyclerView found")
            
            
            
            android.util.Log.d("DashboardActivity", "Finding fabAddHabit...")
            fabAddHabit = findViewById(R.id.fab_add_habit)
            android.util.Log.d("DashboardActivity", "fabAddHabit found")
            
            
            android.util.Log.d("DashboardActivity", "Finding feature cards...")
            cardHabitProgress = findViewById(R.id.card_habit_progress)
            cardMoodJournal = findViewById(R.id.card_mood_journal)
            cardStepCount = findViewById(R.id.card_step_count)
            android.util.Log.d("DashboardActivity", "Feature cards found")
            
            android.util.Log.d("DashboardActivity", "Finding homeImage...")
            homeImage = findViewById(R.id.home_image)
            homeImage.visibility = android.view.View.VISIBLE
            android.util.Log.d("DashboardActivity", "homeImage found and set visible")

            // Set up add habit button
            fabAddHabit.setOnClickListener {
                val dialog = AddHabitDialogFragment.newInstance()
                dialog.show(supportFragmentManager, "AddHabitDialog")
            }
            
            // Setup feature card click listeners
            cardHabitProgress.setOnClickListener {
                bottomNavigation.selectedItemId = R.id.nav_progress
            }
            
            cardMoodJournal.setOnClickListener {
                bottomNavigation.selectedItemId = R.id.nav_mood
            }
            
            cardStepCount.setOnClickListener {
                bottomNavigation.selectedItemId = R.id.nav_hydration
            }
            
            android.util.Log.d("DashboardActivity", "setupViews completed successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error in setupViews", e)
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error setting up views: ${e.message}", android.widget.Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupHabitsList() {
        try {
            android.util.Log.d("DashboardActivity", "Creating HabitsManager...")
            habitsManager = HabitsManager(this)
            android.util.Log.d("DashboardActivity", "HabitsManager created")

            android.util.Log.d("DashboardActivity", "Checking existing habits...")
            val existingHabits = habitsManager.getAllHabits()
            android.util.Log.d("DashboardActivity", "Found ${existingHabits.size} existing habits")

            if (existingHabits.isEmpty()) {
                android.util.Log.d("DashboardActivity", "No habits found, creating sample habits...")
                val sampleHabits = listOf(
                    Habit(id = UUID.randomUUID().toString(), name = "Hydration", note = "Drink 8 glasses"),
                    Habit(id = UUID.randomUUID().toString(), name = "Yoga Session", note = "15 minutes"),
                    Habit(id = UUID.randomUUID().toString(), name = "Evening Journal", note = "Reflect on the day"),
                    Habit(id = UUID.randomUUID().toString(), name = "Log Mood", note = "How are you feeling?")
                )

                sampleHabits.forEach { habit -> 
                    android.util.Log.d("DashboardActivity", "Adding habit: ${habit.name}")
                    habitsManager.addHabit(habit) 
                }
                android.util.Log.d("DashboardActivity", "Sample habits created")
            }

            android.util.Log.d("DashboardActivity", "Creating HabitsAdapter...")
            habitsAdapter = HabitsAdapter(
                habitsManager.getAllHabits(),
                onHabitToggle = { habit ->
                    try {
                        android.util.Log.d("DashboardActivity", "Toggling habit: ${habit.name}")
                        habitsManager.toggleHabitCompletion(habit.id)
                        android.util.Log.d("DashboardActivity", "Habit toggled successfully")
                        updateProgress()
                        habitsAdapter.updateHabits(habitsManager.getAllHabits())
                        android.util.Log.d("DashboardActivity", "Adapter updated successfully")
                    } catch (e: Exception) {
                        android.util.Log.e("DashboardActivity", "Error toggling habit", e)
                        e.printStackTrace()
                        // Refresh the adapter to reset any inconsistent state
                        habitsAdapter.updateHabits(habitsManager.getAllHabits())
                        android.widget.Toast.makeText(this, "Error updating habit", android.widget.Toast.LENGTH_SHORT).show()
                    }
                },
                onHabitEdit = { habit ->
                    showEditHabitDialog(habit)
                },
                onHabitDelete = { habit ->
                    showDeleteHabitDialog(habit)
                },
                onAllHabitsCompleted = {
                    showAllHabitsCompletedDialog()
                }
            )
            android.util.Log.d("DashboardActivity", "HabitsAdapter created")

            android.util.Log.d("DashboardActivity", "Setting up RecyclerView...")
            recyclerView.layoutManager = LinearLayoutManager(this)
            recyclerView.adapter = habitsAdapter
            android.util.Log.d("DashboardActivity", "RecyclerView setup completed")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error in setupHabitsList", e)
            e.printStackTrace()
            android.widget.Toast.makeText(this, "Error setting up habits: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun updateProgress() {
        try {
            android.util.Log.d("DashboardActivity", "Updating progress...")
            
            val habits = habitsManager.getAllHabits()
            val completedHabits = habits.count { it.isCompletedToday }
            val totalHabits = habits.size

            android.util.Log.d("DashboardActivity", "Found $totalHabits habits, $completedHabits completed")
            
            android.util.Log.d("DashboardActivity", "Progress updated successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error updating progress", e)
            android.widget.Toast.makeText(this, "Error updating progress: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun setupBottomNavigation() {
        bottomNavigation = findViewById(R.id.bottom_navigation)
        bottomNavigation.setOnItemSelectedListener { item ->
            when (item.itemId) {
                R.id.nav_habits -> {
                    // Home page - show everything with smooth transition
                    showHabitsList()
                    updateProgress()
                    habitsAdapter.updateHabits(habitsManager.getAllHabits())
                    homeImage.visibility = android.view.View.VISIBLE
                    
                    // Show the main ScrollView content when returning to home
                    val scrollView = findViewById<android.widget.ScrollView>(R.id.scroll_view_main)
                    scrollView?.visibility = android.view.View.VISIBLE
                    // Show the welcome sentences when returning to home
                    findViewById<android.widget.TextView>(R.id.textView5)?.visibility = android.view.View.VISIBLE // "Wellcome WellBeats"
                    findViewById<android.widget.TextView>(R.id.textView2)?.visibility = android.view.View.VISIBLE // "Track Your Wellness Journey with WellBeats"
                    android.util.Log.d("DashboardActivity", "Home page: ScrollView and welcome sentences shown")
                    
                    // Add smooth animation
                    homeImage.animate().alpha(1f).setDuration(300).start()
                    
                    // Show welcome message for first time users
                    showWelcomeMessageIfNeeded()
                    true
                }
                R.id.nav_mood -> {
                    loadFragment(MoodJournalFragment())
                    true
                }
                R.id.nav_hydration -> {
                    loadFragment(HydrationFragment())
                    true
                }
                R.id.nav_progress -> {
                    // Enhanced progress page navigation
                    loadFragment(ProgressFragment())
                    true
                }
                R.id.nav_settings -> {
                    loadFragment(SettingsFragment())
                    true
                }
                else -> false
            }
        }
    }
    
    private fun hideHomeElements() {
        homeImage.visibility = android.view.View.GONE
        // Hide the welcome sentences for progress, hydration, and settings pages
        findViewById<android.widget.TextView>(R.id.textView5)?.visibility = android.view.View.GONE // "Wellcome WellBeats"
        findViewById<android.widget.TextView>(R.id.textView2)?.visibility = android.view.View.GONE // "Track Your Wellness Journey with WellBeats"
        // Show ScrollView for other pages (hydration, settings, progress)
        findViewById<android.widget.ScrollView>(R.id.scroll_view_main)?.visibility = android.view.View.VISIBLE
    }
    
    private fun hideHomeElementsForMood() {
        homeImage.visibility = android.view.View.GONE
        // Hide the entire ScrollView content for mood page only
        val scrollView = findViewById<android.widget.ScrollView>(R.id.scroll_view_main)
        scrollView?.visibility = android.view.View.GONE
        // Hide the welcome sentences that are outside ScrollView
        findViewById<android.widget.TextView>(R.id.textView5)?.visibility = android.view.View.GONE // "Wellcome WellBeats"
        findViewById<android.widget.TextView>(R.id.textView2)?.visibility = android.view.View.GONE // "Track Your Wellness Journey with WellBeats"
        android.util.Log.d("DashboardActivity", "Mood page: ScrollView and welcome sentences hidden")
    }
    
    private fun showWelcomeMessageIfNeeded() {
        val prefs = getSharedPreferences("wb_prefs", MODE_PRIVATE)
        val isFirstTime = prefs.getBoolean("first_time_home", true)
        
        if (isFirstTime) {
            android.widget.Toast.makeText(this, "Welcome to WellBeats! 🎉 Start by adding your first habit.", android.widget.Toast.LENGTH_LONG).show()
            prefs.edit().putBoolean("first_time_home", false).apply()
        }
    }

    private fun loadFragment(fragment: Fragment) {
        recyclerView.visibility = android.view.View.GONE
        // Hide ScrollView when showing fragments
        findViewById<android.widget.ScrollView>(R.id.scroll_view_main)?.visibility = android.view.View.GONE
        // Show fragment container
        findViewById<android.widget.FrameLayout>(R.id.fragment_container)?.visibility = android.view.View.VISIBLE
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragment_container, fragment)
            .addToBackStack(null)
            .commit()
    }

    fun showHabitsList() {
        recyclerView.visibility = android.view.View.VISIBLE
        // Show ScrollView when returning to home page
        findViewById<android.widget.ScrollView>(R.id.scroll_view_main)?.visibility = android.view.View.VISIBLE
        // Hide fragment container when showing home page
        findViewById<android.widget.FrameLayout>(R.id.fragment_container)?.visibility = android.view.View.GONE
        val fragment = supportFragmentManager.findFragmentById(R.id.fragment_container)
        if (fragment != null) {
            supportFragmentManager.beginTransaction()
                .remove(fragment)
                .commit()
        }
    }

    private fun shareApp() {
        val shareIntent = Intent().apply {
            action = Intent.ACTION_SEND
            putExtra(Intent.EXTRA_TEXT, "Check out WellBeats - your daily wellness companion!")
            type = "text/plain"
        }
        startActivity(Intent.createChooser(shareIntent, "Share WellBeats"))
    }

    fun refreshHabits() {
        try {
            android.util.Log.d("DashboardActivity", "Refreshing habits...")
            val habits = habitsManager.getAllHabits()
            android.util.Log.d("DashboardActivity", "Found ${habits.size} habits")
            
            // Smooth animation for list update
            habitsAdapter.updateHabits(habits)
            habitsAdapter.notifyDataSetChanged()
            
            updateProgress()
            
            // Also refresh progress fragment if it's currently visible
            val progressFragment = supportFragmentManager.findFragmentById(R.id.fragment_container) as? ProgressFragment
            progressFragment?.refreshHabits()
            
            android.util.Log.d("DashboardActivity", "Habits refreshed successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error refreshing habits", e)
            android.widget.Toast.makeText(this, "Error refreshing habits: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun showEditHabitDialog(habit: Habit) {
        try {
            android.util.Log.d("DashboardActivity", "Opening edit dialog for habit: ${habit.name}")
            
            val dialog = AddHabitDialogFragment.newInstance(habit)
            dialog.show(supportFragmentManager, "EditHabitDialog")
            
            android.util.Log.d("DashboardActivity", "Edit dialog shown successfully")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error showing edit dialog", e)
            android.widget.Toast.makeText(this, "❌ Error opening edit dialog: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    fun showDeleteHabitDialog(habit: Habit) {
        try {
            androidx.appcompat.app.AlertDialog.Builder(this)
                .setTitle("Delete Habit")
                .setMessage("Are you sure you want to delete '${habit.name}'?")
                .setPositiveButton("Delete") { _, _ ->
                    try {
                        android.util.Log.d("DashboardActivity", "Deleting habit: ${habit.name}")
                        habitsManager.deleteHabit(habit.id)
                        android.util.Log.d("DashboardActivity", "Habit deleted successfully")
                        
                        // Smooth refresh with animation
                        refreshHabits()
                        
                        android.util.Log.d("DashboardActivity", "Habits refreshed after deletion")
                        android.widget.Toast.makeText(this, "✅ Habit deleted successfully", android.widget.Toast.LENGTH_SHORT).show()
                    } catch (e: Exception) {
                        android.util.Log.e("DashboardActivity", "Error deleting habit", e)
                        android.widget.Toast.makeText(this, "❌ Error deleting habit: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
                    }
                }
                .setNegativeButton("Cancel", null)
                .show()
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error showing delete dialog", e)
            android.widget.Toast.makeText(this, "Error showing delete dialog: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

    private fun showAllHabitsCompletedDialog() {
        try {
            android.util.Log.d("DashboardActivity", "Showing all habits completed dialog")
            
            val totalHabits = habitsManager.getAllHabits().size
            val completionDialog = AllHabitsCompletedDialogFragment.newInstance(totalHabits) {
                // Continue action - refresh the habits list
                habitsAdapter.updateHabits(habitsManager.getAllHabits())
                updateProgress()
            }
            
            completionDialog.show(supportFragmentManager, "AllHabitsCompletedDialog")
        } catch (e: Exception) {
            android.util.Log.e("DashboardActivity", "Error showing completion dialog", e)
            android.widget.Toast.makeText(this, "Error showing completion dialog: ${e.message}", android.widget.Toast.LENGTH_LONG).show()
        }
    }

}
