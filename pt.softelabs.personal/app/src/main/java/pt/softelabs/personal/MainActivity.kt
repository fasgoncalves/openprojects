package pt.softelabs.personal

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.fragment.app.Fragment
import com.google.android.material.color.DynamicColors
import com.google.android.material.tabs.TabLayout

class MainActivity : AppCompatActivity() {
    private val vm: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        DynamicColors.applyToActivityIfAvailable(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        setSupportActionBar(findViewById(R.id.toolbar))

        val tabs = findViewById<TabLayout>(R.id.tabs)
        tabs.addTab(tabs.newTab().setText(R.string.tab_notes))
        tabs.addTab(tabs.newTab().setText(R.string.tab_ask))

        tabs.addOnTabSelectedListener(object : TabLayout.OnTabSelectedListener {
            override fun onTabSelected(tab: TabLayout.Tab) {
                val f: Fragment =
                    if (tab.position == 0) NotesFragment() else AskFragment()
                supportFragmentManager.beginTransaction()
                    .replace(R.id.container, f)
                    .commit()
            }

            override fun onTabUnselected(tab: TabLayout.Tab) {}
            override fun onTabReselected(tab: TabLayout.Tab) {}
        })

        if (savedInstanceState == null) {
            tabs.selectTab(tabs.getTabAt(0))
        }
    }
}
