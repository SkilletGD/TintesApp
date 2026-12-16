package com.skillet.tintes.feature.sin_surtir.presentation

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.skillet.tintes.core.theme.ThemeDialog
import com.skillet.tintes.core.theme.ThemeMode
import com.skillet.tintes.core.theme.ThemePreferences
import com.skillet.tintes.core.util.Sucursales
import com.skillet.tintes.ui.theme.*
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SinSurtirScreen(
    sucursalId: String,
    themePreferences: ThemePreferences = koinInject(),
    viewModel: SinSurtirViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val nombreSucursal = remember(sucursalId) { Sucursales.obtenerNombre(sucursalId) }

    val currentTheme by themePreferences.themeMode.collectAsState()
    val isDark = when (currentTheme) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

    var showThemeDialog by remember { mutableStateOf(false) }

    if (showThemeDialog) {
        ThemeDialog(
            currentThemeMode = currentTheme,
            onThemeSelected = { newMode ->
                themePreferences.setThemeMode(newMode)
            },
            onDismissRequest = { showThemeDialog = false }
        )
    }

    LaunchedEffect(sucursalId) {
        viewModel.cargarSinSurtir(sucursalId)
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 2.dp,
                modifier = Modifier.border(width = 1.dp, color = MaterialTheme.colorScheme.outline)
            ) {
                TopAppBar(
                    title = {
                        Column {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = BrandOrange,
                                    modifier = Modifier.padding(vertical = 2.dp)
                                ) {
                                    Text(
                                        text = "📍 SUCURSAL ${nombreSucursal.uppercase()}",
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Black,
                                        color = Color.White
                                    )
                                }
                            }
                            Text(
                                text = "Productos pendientes por entregar",
                                style = MaterialTheme.typography.bodySmall,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = { showThemeDialog = true }) {
                            Text(
                                text = currentTheme.icon,
                                fontSize = 20.sp
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is SinSurtirUiState.Loading -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator(
                            color = BrandOrange,
                            strokeWidth = 3.dp
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "Cargando faltantes no surtidos...",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                is SinSurtirUiState.Empty -> {
                    Card(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "🎉",
                                fontSize = 42.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = "¡Todo Surtido!",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = "No hay tintes pendientes por surtir.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(20.dp))
                            OutlinedButton(
                                onClick = { viewModel.cargarSinSurtir(sucursalId) },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, BrandOrange),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = BrandOrange)
                            ) {
                                Text("Actualizar lista", fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
                is SinSurtirUiState.Error -> {
                    Card(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp)
                            .fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (isDark) CriticalRedBgDark else CriticalRedBg
                        ),
                        border = BorderStroke(1.dp, if (isDark) CriticalRedBorderDark else CriticalRedBorder)
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = "⚠️",
                                fontSize = 36.sp
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Error al cargar productos",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) CriticalRedTextDark else CriticalRedText
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = state.mensaje,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (isDark) CriticalRedTextDark else CriticalRedText
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Button(
                                onClick = { viewModel.cargarSinSurtir(sucursalId) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (isDark) CriticalRedTextDark else CriticalRedText
                                )
                            ) {
                                Text("Reintentar", color = MaterialTheme.colorScheme.surface)
                            }
                        }
                    }
                }

                is SinSurtirUiState.Success -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        // Cabecera de Búsqueda Rápida
                        Surface(
                            color = MaterialTheme.colorScheme.surface,
                            tonalElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                OutlinedTextField(
                                    value = state.queryBusqueda,
                                    onValueChange = { viewModel.onSearchQueryChanged(it) },
                                    placeholder = { Text("🔍 Buscar por tono, marca o código...") },
                                    singleLine = true,
                                    trailingIcon = {
                                        if (state.queryBusqueda.isNotEmpty()) {
                                            IconButton(onClick = { viewModel.onSearchQueryChanged("") }) {
                                                Text("✕", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = BrandOrange,
                                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                                    )
                                )

                                Spacer(modifier = Modifier.height(12.dp))

                                // Chips de Filtro por Marca
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    items(state.listaMarcasDisponibles) { marca ->
                                        val esSeleccionada = marca == state.marcaFiltroSeleccionada
                                        FilterChip(
                                            selected = esSeleccionada,
                                            onClick = { viewModel.onMarcaFilterSelected(marca) },
                                            label = {
                                                Text(
                                                    text = marca,
                                                    fontWeight = if (esSeleccionada) FontWeight.Bold else FontWeight.Medium,
                                                    fontSize = 12.sp
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = BrandOrange,
                                                selectedLabelColor = MaterialTheme.colorScheme.onPrimary,
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant,
                                                labelColor = MaterialTheme.colorScheme.onSurfaceVariant
                                            ),
                                            shape = RoundedCornerShape(8.dp)
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                // Resumen de Resultados
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = "${state.itemsFiltrados.size} tonos encontrados",
                                        style = MaterialTheme.typography.bodySmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )

                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isDark) CriticalRedBgDark else CriticalRedBg,
                                        border = BorderStroke(1.dp, if (isDark) CriticalRedBorderDark else CriticalRedBorder)
                                    ) {
                                        Text(
                                            text = if (state.itemsFiltrados.size > 1) "${state.itemsFiltrados.size} tonos por surtir" else "${state.itemsFiltrados.size} tono por surtir",
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) CriticalRedTextDark else CriticalRedText
                                        )
                                    }
                                }
                            }
                        }

                        // Lista Ultra Rápida con LazyColumn
                        if (state.itemsFiltrados.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(24.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No se encontraron tintes con coincidencia.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyColumn(
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                items(
                                    items = state.itemsFiltrados,
                                    key = { it.codigoBarras }
                                ) { item ->
                                    Card(
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = MaterialTheme.colorScheme.surface
                                        ),
                                        border = BorderStroke(
                                            width = 1.dp,
                                            color = MaterialTheme.colorScheme.outline
                                        ),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(16.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                                    modifier = Modifier.padding(bottom = 4.dp)
                                                ) {
                                                    Text(
                                                        text = item.marca.uppercase(),
                                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }

                                                Text(
                                                    text = item.tono,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    fontSize = 20.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )

                                                Spacer(modifier = Modifier.height(4.dp))

                                                Text(
                                                    text = "Código: ${item.codigoBarras}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    fontWeight = FontWeight.Medium,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }

                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isDark) CriticalRedBgDark else CriticalRedBg,
                                                border = BorderStroke(1.5.dp, if (isDark) CriticalRedBorderDark else CriticalRedBorder)
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                                    horizontalAlignment = Alignment.CenterHorizontally
                                                ) {
                                                    Text(
                                                        text = "POR SURTIR",
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = if (isDark) CriticalRedTextDark else CriticalRedText
                                                    )
//                                                    Text(
//                                                        text = "FALTAN ${item.faltante} pzs",
//                                                        style = MaterialTheme.typography.titleMedium,
//                                                        fontWeight = FontWeight.Black,
//                                                        color = if (isDark) CriticalRedTextDark else CriticalRedText
//                                                    )
                                                    Text(
                                                        //text = "Stock: ${item.stockActual} | Mín: ${item.stockMinimo}",
                                                        text = "Stock: ${item.stockActual}",
                                                        style = MaterialTheme.typography.bodySmall,
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isDark) CriticalRedTextDark else CriticalRedText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
