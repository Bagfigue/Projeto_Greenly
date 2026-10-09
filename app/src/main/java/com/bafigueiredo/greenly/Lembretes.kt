package com.bafigueiredo.greenly

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import java.time.ZoneId

/**
 * Lembretes de rega/adubação.
 *
 * - [agendar] programa um alarme (AlarmManager) para o momento em que o cuidado vence.
 *   Se o cuidado JÁ está vencido, a notificação é mostrada na hora.
 * - Quando o alarme dispara, o [LembreteReceiver] chama [notificar].
 * - [cancelar] desfaz o alarme e remove a notificação.
 *
 * Usamos alarme "inexato" (setAndAllowWhileIdle): não exige permissão especial,
 * mas o Android pode atrasar um pouco o disparo para economizar bateria.
 */
object Lembretes {

    private const val CANAL_ID = "lembretes_cuidados"

    const val EXTRA_PLANTA_ID = "lembrete_planta_id"
    const val EXTRA_PLANTA_NOME = "lembrete_planta_nome"
    const val EXTRA_TIPO = "lembrete_tipo"

    /** No Android 13+ é preciso a permissão POST_NOTIFICATIONS; antes disso, não. */
    fun temPermissao(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
    }

    fun agendar(context: Context, planta: Planta, tipo: TipoCuidado) {

        val ctx = context.applicationContext

        // Remove aviso antigo e alarme anterior (se houver) antes de programar o novo.
        cancelar(ctx, planta.id, tipo)

        val vencimentoMillis = planta.cuidado(tipo)
            .proximoRegistro()
            ?.atZone(ZoneId.systemDefault())
            ?.toInstant()
            ?.toEpochMilli()

        if (vencimentoMillis == null || vencimentoMillis <= System.currentTimeMillis()) {
            // Já está na hora: avisa agora.
            notificar(ctx, planta.id, planta.nome, tipo)
            return
        }

        val alarmManager = ctx.getSystemService(AlarmManager::class.java)

        alarmManager.setAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            vencimentoMillis,
            intentDoAlarme(ctx, planta.id, planta.nome, tipo)
        )
    }

    fun cancelar(context: Context, plantaId: String, tipo: TipoCuidado) {

        val ctx = context.applicationContext

        val alarmManager = ctx.getSystemService(AlarmManager::class.java)

        alarmManager.cancel(intentDoAlarme(ctx, plantaId, "", tipo))

        ctx.getSystemService(NotificationManager::class.java)
            .cancel(codigo(plantaId, tipo))
    }

    fun notificar(context: Context, plantaId: String, plantaNome: String, tipo: TipoCuidado) {

        val ctx = context.applicationContext

        if (!temPermissao(ctx)) return

        val gerenciador = ctx.getSystemService(NotificationManager::class.java)

        // Criar o canal várias vezes não tem efeito: o Android ignora se já existir.
        gerenciador.createNotificationChannel(
            NotificationChannel(
                CANAL_ID,
                ctx.getString(R.string.canal_lembretes_nome),
                NotificationManager.IMPORTANCE_DEFAULT
            )
        )

        val codigo = codigo(plantaId, tipo)

        // Tocar na notificação abre a tela de detalhes daquela planta.
        val abrirDetalhes = PendingIntent.getActivity(
            ctx,
            codigo,
            DetalhesPlanta.criarIntent(ctx, plantaId),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val titulo: Int
        val texto: Int
        when (tipo) {
            TipoCuidado.REGA -> {
                titulo = R.string.notif_titulo_rega
                texto = R.string.notif_texto_rega
            }

            TipoCuidado.ADUBACAO -> {
                titulo = R.string.notif_titulo_adubacao
                texto = R.string.notif_texto_adubacao
            }
        }

        val notificacao = NotificationCompat.Builder(ctx, CANAL_ID)
            .setSmallIcon(R.drawable.ic_plant)
            .setContentTitle(ctx.getString(titulo))
            .setContentText(ctx.getString(texto, plantaNome))
            .setContentIntent(abrirDetalhes)
            .setAutoCancel(true)
            .build()

        gerenciador.notify(codigo, notificacao)
    }

    private fun intentDoAlarme(
        ctx: Context,
        plantaId: String,
        plantaNome: String,
        tipo: TipoCuidado
    ): PendingIntent {

        val intent = Intent(ctx, LembreteReceiver::class.java)
            .putExtra(EXTRA_PLANTA_ID, plantaId)
            .putExtra(EXTRA_PLANTA_NOME, plantaNome)
            .putExtra(EXTRA_TIPO, tipo.name)

        return PendingIntent.getBroadcast(
            ctx,
            codigo(plantaId, tipo),
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
    }

    /** Um código único por planta + tipo de cuidado (identifica alarme e notificação). */
    private fun codigo(plantaId: String, tipo: TipoCuidado): Int {
        return "$plantaId-${tipo.name}".hashCode()
    }
}
