package com.bafigueiredo.greenly

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.bafigueiredo.greenly.databinding.ItemDetalheBinding
import com.bafigueiredo.greenly.databinding.ItemPlantaSimilarBinding
import com.bafigueiredo.greenly.databinding.PaginaSobrePlantaBinding


class SobrePlantaFragment : Fragment() {

    private var _binding: PaginaSobrePlantaBinding? = null
    private val binding get() = _binding!!

    private var plantaId: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        plantaId = requireArguments().getString(ARG_PLANTA_ID).orEmpty()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PaginaSobrePlantaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val planta = PlantasData.buscarPorId(plantaId) ?: return

        binding.textoDescricao.text = planta.descricao

        preencherDetalhes(planta)
        preencherSimilares(planta)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun preencherDetalhes(planta: Planta) {

        val d = planta.detalhes

        val linhas: List<Pair<Int, String?>> = listOf(
            R.string.detalhe_nome_cientifico to planta.nomeCientifico,
            R.string.detalhe_familia to d.familia,
            R.string.detalhe_origem to d.origem,
            R.string.detalhe_tipo to d.tipo,
            R.string.detalhe_porte to d.porte,
            R.string.detalhe_luminosidade to d.luminosidade,
            R.string.detalhe_rega to d.rega,
            R.string.detalhe_dificuldade to d.dificuldade
        )

        binding.listaDetalhes.removeAllViews()

        for ((rotulo, valor) in linhas) {

            // Valor opcional: se for null, a linha simplesmente não aparece.
            val texto = valor ?: continue

            val linha = ItemDetalheBinding.inflate(layoutInflater, binding.listaDetalhes, false)
            linha.rotulo.setText(rotulo)
            linha.valor.text = texto

            binding.listaDetalhes.addView(linha.root)
        }
    }

    private fun preencherSimilares(planta: Planta) {

        val similares = PlantasData.similaresDe(planta)

        binding.secaoSimilares.isVisible = similares.isNotEmpty()
        binding.listaSimilares.removeAllViews()

        for (similar in similares) {

            val item = ItemPlantaSimilarBinding.inflate(layoutInflater, binding.listaSimilares, false)

            item.imagem.definirImagemPlanta(similar.imagem)
            item.nome.text = similar.nome
            item.categoria.text = similar.tags.firstOrNull().orEmpty()

            item.root.setOnClickListener {
                startActivity(DetalhesPlanta.criarIntent(requireContext(), similar.id))
            }

            binding.listaSimilares.addView(item.root)
        }
    }

    companion object {

        private const val ARG_PLANTA_ID = "planta_id"

        fun newInstance(plantaId: String): SobrePlantaFragment {
            return SobrePlantaFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PLANTA_ID, plantaId)
                }
            }
        }
    }
}
