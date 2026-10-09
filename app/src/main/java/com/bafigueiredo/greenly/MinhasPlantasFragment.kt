package com.bafigueiredo.greenly

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bafigueiredo.greenly.databinding.FragmentMinhasPlantasBinding


class MinhasPlantasFragment : Fragment() {

    // ViewBinding em Fragment: a referência é zerada em onDestroyView para não vazar a View.
    private var _binding: FragmentMinhasPlantasBinding? = null
    private val binding get() = _binding!!

    private val adapter = PlantasAdapter { planta ->
        startActivity(DetalhesPlanta.criarIntent(requireContext(), planta.id))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMinhasPlantasBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.contadorSaudavel.rotulo.setText(StatusPlanta.SAUDAVEL.rotulo)
        binding.contadorAtencao.rotulo.setText(StatusPlanta.ATENCAO.rotulo)
        binding.contadorCritico.rotulo.setText(StatusPlanta.CRITICO.rotulo)

        binding.listaPlantas.layoutManager = LinearLayoutManager(requireContext())
        binding.listaPlantas.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        // Ao voltar da tela de detalhes os dados podem ter mudado (rega concluída, planta removida...).
        atualizar()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun atualizar() {

        val plantas = PlantasData.colecao

        val porStatus = plantas.groupingBy { it.status }.eachCount()

        binding.contadorSaudavel.valor.text =
            (porStatus[StatusPlanta.SAUDAVEL] ?: 0).toString()

        binding.contadorAtencao.valor.text =
            (porStatus[StatusPlanta.ATENCAO] ?: 0).toString()

        binding.contadorCritico.valor.text =
            (porStatus[StatusPlanta.CRITICO] ?: 0).toString()

        binding.textoVazio.isVisible = plantas.isEmpty()

        adapter.submitList(
            plantas.map { ItemLista.ItemPlanta(it, it.status) }
        )
    }
}
