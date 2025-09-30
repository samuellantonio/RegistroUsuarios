package com.ufg.registrousuarios.ui.theme

import android.Manifest
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.google.accompanist.permissions.ExperimentalPermissionsApi
import com.google.accompanist.permissions.rememberMultiplePermissionsState
import com.ufg.registrousuarios.utils.CameraUtils
import com.ufg.registrousuarios.viewmodel.UsuarioViewModel
import com.ufg.registrousuarios.viewmodel.UsuarioUiState

// Colores personalizados para tema oscuro profesional
object DarkTheme {
    val Primary = Color(0xFF00E676)
    val PrimaryVariant = Color(0xFF00C853)
    val Secondary = Color(0xFF03DAC6)
    val Background = Color(0xFF0D1117)
    val Surface = Color(0xFF161B22)
    val SurfaceVariant = Color(0xFF21262D)
    val OnPrimary = Color(0xFF000000)
    val OnSecondary = Color(0xFF000000)
    val OnBackground = Color(0xFFE6EDF3)
    val OnSurface = Color(0xFFE6EDF3)
    val OnSurfaceVariant = Color(0xFF8B949E)
    val Error = Color(0xFFFF6B6B)
    val Success = Color(0xFF51CF66)
    val Warning = Color(0xFFFFD43B)
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalPermissionsApi::class)
@Composable
fun UsuarioScreen(vm: UsuarioViewModel = viewModel()) {
    val state by vm.uiState.collectAsState()
    val context = LocalContext.current

    // Permisos actualizados para Android 13+
    val permissionsState = rememberMultiplePermissionsState(
        permissions = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.TIRAMISU) {
            listOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_MEDIA_IMAGES
            )
        } else {
            listOf(
                Manifest.permission.CAMERA,
                Manifest.permission.READ_EXTERNAL_STORAGE
            )
        }
    )

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            state.fotoUri?.let { uri ->
                val file = CameraUtils.uriToFile(context, uri)
                file?.let { vm.uploadPhoto(it) }
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let {
            vm.setFotoUri(it)
            val file = CameraUtils.uriToFile(context, it)
            file?.let { vm.uploadPhoto(file) }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(DarkTheme.Background, Color(0xFF0A0E13)),
                    startY = 0f,
                    endY = Float.POSITIVE_INFINITY
                )
            )
    ) {
        Column {
            // Header personalizado
            ProfessionalHeader()

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                item { Spacer(modifier = Modifier.height(8.dp)) }

                // Formulario moderno
                item {
                    ModernFormSection(
                        state = state,
                        onNombreChange = vm::setNombre,
                        onCorreoChange = vm::setCorreo,
                        onTelefonoChange = vm::setTelefono,
                        onFotoClick = {
                            if (permissionsState.allPermissionsGranted) {
                                vm.showImagePicker()
                            } else {
                                permissionsState.launchMultiplePermissionRequest()
                            }
                        }
                    )
                }

                // Botones de acción modernos
                item {
                    ProfessionalActionButtons(
                        state = state,
                        onAgregar = vm::agregar,
                        onActualizar = vm::actualizar,
                        onLimpiar = vm::limpiarFormulario,
                        onRefrescar = vm::refresh
                    )
                }

                // Indicadores de estado
                item {
                    StatusIndicators(state = state)
                }

                // Sección de usuarios
                item {
                    Text(
                        text = "Usuarios Registrados",
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = DarkTheme.OnBackground,
                        modifier = Modifier.padding(vertical = 8.dp)
                    )
                }

                items(state.lista, key = { it.id }) { usuario ->
                    ModernUserCard(
                        usuario = usuario,
                        onEdit = { vm.seleccionarUsuario(usuario) },
                        onDelete = { vm.eliminar(usuario.id) },
                        enabled = !state.loading
                    )
                }

                item { Spacer(modifier = Modifier.height(100.dp)) }
            }
        }
    }

    if (state.showImagePicker) {
        ModernImagePickerDialog(
            onDismiss = vm::hideImagePicker,
            onCameraClick = {
                vm.hideImagePicker()
                val uri = CameraUtils.createImageUri(context)
                vm.setFotoUri(uri)
                cameraLauncher.launch(uri)
            },
            onGalleryClick = {
                vm.hideImagePicker()
                galleryLauncher.launch("image/*")
            }
        )
    }

    LaunchedEffect(state.error) {
        if (state.error != null) {
            kotlinx.coroutines.delay(3000)
            vm.clearError()
        }
    }

    LaunchedEffect(state.info) {
        if (state.info != null) {
            kotlinx.coroutines.delay(2000)
            vm.clearInfo()
        }
    }
}

@Composable
fun ProfessionalHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(80.dp)
            .background(
                Brush.horizontalGradient(
                    colors = listOf(DarkTheme.Primary, DarkTheme.Secondary)
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = null,
                tint = DarkTheme.OnPrimary,
                modifier = Modifier.size(28.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "REGISTRO DE USUARIOS",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = DarkTheme.OnPrimary,
                letterSpacing = 1.5.sp
            )
        }
    }
}

@Composable
fun ModernFormSection(
    state: UsuarioUiState,
    onNombreChange: (String) -> Unit,
    onCorreoChange: (String) -> Unit,
    onTelefonoChange: (String) -> Unit,
    onFotoClick: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header del formulario
            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(6.dp)
                        .background(DarkTheme.Primary, CircleShape)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(
                    text = if (state.seleccionadoId == null) "Nuevo Usuario" else "Editando Usuario",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTheme.OnSurface
                )
            }

            // Foto de perfil moderna
            ModernPhotoSection(
                fotoUri = state.fotoUri,
                fotoUrl = state.fotoUrl,
                uploading = state.uploadingPhoto,
                onClick = onFotoClick
            )

            // Campos de texto modernos
            ModernTextField(
                value = state.nombre,
                onValueChange = onNombreChange,
                label = "Nombre Completo",
                icon = Icons.Outlined.Person,
                enabled = !state.loading
            )

            ModernTextField(
                value = state.correo,
                onValueChange = onCorreoChange,
                label = "Correo Electrónico",
                icon = Icons.Outlined.Email,
                keyboardType = KeyboardType.Email,
                enabled = !state.loading
            )

            ModernTextField(
                value = state.telefono,
                onValueChange = onTelefonoChange,
                label = "Teléfono",
                icon = Icons.Outlined.Phone,
                keyboardType = KeyboardType.Phone,
                enabled = !state.loading
            )
        }
    }
}

@Composable
fun ModernTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    enabled: Boolean = true
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = DarkTheme.OnSurfaceVariant) },
        leadingIcon = {
            Icon(
                icon,
                contentDescription = null,
                tint = DarkTheme.Primary
            )
        },
        modifier = Modifier.fillMaxWidth(),
        singleLine = true,
        enabled = enabled,
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = DarkTheme.Primary,
            unfocusedBorderColor = DarkTheme.OnSurfaceVariant.copy(alpha = 0.3f),
            focusedTextColor = DarkTheme.OnSurface,
            unfocusedTextColor = DarkTheme.OnSurface,
            cursorColor = DarkTheme.Primary,
            focusedLabelColor = DarkTheme.Primary,
            unfocusedLabelColor = DarkTheme.OnSurfaceVariant
        ),
        shape = RoundedCornerShape(12.dp)
    )
}

@Composable
fun ModernPhotoSection(
    fotoUri: Uri?,
    fotoUrl: String?,
    uploading: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .border(
                    width = 3.dp,
                    brush = Brush.sweepGradient(
                        colors = listOf(DarkTheme.Primary, DarkTheme.Secondary, DarkTheme.Primary)
                    ),
                    shape = CircleShape
                )
                .background(DarkTheme.SurfaceVariant)
                .clickable { onClick() },
            contentAlignment = Alignment.Center
        ) {
            when {
                uploading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = DarkTheme.Primary,
                        strokeWidth = 3.dp
                    )
                }
                fotoUri != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = fotoUri,
                            onError = {
                                println("Error loading URI image: $fotoUri")
                            }
                        ),
                        contentDescription = "Foto seleccionada",
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )
                }
                fotoUrl != null -> {
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = fotoUrl,
                            onError = {
                                println("Error loading URL image: $fotoUrl")
                            }
                        ),
                        contentDescription = "Foto del usuario",
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )
                }
                else -> {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Default.Add,
                            contentDescription = "Agregar foto",
                            modifier = Modifier.size(32.dp),
                            tint = DarkTheme.Primary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Agregar Foto",
                            textAlign = TextAlign.Center,
                            fontSize = 12.sp,
                            color = DarkTheme.OnSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ProfessionalActionButtons(
    state: UsuarioUiState,
    onAgregar: () -> Unit,
    onActualizar: () -> Unit,
    onLimpiar: () -> Unit,
    onRefrescar: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Botón principal
        ModernButton(
            onClick = if (state.seleccionadoId == null) onAgregar else onActualizar,
            enabled = !state.loading,
            modifier = Modifier.weight(1f),
            isPrimary = true,
            icon = if (state.seleccionadoId == null) Icons.Default.Add else Icons.Default.Edit,
            text = if (state.seleccionadoId == null) "Registrar" else "Actualizar",
            loading = state.loading
        )

        // Botón limpiar
        ModernButton(
            onClick = onLimpiar,
            enabled = !state.loading,
            modifier = Modifier.weight(0.7f),
            isPrimary = false,
            icon = Icons.Default.Clear,
            text = "Limpiar"
        )

        // Botón refrescar
        ModernIconButton(
            onClick = onRefrescar,
            enabled = !state.loading,
            icon = Icons.Default.Refresh,
            loading = state.loading && state.lista.isEmpty()
        )
    }
}

@Composable
fun ModernButton(
    onClick: () -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    isPrimary: Boolean = false,
    icon: ImageVector,
    text: String,
    loading: Boolean = false
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(48.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (isPrimary) DarkTheme.Primary else DarkTheme.SurfaceVariant,
            contentColor = if (isPrimary) DarkTheme.OnPrimary else DarkTheme.OnSurface,
            disabledContainerColor = DarkTheme.OnSurfaceVariant.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 4.dp)
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = if (isPrimary) DarkTheme.OnPrimary else DarkTheme.Primary
            )
        } else {
            Icon(
                icon,
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun ModernIconButton(
    onClick: () -> Unit,
    enabled: Boolean,
    icon: ImageVector,
    loading: Boolean = false
) {
    FilledIconButton(
        onClick = onClick,
        enabled = enabled,
        modifier = Modifier.size(48.dp),
        colors = IconButtonDefaults.filledIconButtonColors(
            containerColor = DarkTheme.SurfaceVariant,
            contentColor = DarkTheme.OnSurface
        )
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                strokeWidth = 2.dp,
                color = DarkTheme.Primary
            )
        } else {
            Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
fun StatusIndicators(state: UsuarioUiState) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        if (state.loading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(4.dp)),
                color = DarkTheme.Primary,
                trackColor = DarkTheme.SurfaceVariant
            )
        }

        state.error?.let { error ->
            ModernStatusCard(
                message = error,
                isError = true
            )
        }

        state.info?.let { info ->
            ModernStatusCard(
                message = info,
                isError = false
            )
        }
    }
}

@Composable
fun ModernStatusCard(
    message: String,
    isError: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (isError) DarkTheme.Error.copy(alpha = 0.1f)
            else DarkTheme.Success.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(8.dp),
        border = androidx.compose.foundation.BorderStroke(
            width = 1.dp,
            color = if (isError) DarkTheme.Error.copy(alpha = 0.3f)
            else DarkTheme.Success.copy(alpha = 0.3f)
        )
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (isError) Icons.Default.Warning else Icons.Default.Check,
                contentDescription = null,
                tint = if (isError) DarkTheme.Error else DarkTheme.Success,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = message,
                color = DarkTheme.OnSurface,
                fontSize = 14.sp,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
fun ModernUserCard(
    usuario: com.ufg.registrousuarios.data.UsuarioResponse,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    enabled: Boolean
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkTheme.Surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Foto del usuario con gradiente
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .border(
                        width = 2.dp,
                        brush = Brush.sweepGradient(
                            colors = listOf(DarkTheme.Primary, DarkTheme.Secondary)
                        ),
                        shape = CircleShape
                    )
                    .background(DarkTheme.SurfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                if (!usuario.photo_url.isNullOrEmpty()) {
                    Image(
                        painter = rememberAsyncImagePainter(
                            model = usuario.photo_url,
                            onError = {
                                println("Error loading image: ${usuario.photo_url}")
                            }
                        ),
                        contentDescription = "Foto de ${usuario.name}",
                        modifier = Modifier
                            .size(56.dp)
                            .clip(CircleShape)
                            .background(Color.Gray),
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        modifier = Modifier.size(28.dp),
                        tint = DarkTheme.OnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.width(16.dp))

            // Información del usuario
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = usuario.name,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = DarkTheme.OnSurface
                )
                Text(
                    text = usuario.email,
                    fontSize = 14.sp,
                    color = DarkTheme.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp)
                )
                Text(
                    text = usuario.phone,
                    fontSize = 13.sp,
                    color = DarkTheme.OnSurfaceVariant,
                    modifier = Modifier.padding(top = 1.dp)
                )
                Text(
                    text = "ID: ${usuario.id.take(8)}...",
                    fontSize = 11.sp,
                    color = DarkTheme.OnSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Botones de acción
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledIconButton(
                    onClick = onEdit,
                    enabled = enabled,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = DarkTheme.Primary.copy(alpha = 0.1f),
                        contentColor = DarkTheme.Primary
                    )
                ) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        modifier = Modifier.size(18.dp)
                    )
                }

                FilledIconButton(
                    onClick = onDelete,
                    enabled = enabled,
                    modifier = Modifier.size(36.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(
                        containerColor = DarkTheme.Error.copy(alpha = 0.1f),
                        contentColor = DarkTheme.Error
                    )
                ) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ModernImagePickerDialog(
    onDismiss: () -> Unit,
    onCameraClick: () -> Unit,
    onGalleryClick: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = DarkTheme.Surface,
        shape = RoundedCornerShape(16.dp),
        title = {
            Text(
                "Seleccionar Foto",
                color = DarkTheme.OnSurface,
                fontWeight = FontWeight.SemiBold
            )
        },
        text = {
            Text(
                "¿Cómo deseas agregar la foto de perfil?",
                color = DarkTheme.OnSurfaceVariant
            )
        },
        confirmButton = {
            TextButton(
                onClick = onCameraClick,
                colors = ButtonDefaults.textButtonColors(contentColor = DarkTheme.Primary)
            ) {
                Icon(Icons.Default.Settings, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Cámara")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onGalleryClick,
                colors = ButtonDefaults.textButtonColors(contentColor = DarkTheme.Secondary)
            ) {
                Icon(Icons.Default.Star, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text("Galería")
            }
        }
    )
}