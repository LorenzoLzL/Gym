package com.lorenzo.gymlog

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GymLogApp(vm: TreinoViewModel = viewModel()) {
    val treinos by vm.treinos.collectAsState()
    var mostrandoNovo by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    BackHandler(enabled = mostrandoNovo) { mostrandoNovo = false }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (mostrandoNovo) "Novo treino" else "GymLog") },
                navigationIcon = {
                    if (mostrandoNovo) {
                        TextButton(onClick = { mostrandoNovo = false }) { Text("←") }
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            if (!mostrandoNovo) {
                ExtendedFloatingActionButton(onClick = { mostrandoNovo = true }) {
                    Text("+ Novo treino")
                }
            }
        }
    ) { padding ->
        if (mostrandoNovo) {
            TelaNovoTreino(
                modifier = Modifier.padding(padding),
                onSalvar = { exercicio, carga, reps ->
                    vm.salvar(exercicio, carga, reps)
                    mostrandoNovo = false
                    scope.launch { snackbarHostState.showSnackbar("Treino salvo com sucesso!") }
                }
            )
        } else {
            TelaHistorico(treinos = treinos, modifier = Modifier.padding(padding))
        }
    }
}

private fun formatar(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toInt().toString() else valor.toString()

@Composable
fun TelaHistorico(treinos: List<Treino>, modifier: Modifier = Modifier) {
    if (treinos.isEmpty()) {
        Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                "Nenhum treino registrado ainda.\nToque em \"+ Novo treino\" para começar.",
                textAlign = TextAlign.Center
            )
        }
    } else {
        LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp, 16.dp, 16.dp, 96.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(treinos, key = { it.id }) { t ->
                Card(Modifier.fillMaxWidth()) {
                    Column(Modifier.padding(16.dp)) {
                        Text(t.exercicio, style = MaterialTheme.typography.titleMedium)
                        Text("Carga: ${formatar(t.carga)} kg  •  ${t.repeticoes} repetições")
                        Text(t.data, style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
        }
    }
}

@Composable
fun TelaNovoTreino(onSalvar: (String, Double, Int) -> Unit, modifier: Modifier = Modifier) {
    var exercicio by rememberSaveable { mutableStateOf("") }
    var carga by rememberSaveable { mutableStateOf("") }
    var reps by rememberSaveable { mutableStateOf("") }
    var erroExercicio by rememberSaveable { mutableStateOf<String?>(null) }
    var erroCarga by rememberSaveable { mutableStateOf<String?>(null) }
    var erroReps by rememberSaveable { mutableStateOf<String?>(null) }

    Column(
        modifier = modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        OutlinedTextField(
            value = exercicio,
            onValueChange = { exercicio = it; erroExercicio = null },
            label = { Text("Exercício") },
            placeholder = { Text("Ex.: Supino reto") },
            isError = erroExercicio != null,
            supportingText = { erroExercicio?.let { Text(it) } },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = carga,
            onValueChange = { carga = it; erroCarga = null },
            label = { Text("Carga (kg)") },
            isError = erroCarga != null,
            supportingText = { erroCarga?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = reps,
            onValueChange = { reps = it; erroReps = null },
            label = { Text("Repetições") },
            isError = erroReps != null,
            supportingText = { erroReps?.let { Text(it) } },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val cargaNum = carga.replace(',', '.').toDoubleOrNull()
                val repsNum = reps.toIntOrNull()
                erroExercicio = if (exercicio.isBlank()) "Informe o nome do exercício" else null
                erroCarga = if (cargaNum == null || cargaNum <= 0.0) "Informe um número maior que zero" else null
                erroReps = if (repsNum == null || repsNum <= 0) "Informe um número inteiro maior que zero" else null
                if (erroExercicio == null && erroCarga == null && erroReps == null) {
                    onSalvar(exercicio, cargaNum!!, repsNum!!)
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Salvar") }
    }
}