package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.LocationAlarm
import com.example.data.LocationPreset
import com.example.ui.components.InteractiveMapView
import com.example.viewmodel.AlarmViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainHomeScreen(
    viewModel: AlarmViewModel,
    onNavigateToSetup: () -> Unit
) {
    var activeTab by remember { mutableStateOf("Map") }
    var searchQuery by remember { mutableStateOf("") }
    var showSearchResults by remember { mutableStateOf(false) }
    var isNewPresetAlertShowing by remember { mutableStateOf(false) }

    // Preset variables for adding new items
    var newPresetName by remember { mutableStateOf("") }

    val userLat by viewModel.userLatitude.collectAsState()
    val userLon by viewModel.userLongitude.collectAsState()
    val mapCenterLat by viewModel.mapCenterLat.collectAsState()
    val mapCenterLon by viewModel.mapCenterLon.collectAsState()
    val selectedLat by viewModel.selectedLat.collectAsState()
    val selectedLon by viewModel.selectedLon.collectAsState()
    val destinationName by viewModel.destinationName.collectAsState()
    val radiusInMeters by viewModel.radiusInMeters.collectAsState()
    val armedAlarm by viewModel.armedAlarm.collectAsState()
    val distanceToTarget by viewModel.distanceToTarget.collectAsState()
    val isSimulatingRoute by viewModel.isSimulatingRoute.collectAsState()

    val alarms by viewModel.allAlarms.collectAsState()
    val presets by viewModel.allPresets.collectAsState()

    val primaryBlue = Color(0xFF004AC6)

    // Preloaded mock locations for autocomplete search
    val searchableLocations = remember {
        listOf(
            Triple("Avenida Paulista 1000", -23.5650, -46.6510),
            Triple("MASP (Museu de Arte)", -23.5615, -46.6560),
            Triple("Parque Trianon", -23.5628, -46.6542),
            Triple("Estação Trianon-Masp", -23.5610, -46.6550),
            Triple("Shopping Cidade SP", -23.5598, -46.6506),
            Triple("Estação Consolação", -23.5585, -46.6600),
            Triple("Estação Brigadeiro", -23.5682, -46.6472),
            Triple("Rua Augusta (Rodeio)", -23.5592, -46.6622),
            Triple("Hamburgueria Cabana", -23.5635, -46.6530)
        )
    }

    val filteredLocations = remember(searchQuery) {
        if (searchQuery.isBlank()) emptyList()
        else searchableLocations.filter { it.first.contains(searchQuery, ignoreCase = true) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Sonecando",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = primaryBlue
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = {}) {
                        Icon(imageVector = Icons.Default.Menu, contentDescription = "Menu lateral", tint = primaryBlue)
                    }
                },
                actions = {
                    IconButton(onClick = {}) {
                        Icon(
                            imageVector = Icons.Default.AccountCircle,
                            contentDescription = "Perfil",
                            tint = primaryBlue,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.White),
                modifier = Modifier.testTag("home_top_bar")
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White,
                tonalElevation = 8.dp,
                modifier = Modifier.testTag("home_bottom_bar")
            ) {
                NavigationBarItem(
                    selected = (activeTab == "Map"),
                    onClick = { activeTab = "Map" },
                    icon = { Icon(imageVector = Icons.Default.Map, contentDescription = null) },
                    label = { Text("Mapa", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = primaryBlue,
                        indicatorColor = primaryBlue
                    )
                )
                NavigationBarItem(
                    selected = (activeTab == "Alarms"),
                    onClick = { activeTab = "Alarms" },
                    icon = {
                        BadgedBox(
                            badge = {
                                val activeCount = alarms.count { it.isEnabled }
                                if (activeCount > 0) {
                                    Badge { Text(activeCount.toString()) }
                                }
                            }
                        ) {
                            Icon(imageVector = Icons.Default.NotificationsActive, contentDescription = null)
                        }
                    },
                    label = { Text("Alarmes", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = primaryBlue,
                        indicatorColor = primaryBlue
                    )
                )
                NavigationBarItem(
                    selected = (activeTab == "Settings"),
                    onClick = { activeTab = "Settings" },
                    icon = { Icon(imageVector = Icons.Default.Settings, contentDescription = null) },
                    label = { Text("Amostras", fontWeight = FontWeight.Bold) },
                    colors = NavigationBarItemDefaults.colors(
                        selectedIconColor = Color.White,
                        selectedTextColor = primaryBlue,
                        indicatorColor = primaryBlue
                    )
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (activeTab) {
                "Map" -> {
                    // MAIN INTERACTIVE MAP VIEW TAB
                    Box(modifier = Modifier.fillMaxSize()) {
                        InteractiveMapView(
                            modifier = Modifier.fillMaxSize(),
                            userLat = userLat,
                            userLon = userLon,
                            centerLat = mapCenterLat,
                            centerLon = mapCenterLon,
                            selectedLat = selectedLat,
                            selectedLon = selectedLon,
                            radiusInMeters = radiusInMeters,
                            onLocationTap = { lat, lon ->
                                viewModel.selectCustomLocation(lat, lon, "Ponto no Mapa")
                            },
                            onCameraChange = { lat, lon ->
                                viewModel.updateMapCenter(lat, lon)
                            }
                        )

                        // Float search box layer
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp)
                                .align(Alignment.TopCenter)
                        ) {
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp, vertical = 4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = Color(0xFF737686)
                                    )
                                    Spacer(modifier = Modifier.width(12.dp))
                                    TextField(
                                        value = searchQuery,
                                        onValueChange = {
                                            searchQuery = it
                                            showSearchResults = it.isNotEmpty()
                                        },
                                        placeholder = {
                                            Text(
                                                text = "Para onde você vai?",
                                                fontSize = 15.sp,
                                                color = Color(0xFF737686)
                                            )
                                        },
                                        colors = TextFieldDefaults.colors(
                                            focusedContainerColor = Color.Transparent,
                                            unfocusedContainerColor = Color.Transparent,
                                            disabledContainerColor = Color.Transparent,
                                            focusedIndicatorColor = Color.Transparent,
                                            unfocusedIndicatorColor = Color.Transparent
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("map_search_field")
                                    )
                                    if (searchQuery.isNotEmpty()) {
                                        IconButton(onClick = {
                                            searchQuery = ""
                                            showSearchResults = false
                                        }) {
                                            Icon(
                                                imageVector = Icons.Default.Clear,
                                                contentDescription = "Limpar busca",
                                                tint = Color(0xFF737686)
                                            )
                                        }
                                    } else {
                                        IconButton(onClick = {}) {
                                            Icon(
                                                imageVector = Icons.Default.Mic,
                                                contentDescription = "Voz",
                                                tint = primaryBlue
                                            )
                                        }
                                    }
                                }
                            }

                            // Search suggestions dropdown
                            AnimatedVisibility(
                                visible = showSearchResults && filteredLocations.isNotEmpty(),
                                enter = fadeIn() + expandVertically(),
                                exit = fadeOut() + shrinkVertically()
                            ) {
                                Card(
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color.White),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 8.dp)
                                        .heightIn(max = 240.dp)
                                ) {
                                    LazyColumn {
                                        items(filteredLocations) { loc ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable {
                                                        viewModel.selectCustomLocation(loc.second, loc.third, loc.first)
                                                        viewModel.updateMapCenter(loc.second, loc.third)
                                                        searchQuery = loc.first
                                                        showSearchResults = false
                                                    }
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Place,
                                                    contentDescription = null,
                                                    tint = primaryBlue,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Text(
                                                    text = loc.first,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = Color(0xFF191C1D)
                                                )
                                            }
                                            HorizontalDivider(color = Color(0xFFEDEEEF))
                                        }
                                    }
                                }
                            }
                        }

                        // Floating dynamic route simulation card in-case an alarm is enabled & configured
                        if (armedAlarm != null) {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = primaryBlue),
                                elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
                                modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .padding(top = 90.dp)
                                    .padding(horizontal = 24.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = "Em Trânsito: ${armedAlarm?.name}",
                                            color = Color.White,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 14.sp,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = if (distanceToTarget == null) "Calculando raio..."
                                            else "Distância restante: ${"%.0f".format(distanceToTarget)}m",
                                            color = Color.White.copy(alpha = 0.85f),
                                            fontSize = 12.sp
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        IconButton(
                                            onClick = {
                                                if (isSimulatingRoute) viewModel.stopRouteSimulation()
                                                else viewModel.startRouteSimulation()
                                            },
                                            modifier = Modifier
                                                .size(36.dp)
                                                .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = if (isSimulatingRoute) Icons.Default.Pause else Icons.Default.PlayArrow,
                                                contentDescription = "Simulação",
                                                tint = Color.White,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        Button(
                                            onClick = { viewModel.teleportToDestination() },
                                            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                            modifier = Modifier.height(32.dp)
                                        ) {
                                            Text(text = "Chegar", color = primaryBlue, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        // Bottom sheet actions
                        Card(
                            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White),
                            elevation = CardDefaults.cardElevation(defaultElevation = 24.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 12.dp)
                            ) {
                                // Drag indicator line
                                Box(
                                    modifier = Modifier
                                        .size(36.dp, 4.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color(0xFFC3C6D7))
                                        .align(Alignment.CenterHorizontally)
                                )

                                Spacer(modifier = Modifier.height(14.dp))

                                // Dynamic descriptive content
                                Text(
                                    text = if (destinationName.isNotBlank()) destinationName else "Selecione o destino",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF191C1D),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Text(
                                    text = if (destinationName.isNotBlank()) "Excelente escolha! Clique em Confirmar Destino para customizar o raio do alarme."
                                    else "Toque no mapa ou digite o endereço acima para definir seu alarme.",
                                    fontSize = 14.sp,
                                    color = Color(0xFF434655),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(top = 4.dp, bottom = 16.dp, start = 8.dp, end = 8.dp)
                                )

                                // Principal Confirm destination button
                                Button(
                                    onClick = {
                                        if (selectedLat != null && selectedLon != null) {
                                            onNavigateToSetup()
                                        }
                                    },
                                    enabled = (selectedLat != null),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(56.dp)
                                        .testTag("confirmar_destino_button"),
                                    colors = ButtonDefaults.buttonColors(containerColor = primaryBlue),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(imageVector = Icons.Default.CheckCircle, contentDescription = null)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = "Confirmar Destino",
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(16.dp))

                                // Preset short-cut rows below
                                LazyRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(bottom = 12.dp)
                                ) {
                                    items(presets) { preset ->
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(Color(0xFFF3F4F5), RoundedCornerShape(100.dp))
                                                .clickable { viewModel.selectPreset(preset) }
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = when (preset.iconName) {
                                                    "home" -> Icons.Default.Home
                                                    "work" -> Icons.Default.Work
                                                    else -> Icons.Default.Place
                                                },
                                                contentDescription = null,
                                                tint = primaryBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = preset.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF191C1D)
                                            )
                                        }
                                    }

                                    // Add new custom Preset Shortcut
                                    item {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier
                                                .background(Color(0xFFF3F4F5), RoundedCornerShape(100.dp))
                                                .clickable {
                                                    if (selectedLat == null) {
                                                        // Fallback notification
                                                    } else {
                                                        isNewPresetAlertShowing = true
                                                    }
                                                }
                                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Add,
                                                contentDescription = null,
                                                tint = primaryBlue,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "Novo",
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Color(0xFF191C1D)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                "Alarms" -> {
                    // TAB ALARMS LIST
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8F9FA))
                            .padding(16.dp)
                    ) {
                        if (alarms.isEmpty()) {
                            // Empty State
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.Center,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AlarmOff,
                                    contentDescription = null,
                                    tint = Color(0xFFC3C6D7),
                                    modifier = Modifier.size(72.dp)
                                )
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "Nenhum alarme configurado",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF737686)
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Navegue ao Mapa e clique em Confirmar Destino para salvar seu primeiro alarme.",
                                    fontSize = 14.sp,
                                    color = Color(0xFF737686),
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 32.dp)
                                )
                            }
                        } else {
                            Column {
                                Text(
                                    text = "Gerenciar Alarmes",
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF191C1D),
                                    modifier = Modifier.padding(bottom = 16.dp)
                                )

                                LazyColumn(
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(alarms) { alarm ->
                                        Card(
                                            shape = RoundedCornerShape(16.dp),
                                            colors = CardDefaults.cardColors(
                                                containerColor = if (alarm.isEnabled) Color.White else Color(0xFFECEFF1)
                                            ),
                                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(16.dp),
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .clip(CircleShape)
                                                        .background(
                                                            if (alarm.isEnabled) primaryBlue.copy(alpha = 0.1f)
                                                            else Color(0xFFCFD8DC)
                                                        ),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.LocationOn,
                                                        contentDescription = null,
                                                        tint = if (alarm.isEnabled) primaryBlue else Color(0xFF78909C)
                                                    )
                                                }

                                                Spacer(modifier = Modifier.width(16.dp))

                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = alarm.name,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF191C1D)
                                                    )
                                                    Text(
                                                        text = "Raio de aviso: ${alarm.radiusInMeters.toInt()}m",
                                                        fontSize = 13.sp,
                                                        color = Color(0xFF737686)
                                                    )
                                                }

                                                Switch(
                                                    checked = alarm.isEnabled,
                                                    onCheckedChange = { viewModel.toggleAlarmStatus(alarm) },
                                                    colors = SwitchDefaults.colors(
                                                        checkedThumbColor = Color.White,
                                                        checkedTrackColor = primaryBlue
                                                    )
                                                )

                                                Spacer(modifier = Modifier.width(8.dp))

                                                IconButton(onClick = { viewModel.deleteAlarm(alarm) }) {
                                                    Icon(
                                                        imageVector = Icons.Default.Delete,
                                                        contentDescription = "Deletar alarme",
                                                        tint = Color(0xFFBA1A1A)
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

                "Settings" -> {
                    // TAB SETTINGS / DEMO UTILITIES
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFF8F9FA))
                            .padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item {
                            Text(
                                text = "Configurações e Testes",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF191C1D)
                            )
                            Text(
                                text = "Use os controles abaixo para simular deslocamentos no emulador e testar a reação do alarme geofence em tempo real.",
                                fontSize = 14.sp,
                                color = Color(0xFF737686),
                                modifier = Modifier.padding(top = 4.dp, bottom = 12.dp)
                            )
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                                    Text(
                                        text = "Coordenadas Atuais do GPS",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF191C1D)
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column {
                                            Text(text = "Latitude", fontSize = 12.sp, color = Color(0xFF737686))
                                            Text(text = "%.6f".format(userLat), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                        Column {
                                            Text(text = "Longitude", fontSize = 12.sp, color = Color(0xFF737686))
                                            Text(text = "%.6f".format(userLon), fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                                    Text(
                                        text = "Controle de Ativação do Alarme",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF191C1D)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = if (armedAlarm == null) "Nenhum alarme armado na sessão ativa."
                                        else "Alarme Alvo: ${armedAlarm?.name} (${armedAlarm?.radiusInMeters?.toInt()}m)",
                                        fontSize = 14.sp,
                                        color = if (armedAlarm == null) Color(0xFF737686) else primaryBlue,
                                        fontWeight = FontWeight.Medium
                                    )

                                    if (armedAlarm != null) {
                                        Spacer(modifier = Modifier.height(16.dp))
                                        Button(
                                            onClick = { viewModel.teleportToDestination() },
                                            modifier = Modifier.fillMaxWidth(),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB61722)),
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(imageVector = Icons.Default.Bolt, contentDescription = null)
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(text = "Teleportar do MASP", fontWeight = FontWeight.Bold)
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp).fillMaxWidth()) {
                                    Text(
                                        text = "Privacidade e Modos",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = Color(0xFF191C1D)
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = "Baixo consumo inteligente", fontSize = 14.sp)
                                        Switch(checked = true, onCheckedChange = {})
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Row(
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Text(text = "Vibração Extrema na chegada", fontSize = 14.sp)
                                        Switch(checked = true, onCheckedChange = {})
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        // Add New Preset Modal dialogue
        if (isNewPresetAlertShowing) {
            AlertDialog(
                onDismissRequest = { isNewPresetAlertShowing = false },
                title = { Text("Novo Atalho", fontWeight = FontWeight.Bold) },
                text = {
                    Column {
                        Text("Dê um nome para as coordenadas pinadas atuais:", fontSize = 14.sp, color = Color(0xFF737686))
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = newPresetName,
                            onValueChange = { newPresetName = it },
                            placeholder = { Text("ex: Faculdade, Academia...") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            if (newPresetName.isNotBlank() && selectedLat != null && selectedLon != null) {
                                viewModel.addNewPreset(newPresetName, selectedLat!!, selectedLon!!)
                                isNewPresetAlertShowing = false
                                newPresetName = ""
                            }
                        }
                    ) {
                        Text("Salvar")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { isNewPresetAlertShowing = false }) {
                        Text("Cancelar")
                    }
                },
                shape = RoundedCornerShape(20.dp),
                containerColor = Color.White
            )
        }
    }
}
