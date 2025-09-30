package com.ufg.registrousuarios.viewmodel

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ufg.registrousuarios.data.UsuarioRepository
import com.ufg.registrousuarios.data.UsuarioResponse
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class UsuarioUiState(
    val lista: List<UsuarioResponse> = emptyList(),
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val fotoUri: Uri? = null,
    val fotoUrl: String? = null,
    val seleccionadoId: String? = null,
    val loading: Boolean = false,
    val uploadingPhoto: Boolean = false,
    val error: String? = null,
    val info: String? = null,
    val showImagePicker: Boolean = false
)

class UsuarioViewModel(
    private val repo: UsuarioRepository = UsuarioRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(UsuarioUiState())
    val uiState: StateFlow<UsuarioUiState> = _uiState

    init {
        refresh()
    }

    // -------- SETTERS --------
    fun setNombre(value: String) { _uiState.value = _uiState.value.copy(nombre = value, error = null) }
    fun setCorreo(value: String) { _uiState.value = _uiState.value.copy(correo = value, error = null) }
    fun setTelefono(value: String) { _uiState.value = _uiState.value.copy(telefono = value, error = null) }
    fun setFotoUri(uri: Uri?) { _uiState.value = _uiState.value.copy(fotoUri = uri, error = null) }
    fun setFotoUrl(url: String?) { _uiState.value = _uiState.value.copy(fotoUrl = url, error = null) }
    fun showImagePicker() { _uiState.value = _uiState.value.copy(showImagePicker = true) }
    fun hideImagePicker() { _uiState.value = _uiState.value.copy(showImagePicker = false) }
    fun clearError() { _uiState.value = _uiState.value.copy(error = null) }
    fun clearInfo() { _uiState.value = _uiState.value.copy(info = null) }

    // -------- CRUD --------
    fun refresh() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            try {
                val data = repo.list()
                _uiState.value = _uiState.value.copy(lista = data, loading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun uploadPhoto(file: File) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(uploadingPhoto = true)
            try {
                val url = repo.uploadFoto(file)
                _uiState.value = _uiState.value.copy(
                    fotoUrl = url,
                    uploadingPhoto = false,
                    info = "Foto subida correctamente"
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(uploadingPhoto = false, error = e.message)
            }
        }
    }

    fun agregar() {
        val s = _uiState.value
        if (s.nombre.isBlank() || s.correo.isBlank() || s.telefono.isBlank()) {
            _uiState.value = _uiState.value.copy(error = "Todos los campos son obligatorios")
            return
        }
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            try {
                repo.add(s.nombre, s.correo, s.telefono, s.fotoUrl)
                refresh()
                limpiarFormulario()
                _uiState.value = _uiState.value.copy(info = "Usuario agregado correctamente", loading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun seleccionarUsuario(usuario: UsuarioResponse) {
        _uiState.value = _uiState.value.copy(
            seleccionadoId = usuario.id,
            nombre = usuario.name,
            correo = usuario.email,
            telefono = usuario.phone,
            fotoUrl = usuario.photo_url
        )
    }

    fun limpiarFormulario() {
        _uiState.value = UsuarioUiState(lista = _uiState.value.lista)
    }

    fun actualizar() {
        val s = _uiState.value
        val id = s.seleccionadoId ?: return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            try {
                repo.update(id, s.nombre, s.correo, s.telefono, s.fotoUrl) // ✅ Ahora con photoUrl
                refresh()
                limpiarFormulario()
                _uiState.value = _uiState.value.copy(info = "Usuario actualizado correctamente", loading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }

    fun eliminar(id: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(loading = true)
            try {
                repo.delete(id)
                refresh()
                _uiState.value = _uiState.value.copy(info = "Usuario eliminado correctamente", loading = false)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(loading = false, error = e.message)
            }
        }
    }
}
