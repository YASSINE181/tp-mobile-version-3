package com.example.contacts

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Patterns
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.FileProvider
import androidx.core.widget.doOnTextChanged
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import com.example.contacts.databinding.FragmentDetailContactBinding
import com.google.android.material.textfield.TextInputLayout
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DetailContactFragment : Fragment(R.layout.fragment_detail_contact) {
    private var _binding: FragmentDetailContactBinding? = null
    private val binding get() = requireNotNull(_binding)
    private val viewModel: ContactsViewModel by activityViewModels()
    private var contact: Contact? = null
    private var selectedPhotoUri: String? = null
    private var pendingCameraPath: String? = null

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) {
            showToast(R.string.photo_cancelled)
        } else {
            importPhoto(uri)
        }
    }

    private val cameraLauncher = registerForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { success ->
        val path = pendingCameraPath
        val file = path?.let(::File)
        pendingCameraPath = null

        if (!success || file == null || !file.exists()) {
            if (success) showToast(R.string.camera_error) else showToast(R.string.camera_cancelled)
            file?.delete()
        } else {
            importPhoto(Uri.fromFile(file), file)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val contactId = requireArguments().getString(ARG_CONTACT_ID).orEmpty()
        contact = viewModel.findContact(contactId)
        selectedPhotoUri = contact?.photoUri
        pendingCameraPath = savedInstanceState?.getString(STATE_CAMERA_PATH)

        if (contact == null) {
            Toast.makeText(requireContext(), R.string.contact_not_found, Toast.LENGTH_SHORT).show()
            parentFragmentManager.popBackStack()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentDetailContactBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val currentContact = contact ?: return
        selectedPhotoUri = savedInstanceState?.getString(STATE_PHOTO_URI) ?: selectedPhotoUri

        binding.inputNom.setText(currentContact.nom)
        binding.inputPrenom.setText(currentContact.prenom)
        binding.inputTelephone.setText(currentContact.telephone)
        binding.inputEmail.setText(currentContact.email)
        binding.inputLatitude.setText(
            currentContact.latitude?.toBigDecimal()?.stripTrailingZeros()?.toPlainString().orEmpty()
        )
        binding.inputLongitude.setText(
            currentContact.longitude?.toBigDecimal()?.stripTrailingZeros()?.toPlainString().orEmpty()
        )
        ContactPhotoLoader.load(binding.imagePhoto, selectedPhotoUri)

        clearErrorOnInput(binding.inputLayoutNom, binding.inputNom)
        clearErrorOnInput(binding.inputLayoutPrenom, binding.inputPrenom)
        clearErrorOnInput(binding.inputLayoutTelephone, binding.inputTelephone)
        clearErrorOnInput(binding.inputLayoutEmail, binding.inputEmail)
        clearErrorOnInput(binding.inputLayoutLatitude, binding.inputLatitude)
        clearErrorOnInput(binding.inputLayoutLongitude, binding.inputLongitude)

        binding.buttonGallery.setOnClickListener {
            galleryLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
        binding.buttonCamera.setOnClickListener { takePhoto() }
        binding.buttonSave.setOnClickListener { saveContact() }
        binding.buttonCancel.setOnClickListener { parentFragmentManager.popBackStack() }
        binding.buttonCall.setOnClickListener { dialContact() }
        binding.buttonEmail.setOnClickListener { sendEmail() }
        binding.buttonMap.setOnClickListener { openMap() }
    }

    override fun onResume() {
        super.onResume()
        (activity as? AppCompatActivity)?.supportActionBar?.apply {
            title = getString(R.string.title_detail)
            setDisplayHomeAsUpEnabled(true)
            setHomeAsUpIndicator(R.drawable.ic_arrow_back)
        }
    }

    private fun clearErrorOnInput(layout: TextInputLayout, input: android.widget.EditText) {
        input.doOnTextChanged { _, _, _, _ -> layout.error = null }
    }

    private fun saveContact() {
        val currentContact = contact ?: return
        val nom = binding.inputNom.text?.toString()?.trim().orEmpty()
        val prenom = binding.inputPrenom.text?.toString()?.trim().orEmpty()
        val telephone = binding.inputTelephone.text?.toString()?.trim().orEmpty()
        val email = binding.inputEmail.text?.toString()?.trim().orEmpty()

        val validNom = validateRequired(binding.inputLayoutNom, nom)
        val validPrenom = validateRequired(binding.inputLayoutPrenom, prenom)
        val validTelephone = validateRequired(binding.inputLayoutTelephone, telephone)
        val validEmail = validateRequired(binding.inputLayoutEmail, email)
        if (!validNom || !validPrenom || !validTelephone || !validEmail) return

        if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.inputLayoutEmail.error = getString(R.string.invalid_email)
            return
        }

        val coordinates = CoordinatesValidator.parse(
            binding.inputLatitude.text?.toString().orEmpty(),
            binding.inputLongitude.text?.toString().orEmpty()
        )
        if (coordinates.error != null) {
            showCoordinateError(coordinates.error)
            return
        }

        val updated = currentContact.copy(
            nom = nom,
            prenom = prenom,
            telephone = telephone,
            email = email,
            photoUri = selectedPhotoUri,
            latitude = coordinates.latitude,
            longitude = coordinates.longitude
        )
        viewModel.updateContact(updated)
        contact = updated
        showToast(R.string.contact_updated)
        parentFragmentManager.popBackStack()
    }

    private fun validateRequired(layout: TextInputLayout, value: String): Boolean {
        layout.error = if (value.isBlank()) getString(R.string.required_field) else null
        return value.isNotBlank()
    }

    private fun showCoordinateError(error: CoordinateError) {
        when (error) {
            CoordinateError.INVALID_NUMBER -> {
                binding.inputLayoutLatitude.error = getString(R.string.invalid_coordinates)
                binding.inputLayoutLongitude.error = getString(R.string.invalid_coordinates)
            }
            CoordinateError.INCOMPLETE -> {
                binding.inputLayoutLatitude.error = getString(R.string.incomplete_coordinates)
                binding.inputLayoutLongitude.error = getString(R.string.incomplete_coordinates)
            }
            CoordinateError.LATITUDE_RANGE ->
                binding.inputLayoutLatitude.error = getString(R.string.invalid_latitude)
            CoordinateError.LONGITUDE_RANGE ->
                binding.inputLayoutLongitude.error = getString(R.string.invalid_longitude)
        }
    }

    private fun dialContact() {
        val phone = binding.inputTelephone.text?.toString()?.trim().orEmpty()
        if (phone.isBlank()) {
            binding.inputLayoutTelephone.error = getString(R.string.required_field)
            return
        }
        startSafely(Intent(Intent.ACTION_DIAL, Uri.fromParts("tel", phone, null)), R.string.dial_unavailable)
    }

    private fun sendEmail() {
        val email = binding.inputEmail.text?.toString()?.trim().orEmpty()
        if (email.isBlank()) {
            binding.inputLayoutEmail.error = getString(R.string.required_field)
            return
        }
        val intent = Intent(Intent.ACTION_SENDTO, Uri.fromParts("mailto", email, null)).apply {
            putExtra(Intent.EXTRA_SUBJECT, getString(R.string.title_detail))
        }
        startSafely(intent, R.string.email_unavailable)
    }

    private fun openMap() {
        val currentContact = contact ?: return
        if (!currentContact.hasValidCoordinates) {
            showToast(R.string.no_gps)
            return
        }
        (activity as? MainActivity)?.openMap(currentContact.id)
    }

    private fun startSafely(intent: Intent, errorMessage: Int) {
        try {
            startActivity(intent)
        } catch (_: ActivityNotFoundException) {
            showToast(errorMessage)
        }
    }

    private fun takePhoto() {
        try {
            pendingCameraPath?.let(::File)?.delete()
            val directory = File(requireContext().cacheDir, "camera").apply { mkdirs() }
            val file = File(directory, "contact_${System.currentTimeMillis()}.jpg")
            pendingCameraPath = file.absolutePath
            val uri = FileProvider.getUriForFile(
                requireContext(),
                "${requireContext().packageName}.fileprovider",
                file
            )
            cameraLauncher.launch(uri)
        } catch (_: ActivityNotFoundException) {
            pendingCameraPath = null
            showToast(R.string.camera_unavailable)
        } catch (_: IllegalArgumentException) {
            pendingCameraPath = null
            showToast(R.string.camera_unavailable)
        } catch (_: IOException) {
            pendingCameraPath = null
            showToast(R.string.camera_error)
        }
    }

    private fun importPhoto(sourceUri: Uri, temporaryFile: File? = null) {
        val context = requireContext()
        val contactId = contact?.id ?: return
        viewLifecycleOwner.lifecycleScope.launch {
            val savedPath = withContext(Dispatchers.IO) {
                copyPhotoToInternalStorage(context, sourceUri, contactId)
            }
            temporaryFile?.delete()

            if (savedPath == null) {
                showToast(R.string.photo_error)
            } else {
                selectedPhotoUri = Uri.fromFile(File(savedPath)).toString()
                _binding?.let { ContactPhotoLoader.load(it.imagePhoto, selectedPhotoUri) }
                showToast(R.string.photo_saved)
            }
        }
    }

    private fun copyPhotoToInternalStorage(
        context: android.content.Context,
        sourceUri: Uri,
        contactId: String
    ): String? {
        val directory = File(context.filesDir, "photos").apply { mkdirs() }
        val destination = File(directory, "${contactId}_${System.currentTimeMillis()}.jpg")
        return try {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destination.outputStream().use { output -> input.copyTo(output) }
            } ?: return null
            destination.absolutePath
        } catch (_: IOException) {
            destination.delete()
            null
        } catch (_: SecurityException) {
            destination.delete()
            null
        }
    }

    private fun showToast(message: Int) {
        Toast.makeText(requireContext(), message, Toast.LENGTH_SHORT).show()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        outState.putString(STATE_PHOTO_URI, selectedPhotoUri)
        outState.putString(STATE_CAMERA_PATH, pendingCameraPath)
        super.onSaveInstanceState(outState)
    }

    override fun onDestroyView() {
        _binding = null
        super.onDestroyView()
    }

    companion object {
        private const val ARG_CONTACT_ID = "contact_id"
        private const val STATE_PHOTO_URI = "photo_uri"
        private const val STATE_CAMERA_PATH = "camera_path"

        fun newInstance(contactId: String): DetailContactFragment =
            DetailContactFragment().apply {
                arguments = Bundle().apply { putString(ARG_CONTACT_ID, contactId) }
            }
    }
}
