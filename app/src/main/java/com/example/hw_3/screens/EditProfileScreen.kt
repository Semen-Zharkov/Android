package com.example.hw_3.screens

import android.Manifest
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import coil.compose.rememberAsyncImagePainter
import com.example.hw_3.Routes
import com.example.hw_3.data.Profile
import com.example.hw_3.repository.ProfileRepository
import com.example.hw_3.utils.ImagePicker
import com.example.hw_3.utils.hasCameraPermission
import com.example.hw_3.utils.hasReadMediaImagesPermission
import com.example.hw_3.utils.rememberImagePicker
import com.example.hw_3.utils.rememberImagePickerLauncher
import com.example.hw_3.viewmodel.ProfileViewModel
import org.koin.core.context.GlobalContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileScreen(
    navController: NavHostController,
    viewModel: ProfileViewModel = viewModel(
        factory = object : androidx.lifecycle.ViewModelProvider.Factory {
            override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                val repository: ProfileRepository = GlobalContext.get().get()
                @Suppress("UNCHECKED_CAST")
                return ProfileViewModel(repository) as T
            }
        }
    )
) {
    val profile by viewModel.profile.collectAsState()
    val context = LocalContext.current
    val imagePicker = rememberImagePicker()

    // Состояния для полей формы
    var fullName by remember { mutableStateOf(profile.fullName) }
    var resumeUrl by remember { mutableStateOf(profile.resumeUrl) }
    var position by remember { mutableStateOf(profile.position) }
    var avatarUri by remember { mutableStateOf<String?>(profile.avatarUri.takeIf { it.isNotEmpty() }) }
    
    var showImageSourceDialog by remember { mutableStateOf(false) }
    var showPermissionRationale by remember { mutableStateOf(false) }
    var permissionMessage by remember { mutableStateOf("") }

    // Обновляем поля при изменении профиля
    LaunchedEffect(profile) {
        fullName = profile.fullName
        resumeUrl = profile.resumeUrl
        position = profile.position
        avatarUri = profile.avatarUri.takeIf { it.isNotEmpty() }
    }

    // Launcher для выбора из галереи
    val galleryLauncher = rememberImagePickerLauncher(
        onImageSelected = { uri ->
            uri?.let {
                avatarUri = it.toString()
            }
        },
        onPermissionDenied = {
            permissionMessage = "Необходимо разрешение на доступ к галерее"
            showPermissionRationale = true
        }
    )

    // Launcher для камеры - используем динамический URI
    var cameraImageUri by remember { mutableStateOf<Uri?>(null) }
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && cameraImageUri != null) {
            avatarUri = cameraImageUri.toString()
        }
    }

    // Launcher для запроса разрешений
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val cameraGranted = permissions[Manifest.permission.CAMERA] ?: false
        val readMediaGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissions[Manifest.permission.READ_MEDIA_IMAGES] ?: false
        } else {
            permissions[Manifest.permission.READ_EXTERNAL_STORAGE] ?: false
        }

        if (cameraGranted) {
            val newUri = imagePicker.createImageUri()
            cameraImageUri = newUri
            cameraLauncher.launch(newUri)
        } else if (readMediaGranted) {
            galleryLauncher.launch("image/*")
        } else {
            permissionMessage = "Необходимы разрешения для выбора изображения"
            showPermissionRationale = true
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Редактирование профиля") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    TextButton(
                        onClick = {
                            val updatedProfile = Profile(
                                fullName = fullName,
                                avatarUri = avatarUri ?: "",
                                resumeUrl = resumeUrl,
                                position = position
                            )
                            viewModel.saveProfile(updatedProfile)
                            navController.popBackStack()
                        }
                    ) {
                        Text("Готово", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // Аватар с возможностью изменения
            Box(
                modifier = Modifier.size(150.dp),
                contentAlignment = Alignment.BottomEnd
            ) {
                if (avatarUri != null) {
                    Image(
                        painter = rememberAsyncImagePainter(Uri.parse(avatarUri)),
                        contentDescription = "Аватар",
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .clickable { showImageSourceDialog = true },
                        contentScale = ContentScale.Crop
                    )
                } else {
                    Surface(
                        modifier = Modifier
                            .size(150.dp)
                            .clip(CircleShape)
                            .clickable { showImageSourceDialog = true },
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Добавить фото",
                                modifier = Modifier.size(48.dp),
                                tint = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }

                // Кнопка редактирования аватара
                FloatingActionButton(
                    onClick = { showImageSourceDialog = true },
                    modifier = Modifier.size(40.dp),
                    containerColor = MaterialTheme.colorScheme.primary
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Изменить фото",
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Поле ФИО
            OutlinedTextField(
                value = fullName,
                onValueChange = { fullName = it },
                label = { Text("ФИО") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Поле должность
            OutlinedTextField(
                value = position,
                onValueChange = { position = it },
                label = { Text("Должность") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Поле URL резюме
            OutlinedTextField(
                value = resumeUrl,
                onValueChange = { resumeUrl = it },
                label = { Text("URL резюме/портфолио") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true,
                placeholder = { Text("https://example.com/resume.pdf") }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    // Диалог выбора источника изображения
    if (showImageSourceDialog) {
        AlertDialog(
            onDismissRequest = { showImageSourceDialog = false },
            title = { Text("Выберите источник") },
            text = {
                Column {
                    TextButton(
                        onClick = {
                            showImageSourceDialog = false
                            if (hasReadMediaImagesPermission(context)) {
                                galleryLauncher.launch("image/*")
                            } else {
                                val permissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    arrayOf(Manifest.permission.READ_MEDIA_IMAGES)
                                } else {
                                    arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                                }
                                permissionLauncher.launch(permissions)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Галерея")
                    }
                    TextButton(
                        onClick = {
                            showImageSourceDialog = false
                            if (hasCameraPermission(context)) {
                                val newUri = imagePicker.createImageUri()
                                cameraImageUri = newUri
                                cameraLauncher.launch(newUri)
                            } else {
                                permissionLauncher.launch(arrayOf(Manifest.permission.CAMERA))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.CameraAlt, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Камера")
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showImageSourceDialog = false }) {
                    Text("Отмена")
                }
            }
        )
    }

    // Диалог с объяснением разрешений
    if (showPermissionRationale) {
        AlertDialog(
            onDismissRequest = { showPermissionRationale = false },
            title = { Text("Требуется разрешение") },
            text = { Text(permissionMessage) },
            confirmButton = {
                TextButton(onClick = { showPermissionRationale = false }) {
                    Text("OK")
                }
            }
        )
    }
}

