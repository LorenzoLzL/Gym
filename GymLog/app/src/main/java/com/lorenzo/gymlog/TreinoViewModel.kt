package com.lorenzo.gymlog

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TreinoViewModel(app: Application) : AndroidViewModel(app) {
    private val dao = AppDatabase.obter(app).treinoDao()

    val treinos: StateFlow<List<Treino>> = dao.listar()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun salvar(exercicio: String, carga: Double, repeticoes: Int) {
        val data = SimpleDateFormat("dd/MM/yyyy", Locale("pt", "BR")).format(Date())
        viewModelScope.launch {
            dao.inserir(
                Treino(exercicio = exercicio.trim(), carga = carga, repeticoes = repeticoes, data = data)
            )
        }
    }
}