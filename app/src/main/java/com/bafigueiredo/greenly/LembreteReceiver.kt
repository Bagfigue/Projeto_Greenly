package com.bafigueiredo.greenly

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Recebe o alarme agendado por [Lembretes.agendar] e mostra a notificação. */
class LembreteReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {

        val plantaId = intent.getStringExtra(Lembretes.EXTRA_PLANTA_ID) ?: return
        val plantaNome = intent.getStringExtra(Lembretes.EXTRA_PLANTA_NOME) ?: return
        val tipo = intent.getStringExtra(Lembretes.EXTRA_TIPO)
            ?.let { TipoCuidado.valueOf(it) }
            ?: return

        Lembretes.notificar(context, plantaId, plantaNome, tipo)
    }
}
