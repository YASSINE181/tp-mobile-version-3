package com.example.contacts

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.example.contacts.databinding.ActivityMainBinding

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        setSupportActionBar(binding.toolbar)

        supportFragmentManager.addOnBackStackChangedListener {
            val showBack = supportFragmentManager.backStackEntryCount > 0
            supportActionBar?.setDisplayHomeAsUpEnabled(showBack)
            if (showBack) supportActionBar?.setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }

        if (savedInstanceState == null) {
            supportFragmentManager.beginTransaction()
                .replace(R.id.fragmentContainer, ListeContactsFragment(), TAG_LIST)
                .commit()
        }
    }

    fun openContact(contactId: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, DetailContactFragment.newInstance(contactId), TAG_DETAIL)
            .addToBackStack(null)
            .commit()
    }

    fun openMap(contactId: String) {
        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainer, CarteContactFragment.newInstance(contactId), TAG_MAP)
            .addToBackStack(null)
            .commit()
    }

    override fun onSupportNavigateUp(): Boolean {
        onBackPressedDispatcher.onBackPressed()
        return true
    }

    companion object {
        private const val TAG_LIST = "liste"
        private const val TAG_DETAIL = "detail"
        private const val TAG_MAP = "carte"
    }
}
