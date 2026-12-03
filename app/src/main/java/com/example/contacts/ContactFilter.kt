package com.example.contacts

import java.util.Locale

object ContactFilter {
    fun filter(contacts: List<Contact>, query: String): List<Contact> {
        val normalizedQuery = query.trim().lowercase(Locale.ROOT)
        if (normalizedQuery.isEmpty()) return contacts

        return contacts.filter { contact ->
            val textMatches = listOf(contact.nom, contact.prenom, contact.nomComplet)
                .any { it.lowercase(Locale.ROOT).contains(normalizedQuery) }
            val phoneMatches = normalizePhone(contact.telephone)
                .contains(normalizePhone(normalizedQuery))

            textMatches || phoneMatches
        }
    }

    private fun normalizePhone(value: String): String =
        value.lowercase(Locale.ROOT).replace(Regex("[\\s\\-().]"), "")
}
