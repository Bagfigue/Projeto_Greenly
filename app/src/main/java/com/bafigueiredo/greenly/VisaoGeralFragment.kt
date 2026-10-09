package com.bafigueiredo.greenly

import android.Manifest
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.StringRes
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import com.bafigueiredo.greenly.databinding.CardCuidadoBinding
import com.bafigueiredo.greenly.databinding.PaginaVisaoGeralBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder


class VisaoGeralFragment : Fragment() {

    private var _binding: PaginaVisaoGeralBinding? = null
    private val binding get() = _binding!!

    private lateinit var plantaId: String

    /** Sempre a versão mais recente da planta. */
    private val planta: Planta
        get() = requireNotNull(PlantasData.buscarPorId(plantaId))

    // Atualiza as contagens a cada segundo enquanto a tela está visível.
    private val handler = Handler(Looper.getMainLooper())
    private val ticker = object : Runnable {
        override fun run() {
            renderizarContagens()
            handler.postDelayed(this, 1000L)
        }
    }


    private var cuidadoAguardandoPermissao: TipoCuidado? = null

    private val pedirPermissaoDeNotificacao =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { concedida ->

            val tipo = cuidadoAguardandoPermissao
            cuidadoAguardandoPermissao = null

            if (concedida && tipo != null) {
                ativarLembrete(tipo)
            } else {
                mostrarMensagem(getString(R.string.permissao_notificacao_negada))
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        plantaId = requireArguments().getString(ARG_PLANTA_ID).orEmpty()
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = PaginaVisaoGeralBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.cardRega.titulo.setText(R.string.proxima_rega)
        binding.cardAdubacao.titulo.setText(R.string.proxima_adubacao)

        binding.cardRega.botaoConcluido.setOnClickListener { concluir(TipoCuidado.REGA) }
        binding.cardAdubacao.botaoConcluido.setOnClickListener { concluir(TipoCuidado.ADUBACAO) }

        binding.cardRega.botaoLembrete.setOnClickListener { alternarLembrete(TipoCuidado.REGA) }
        binding.cardAdubacao.botaoLembrete.setOnClickListener { alternarLembrete(TipoCuidado.ADUBACAO) }

        binding.botaoAdicionar.setOnClickListener { escolherLocal() }
        binding.botaoRemover.setOnClickListener { confirmarRemocao() }
    }

    override fun onResume() {
        super.onResume()
        renderizar()
        handler.post(ticker)
    }

    override fun onPause() {
        super.onPause()
        handler.removeCallbacks(ticker)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    // ------------------------------------------------------------------ desenhar a tela

    /** Redesenha tudo: o que aparece depende de a planta estar (ou não) na coleção. */
    private fun renderizar() {

        val b = _binding ?: return
        val atual = planta
        val naColecao = atual.naColecao

        b.grupoCuidados.isVisible = naColecao
        b.textoNaoAdicionada.isVisible = !naColecao
        b.botaoAdicionar.isVisible = !naColecao
        b.botaoRemover.isVisible = naColecao

        if (naColecao) {
            renderizarSino(b.cardRega, atual.rega, R.string.proxima_rega)
            renderizarSino(b.cardAdubacao, atual.adubacao, R.string.proxima_adubacao)
        }

        renderizarContagens()
    }

    /** Só a parte que muda a cada segundo: o texto da contagem e a barra de progresso. */
    private fun renderizarContagens() {

        val b = _binding ?: return
        val atual = planta

        if (!atual.naColecao) return

        renderizarContagem(b.cardRega, atual.rega)
        renderizarContagem(b.cardAdubacao, atual.adubacao)
    }

    private fun renderizarContagem(card: CardCuidadoBinding, cuidado: Cuidado) {
        card.tempoRestante.text = requireContext().formatarTempo(cuidado.tempoRestante())
        card.progresso.setProgressCompat(cuidado.progresso(), false)
    }

    private fun renderizarSino(
        card: CardCuidadoBinding,
        cuidado: Cuidado,
        @StringRes titulo: Int
    ) {
        card.botaoLembrete.isSelected = cuidado.lembreteAtivo
        card.botaoLembrete.contentDescription = getString(
            if (cuidado.lembreteAtivo) R.string.lembrete_desativar else R.string.lembrete_ativar,
            getString(titulo)
        )
    }

    // ------------------------------------------------------------------ concluir cuidado

    private fun concluir(tipo: TipoCuidado) {

        val atual = planta
        val concluido = atual.cuidado(tipo).registrar()
        val nova = atual.comCuidado(tipo, concluido)

        PlantasData.atualizar(nova)

        if (concluido.lembreteAtivo) {
            // Reprograma o aviso para o novo vencimento (e apaga a notificação antiga).
            Lembretes.agendar(requireContext(), nova, tipo)
        }

        renderizar()
    }

    // ------------------------------------------------------------------ lembretes

    private fun alternarLembrete(tipo: TipoCuidado) {

        val atual = planta
        val cuidado = atual.cuidado(tipo)

        when {
            cuidado.lembreteAtivo -> {
                PlantasData.atualizar(atual.comCuidado(tipo, cuidado.alternarLembrete()))
                Lembretes.cancelar(requireContext(), atual.id, tipo)
                mostrarMensagem(getString(R.string.lembrete_desativado))
                renderizar()
            }

            Lembretes.temPermissao(requireContext()) -> ativarLembrete(tipo)

            else -> {
                // Android 13+: precisa pedir permissão antes de ligar o lembrete.
                cuidadoAguardandoPermissao = tipo
                pedirPermissaoDeNotificacao.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    private fun ativarLembrete(tipo: TipoCuidado) {

        val atual = planta
        val nova = atual.comCuidado(tipo, atual.cuidado(tipo).alternarLembrete())

        PlantasData.atualizar(nova)
        Lembretes.agendar(requireContext(), nova, tipo)

        mostrarMensagem(getString(R.string.lembrete_ativado))
        renderizar()
    }

    // ------------------------------------------------------------------ coleção

    private fun escolherLocal() {

        val locais = PlantasData.locaisDisponiveis

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.escolha_local_titulo)
            .setItems(locais.toTypedArray()) { _, indice ->
                adicionarAColecao(locais[indice])
            }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun adicionarAColecao(local: String) {

        val nova = planta.adicionarA(local)

        PlantasData.atualizar(nova)

        mostrarMensagem(getString(R.string.planta_adicionada, nova.nome))
        renderizar()
    }

    private fun confirmarRemocao() {

        MaterialAlertDialogBuilder(requireContext())
            .setTitle(R.string.confirmar_remocao_titulo)
            .setMessage(getString(R.string.confirmar_remocao_mensagem, planta.nome))
            .setPositiveButton(R.string.remover) { _, _ -> removerDaColecao() }
            .setNegativeButton(R.string.cancelar, null)
            .show()
    }

    private fun removerDaColecao() {

        val atual = planta

        // Sem planta, sem lembretes.
        Lembretes.cancelar(requireContext(), atual.id, TipoCuidado.REGA)
        Lembretes.cancelar(requireContext(), atual.id, TipoCuidado.ADUBACAO)

        PlantasData.atualizar(atual.removerDaColecao())

        mostrarMensagem(getString(R.string.planta_removida, atual.nome))
        renderizar()
    }

    private fun mostrarMensagem(texto: String) {
        Toast.makeText(requireContext(), texto, Toast.LENGTH_SHORT).show()
    }

    companion object {

        private const val ARG_PLANTA_ID = "planta_id"

        fun newInstance(plantaId: String): VisaoGeralFragment {
            return VisaoGeralFragment().apply {
                arguments = Bundle().apply {
                    putString(ARG_PLANTA_ID, plantaId)
                }
            }
        }
    }
}
