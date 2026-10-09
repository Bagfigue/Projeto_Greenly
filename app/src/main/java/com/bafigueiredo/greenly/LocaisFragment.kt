package com.bafigueiredo.greenly

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bafigueiredo.greenly.databinding.FragmentLocaisBinding

class LocaisFragment : Fragment() {

    private var _binding: FragmentLocaisBinding? = null
    private val binding get() = _binding!!

    private val adapter = PlantasAdapter { planta ->
        startActivity(DetalhesPlanta.criarIntent(requireContext(), planta.id))
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLocaisBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.listaLocais.layoutManager = LinearLayoutManager(requireContext())
        binding.listaLocais.adapter = adapter
    }

    override fun onResume() {
        super.onResume()
        atualizar()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun atualizar() {

        val plantas = PlantasData.colecao

        val itens = mutableListOf<ItemLista>()

        plantas
            .groupBy { it.local.orEmpty() }
            .toSortedMap()
            .forEach { (local, plantasDoLocal) ->
                itens.add(ItemLista.Cabecalho(local))
                plantasDoLocal.forEach { itens.add(ItemLista.ItemPlanta(it, it.status)) }
            }

        binding.textoVazio.isVisible = itens.isEmpty()

        adapter.submitList(itens)
    }
}
