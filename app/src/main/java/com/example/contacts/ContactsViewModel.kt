package com.example.contacts

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel

class ContactsViewModel : ViewModel() {
    private val _contacts = MutableLiveData(createDemoContacts())
    val contacts: LiveData<List<Contact>> = _contacts

    fun findContact(id: String): Contact? =
        _contacts.value?.firstOrNull { it.id == id }

    fun updateContact(updated: Contact) {
        val current = _contacts.value.orEmpty()
        val index = current.indexOfFirst { it.id == updated.id }
        if (index == -1) return

        _contacts.value = current.toMutableList().apply { this[index] = updated }
    }

    private fun createDemoContacts(): List<Contact> = listOf(
        Contact(
            id = "camille",
            nom = "Martin",
            prenom = "Camille",
            telephone = "+33 6 12 34 56 78",
            email = "camille.martin@example.com",
            photoUri = photo(1),
            latitude = 48.8566,
            longitude = 2.3522
        ),
        Contact(
            id = "adam",
            nom = "Bernard",
            prenom = "Adam",
            telephone = "+216 20 123 456",
            email = "adam.bernard@example.com",
            photoUri = photo(2),
            latitude = 36.8065,
            longitude = 10.1815
        ),
        Contact(
            id = "sofia",
            nom = "Rossi",
            prenom = "Sofia",
            telephone = "+39 333 123 4567",
            email = "sofia.rossi@example.com",
            photoUri = photo(3),
            latitude = 41.9028,
            longitude = 12.4964
        ),
        Contact(
            id = "lucas",
            nom = "Petit",
            prenom = "Lucas",
            telephone = "+1 514-555-0142",
            email = "lucas.petit@example.com",
            photoUri = photo(4),
            latitude = 45.5019,
            longitude = -73.5674
        ),
        Contact(
            id = "emma",
            nom = "Dubois",
            prenom = "Emma",
            telephone = "+34 612 345 678",
            email = "emma.dubois@example.com",
            photoUri = photo(1)
        ),
        Contact(
            id = "nina",
            nom = "Moreau",
            prenom = "Nina",
            telephone = "+212 6 12 34 56 78",
            email = "nina.moreau@example.com",
            photoUri = photo(2)
        )
    )

    private fun photo(number: Int): String {
        val drawable = when (number) {
            2 -> R.drawable.avatar_two
            3 -> R.drawable.avatar_three
            4 -> R.drawable.avatar_four
            else -> R.drawable.avatar_one
        }
        return "android.resource://com.example.contacts/$drawable"
    }
}
