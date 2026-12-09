package com.bafigueiredo.greenly.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.NavKey
import androidx.navigation3.runtime.entry
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import coil3.compose.AsyncImage
import com.bafigueiredo.greenly.model.Planta
import kotlinx.serialization.Serializable

@Serializable private data object HomeRoute : NavKey
@Serializable private data object SearchRoute : NavKey
@Serializable private data class DetailRoute(val plantId: Int) : NavKey

@Composable
fun GreenlyApp(vm: GreenlyViewModel = viewModel(factory = GreenlyViewModel.Factory())) {
    val backStack = rememberNavBackStack(HomeRoute)
    NavDisplay(
        backStack = backStack,
        onBack = { if (backStack.size > 1) backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            entry<HomeRoute> {
                HomeScreen(vm, onSearch = { backStack.add(SearchRoute) }, onDetail = { backStack.add(DetailRoute(it)) })
            }
            entry<SearchRoute> {
                SearchScreen(vm, onBack = { backStack.removeLastOrNull() }, onDetail = { backStack.add(DetailRoute(it)) })
            }
            entry<DetailRoute> { route ->
                DetailScreen(vm, route.plantId, onBack = { backStack.removeLastOrNull() })
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GreenlyScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    content: @Composable (PaddingValues) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    if (onBack != null) IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Voltar")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background,
        content = content
    )
}

@Composable
private fun HomeScreen(vm: GreenlyViewModel, onSearch: () -> Unit, onDetail: (Int) -> Unit) {
    val plantas by vm.colecao.collectAsState()
    GreenlyScaffold("Greenly") { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            Text("Seu cantinho verde", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Text("Cuide das suas plantas com informação confiável.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Spacer(Modifier.height(20.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(Modifier.padding(18.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Sua coleção", style = MaterialTheme.typography.titleMedium)
                        Text("${plantas.size} plantas cadastradas", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    FilledTonalButton(onClick = onSearch) {
                        Icon(Icons.Default.Add, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Adicionar")
                    }
                }
            }
            Spacer(Modifier.height(18.dp))
            if (plantas.isEmpty()) {
                Column(
                    Modifier.fillMaxWidth().weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("🌱", style = MaterialTheme.typography.displayMedium)
                    Spacer(Modifier.height(8.dp))
                    Text("Sua coleção está vazia", style = MaterialTheme.typography.titleMedium)
                    Text("Pesquise uma espécie na Perenual para começar.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(12.dp))
                    Button(onClick = onSearch) { Text("Explorar plantas") }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(plantas, key = { it.id }) { planta -> PlantCard(planta) { onDetail(planta.id) } }
                }
            }
        }
    }
}

@Composable
private fun SearchScreen(vm: GreenlyViewModel, onBack: () -> Unit, onDetail: (Int) -> Unit) {
    var termo by remember { mutableStateOf("") }
    val state by vm.catalogo.collectAsState()
    GreenlyScaffold("Explorar plantas", onBack) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
            OutlinedTextField(
                value = termo,
                onValueChange = { termo = it },
                modifier = Modifier.fillMaxWidth(),
                label = { Text("Nome popular ou científico") },
                singleLine = true,
                trailingIcon = {
                    IconButton(onClick = { vm.pesquisar(termo) }) {
                        Icon(Icons.Default.Search, contentDescription = "Pesquisar")
                    }
                }
            )
            Spacer(Modifier.height(10.dp))
            Button(onClick = { vm.pesquisar(termo) }, modifier = Modifier.fillMaxWidth()) {
                Text("Buscar na Perenual")
            }
            Spacer(Modifier.height(14.dp))
            when (val current = state) {
                LoadState.Idle -> MessageState("Pesquise uma planta para consultar o catálogo.")
                LoadState.Loading -> Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
                is LoadState.Error -> MessageState(current.message) { vm.pesquisar(termo) }
                is LoadState.Success -> if (current.plantas.isEmpty()) {
                    MessageState("Nenhuma espécie encontrada. Tente outro nome.")
                } else {
                    LazyColumn(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 24.dp)
                    ) {
                        items(current.plantas, key = { it.id }) { planta -> PlantCard(planta) { onDetail(planta.id) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailScreen(vm: GreenlyViewModel, id: Int, onBack: () -> Unit) {
    val state by vm.detalhe.collectAsState()
    val colecao by vm.colecao.collectAsState()
    val saved = colecao.any { it.id == id }
    LaunchedEffect(id) { vm.carregarDetalhe(id) }
    GreenlyScaffold("Detalhes da planta", onBack) { padding ->
        when (val current = state) {
            LoadState.Idle, LoadState.Loading -> Box(
                Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }
            is LoadState.Error -> Column(
                Modifier.fillMaxSize().padding(padding).padding(24.dp),
                verticalArrangement = Arrangement.Center
            ) {
                Text(current.message)
                Button(onClick = { vm.carregarDetalhe(id) }) { Text("Tentar novamente") }
            }
            is LoadState.Success -> {
                val planta = current.plantas.firstOrNull()
                if (planta == null) {
                    MessageState("Não foi possível localizar esta planta.")
                } else {
                    Column(Modifier.fillMaxSize().padding(padding).padding(horizontal = 20.dp)) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            contentPadding = PaddingValues(bottom = 16.dp)
                        ) {
                            item {
                                AsyncImage(
                                    model = planta.imagemUrl,
                                    contentDescription = planta.nome,
                                    modifier = Modifier.fillMaxWidth().height(220.dp).clip(RoundedCornerShape(22.dp)),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            item {
                                Text(planta.nome, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                                if (planta.nomeCientifico.isNotBlank()) {
                                    Text(planta.nomeCientifico, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            item { DetailBlock("Sobre a espécie", planta.descricao) }
                            item { DetailBlock("Família", planta.familia ?: "Não informado pela API") }
                            item { DetailBlock("Origem", planta.origem ?: "Não informada pela API") }
                            item { DetailBlock("Luminosidade", planta.luminosidade ?: "Não informada pela API") }
                            item { DetailBlock("Rega", planta.rega ?: "Não informada pela API") }
                            item { DetailBlock("Ciclo", planta.ciclo ?: "Não informado pela API") }
                        }
                        Button(
                            onClick = { if (saved) vm.remover(id) else vm.adicionar(planta) },
                            modifier = Modifier.fillMaxWidth().padding(bottom = 12.dp)
                        ) { Text(if (saved) "Remover da minha coleção" else "Adicionar à minha coleção") }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlantCard(planta: Planta, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            AsyncImage(
                model = planta.imagemUrl,
                contentDescription = planta.nome,
                modifier = Modifier.size(84.dp).clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(planta.nome, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    planta.nomeCientifico.ifBlank { "Nome científico não informado" },
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodySmall
                )
                Text("Ver informações", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.labelMedium)
            }
        }
    }
}

@Composable
private fun DetailBlock(title: String, value: String) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            Spacer(Modifier.height(4.dp))
            Text(value, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun MessageState(message: String, action: (() -> Unit)? = null) {
    Column(
        Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(message, color = MaterialTheme.colorScheme.onSurfaceVariant)
        if (action != null) {
            Spacer(Modifier.height(8.dp))
            TextButton(onClick = action) { Text("Tentar novamente") }
        }
    }
}