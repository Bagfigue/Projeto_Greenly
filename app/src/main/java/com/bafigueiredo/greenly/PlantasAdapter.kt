package com.bafigueiredo.greenly

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bafigueiredo.greenly.databinding.ItemCabecalhoLocalBinding
import com.bafigueiredo.greenly.databinding.ItemPlantaBinding


sealed interface ItemLista {
    data class Cabecalho(val titulo: String) : ItemLista

    data class ItemPlanta(val planta: Planta, val status: StatusPlanta) : ItemLista
}

class PlantasAdapter(
    private val aoClicarNaPlanta: (Planta) -> Unit
) : ListAdapter<ItemLista, RecyclerView.ViewHolder>(DiffCallback) {

    override fun getItemViewType(position: Int): Int = when (getItem(position)) {
        is ItemLista.Cabecalho -> TIPO_CABECALHO
        is ItemLista.ItemPlanta -> TIPO_PLANTA
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TIPO_CABECALHO) {
            CabecalhoViewHolder(ItemCabecalhoLocalBinding.inflate(inflater, parent, false))
        } else {
            PlantaViewHolder(ItemPlantaBinding.inflate(inflater, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is ItemLista.Cabecalho -> (holder as CabecalhoViewHolder).vincular(item)
            is ItemLista.ItemPlanta -> (holder as PlantaViewHolder).vincular(item)
        }
    }

    private class CabecalhoViewHolder(
        private val binding: ItemCabecalhoLocalBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun vincular(item: ItemLista.Cabecalho) {
            binding.titulo.text = item.titulo
        }
    }

    private inner class PlantaViewHolder(
        private val binding: ItemPlantaBinding
    ) : RecyclerView.ViewHolder(binding.root) {
        fun vincular(item: ItemLista.ItemPlanta) {
            val planta = item.planta
            val contexto = binding.root.context
            binding.imagem.definirImagemPlanta(planta.imagem)
            binding.imagem.contentDescription = contexto.getString(R.string.foto_de, planta.nome)
            binding.nome.text = planta.nome
            binding.chipStatus.setText(item.status.rotulo)
            binding.chipStatus.setBackgroundResource(item.status.fundoDoChip)
            binding.chipLocal.text = planta.local.orEmpty()
            binding.root.setOnClickListener { aoClicarNaPlanta(planta) }
        }
    }

    private companion object {
        const val TIPO_CABECALHO = 0
        const val TIPO_PLANTA = 1

        val DiffCallback = object : DiffUtil.ItemCallback<ItemLista>() {
            override fun areItemsTheSame(antigo: ItemLista, novo: ItemLista): Boolean = when {
                antigo is ItemLista.Cabecalho && novo is ItemLista.Cabecalho ->
                    antigo.titulo == novo.titulo
                antigo is ItemLista.ItemPlanta && novo is ItemLista.ItemPlanta ->
                    antigo.planta.id == novo.planta.id
                else -> false
            }

            override fun areContentsTheSame(antigo: ItemLista, novo: ItemLista): Boolean =
                antigo == novo
        }
    }
}
