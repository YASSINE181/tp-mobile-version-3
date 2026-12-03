package com.example.contacts

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import com.example.contacts.databinding.FragmentCarteContactBinding
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.MapsInitializer
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

class CarteContactFragment : Fragment(R.layout.fragment_carte_contact) {
    private var _binding: FragmentCarteContactBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: ContactsViewModel by activityViewModels()
    private var contact: Contact? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val contactId = requireArguments().getString(ARG_CONTACT_ID).orEmpty()
        contact = viewModel.findContact(contactId)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCarteContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentContact = contact
        if (currentContact == null || !currentContact.hasValidCoordinates) {
            showMapMessage(R.string.no_gps)
            return
        }
        if (!isMapsConfigured()) {
            showMapMessage(R.string.map_key_missing)
            return
        }

        binding.mapContainer.isVisible = true
        binding.mapMessage.isVisible = false
        try {
            MapsInitializer.initialize(requireContext())
            val mapFragment = childFragmentManager.findFragmentById(R.id.mapContainer)
                as? SupportMapFragment
                ?: SupportMapFragment.newInstance().also {
                    childFragmentManager.beginTransaction()
                        .replace(R.id.mapContainer, it)
                        .commitNow()
                }
            mapFragment.getMapAsync { googleMap ->
                if (_binding != null) displayContact(googleMap, currentContact)
            }
        } catch (_: Exception) {
            showMapMessage(R.string.map_error)
        }
    }

    private fun displayContact(googleMap: GoogleMap, contact: Contact) {
        val latitude = contact.latitude ?: return
        val longitude = contact.longitude ?: return
        val position = LatLng(latitude, longitude)
        googleMap.addMarker(
            MarkerOptions()
                .position(position)
                .title(contact.nomComplet)
                .snippet(contact.telephone)
        )
        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(position, DEFAULT_ZOOM))
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = false
    }

    private fun showMapMessage(message: Int) {
        binding.mapContainer.isVisible = false
        binding.mapMessage.isVisible = true
        binding.mapMessage.setText(message)
    }

    private fun isMapsConfigured(): Boolean =
        BuildConfig.MAPS_API_KEY.isNotBlank() &&
            BuildConfig.MAPS_API_KEY != "MAPS_API_KEY_NOT_CONFIGURED"

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.apply {
            title = getString(R.string.title_map)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_CONTACT_ID = "contact_id"
        private const val DEFAULT_ZOOM = 14f

        fun newInstance(contactId: String): CarteContactFragment =
            CarteContactFragment().apply {
                arguments = Bundle().apply { putString(ARG_CONTACT_ID, contactId) }
            }
    }
}
