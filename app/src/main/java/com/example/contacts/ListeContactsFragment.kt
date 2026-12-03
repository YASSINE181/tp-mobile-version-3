package com.example.contacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.contacts.databinding.FragmentListeContactsBinding

class ListeContactsFragment : Fragment(R.layout.fragment_liste_contacts) {
    private var _binding: FragmentListeContactsBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: ContactsViewModel by activityViewModels()
    private lateinit var adapter: ContactAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentListeContactsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        adapter = ContactAdapter { contactId ->
            (activity as? MainActivity)?.openContact(contactId)
        }
        binding.recyclerContacts.adapter = adapter
        binding.searchInput.doOnTextChanged { _, _, _, _ -> renderContacts() }
        renderContacts()
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.apply {
            title = getString(R.string.title_contacts)
            setDisplayHomeAsUpEnabled(false)
        }
        renderContacts()
    }

    override fun onViewStateRestored(savedInstanceState: Bundle?) {
        super.onViewStateRestored(savedInstanceState)
        renderContacts()
    }

    private fun renderContacts() {
        if (_binding == null) return
        val query = binding.searchInput.text?.toString().orEmpty()
        val filtered = ContactFilter.filter(viewModel.contacts.value.orEmpty(), query)
        adapter.submitList(filtered)
        binding.contactsCount.text = resources.getQuantityString(
            R.plurals.contacts_count,
            filtered.size,
            filtered.size
        )
        binding.emptyText.isVisible = filtered.isEmpty()
        binding.emptyText.setText(
            if (query.isBlank()) R.string.empty_list else R.string.empty_search
        )
    }

    override fun onDestroyView() {
        binding.recyclerContacts.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
