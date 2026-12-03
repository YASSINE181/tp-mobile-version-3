package com.example.contacts

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ContactFilterTest {
    private val contacts = listOf(
        Contact("1", "Martin", "Camille", "+33 6 12 34 56 78", "camille@example.com"),
        Contact("2", "Bernard", "Adam", "+216 20 123 456", "adam@example.com")
    )

    @Test
    fun emptyQueryReturnsAllContacts() {
        assertEquals(contacts, ContactFilter.filter(contacts, "   "))
    }

    @Test
    fun searchIgnoresCaseAndMatchesFirstName() {
        assertEquals(listOf(contacts[0]), ContactFilter.filter(contacts, "CAMILLE"))
    }

    @Test
    fun searchMatchesPhoneWithoutSeparators() {
        assertEquals(listOf(contacts[1]), ContactFilter.filter(contacts, "20123456"))
    }

    @Test
    fun noResultReturnsEmptyList() {
        assertTrue(ContactFilter.filter(contacts, "introuvable").isEmpty())
    }

    @Test
    fun filteredResultKeepsStableContactId() {
        val result = ContactFilter.filter(contacts, "adam")
        assertEquals("2", result.single().id)
    }
}
