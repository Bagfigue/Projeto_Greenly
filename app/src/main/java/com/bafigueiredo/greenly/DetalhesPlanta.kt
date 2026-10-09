package com.bafigueiredo.greenly

import android.content.Context
import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.updatePadding
import com.bafigueiredo.greenly.databinding.ChipTagBinding
import com.bafigueiredo.greenly.databinding.DetalhesPlantaLayoutBinding
import com.google.android.material.tabs.TabLayoutMediator


class DetalhesPlanta : AppCompatActivity() {

    private lateinit var binding: DetalhesPlantaLayoutBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        configurarEdgeToEdge()

        // Lê o dado enviado pela tela anterior. Se faltar ou não existir, não há o que mostrar.
        val plantaId = intent.getStringExtra(EXTRA_PLANTA_ID)
        val planta = plantaId?.let { PlantasData.buscarPorId(it) }

        if (plantaId == null || planta == null) {
            finish()
            return
        }

        binding = DetalhesPlantaLayoutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ajustarInsets()

        binding.botaoVoltar.setOnClickListener {
            finish()
        }

        preencherCabecalho(planta)
        configurarAbas(plantaId)
    }

    private fun ajustarInsets() {

        binding.raiz.aoAplicarInsets { barras ->
            binding.raiz.updatePadding(
                left = barras.left,
                top = barras.top,
                right = barras.right,
                bottom = barras.bottom
            )
        }
    }

    private fun preencherCabecalho(planta: Planta) {

        binding.imagemPlanta.definirImagemPlanta(planta.imagem)
        binding.imagemPlanta.contentDescription = getString(R.string.foto_de, planta.nome)

        binding.nomePlanta.text = planta.nome
        binding.nomeCientifico.text = planta.nomeCientifico

        // Componente reutilizável: um chip_tag.xml inflado para cada tag.
        binding.grupoTags.removeAllViews()

        for (tag in planta.tags) {
            val chip = ChipTagBinding.inflate(layoutInflater, binding.grupoTags, false)
            chip.root.text = tag
            binding.grupoTags.addView(chip.root)
        }
    }

    private fun configurarAbas(plantaId: String) {

        binding.viewPager.adapter = DetalhesPlantaPagerAdapter(this, plantaId)

        TabLayoutMediator(
            binding.tabLayout,
            binding.viewPager
        ) { tab, position ->

            when (position) {
                0 -> tab.setText(R.string.aba_visao_geral)
                1 -> tab.setText(R.string.aba_sobre_planta)
            }

        }.attach()
    }

    companion object {

        const val EXTRA_PLANTA_ID = "planta_id"

        fun criarIntent(context: Context, plantaId: String): Intent {
            return Intent(context, DetalhesPlanta::class.java)
                .putExtra(EXTRA_PLANTA_ID, plantaId)
        }
    }
}
