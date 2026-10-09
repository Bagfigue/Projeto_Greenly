package com.bafigueiredo.greenly

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.updatePadding
import com.bafigueiredo.greenly.databinding.ActivityMinhasPlantasBinding
import com.google.android.material.tabs.TabLayoutMediator


class MinhasPlantasActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMinhasPlantasBinding

    override fun onCreate(savedInstanceState: Bundle?) {

        super.onCreate(savedInstanceState)

        configurarEdgeToEdge()

        binding = ActivityMinhasPlantasBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.raiz.aoAplicarInsets { barras ->
            binding.raiz.updatePadding(
                left = barras.left,
                top = barras.top,
                right = barras.right,
                bottom = barras.bottom
            )
        }

        binding.botaoVoltar.setOnClickListener {
            finish()
        }

        // Adicionar planta ainda não foi implementado.
        binding.botaoAdicionar.setOnClickListener {
            Toast.makeText(
                this,
                R.string.funcao_nao_implementada,
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.viewPager.adapter = MinhasPlantasPagerAdapter(this)

        TabLayoutMediator(
            binding.tabLayout,
            binding.viewPager
        ) { tab, position ->

            when (position) {
                0 -> tab.setText(R.string.aba_minhas_plantas)
                1 -> tab.setText(R.string.aba_locais)
            }

        }.attach()
    }
}
