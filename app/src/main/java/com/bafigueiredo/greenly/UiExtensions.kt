package com.bafigueiredo.greenly

import android.content.Context
import android.widget.ImageView
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import java.time.Duration


@get:StringRes
val StatusPlanta.rotulo: Int
    get() = when (this) {
        StatusPlanta.SAUDAVEL -> R.string.status_saudavel
        StatusPlanta.ATENCAO -> R.string.status_atencao
        StatusPlanta.CRITICO -> R.string.status_critico
    }

@get:DrawableRes
val StatusPlanta.fundoDoChip: Int
    get() = when (this) {
        StatusPlanta.SAUDAVEL -> R.drawable.bg_chip_status_saudavel
        StatusPlanta.ATENCAO -> R.drawable.bg_chip_status_atencao
        StatusPlanta.CRITICO -> R.drawable.bg_chip_status_critico
    }


fun ImageView.definirImagemPlanta(@DrawableRes imagem: Int?) {
    setImageResource(imagem ?: R.drawable.placeholder_planta)
}

/** Contagem regressiva: "6d 23h 59m 58s" ou, no último dia, "23h 59m 58s". */
fun Context.formatarTempo(tempo: Duration): String {

    if (tempo.isZero) return getString(R.string.tempo_agora)

    val dias = tempo.toDays()
    val horas = tempo.toHours() % 24
    val minutos = tempo.toMinutes() % 60
    val segundos = tempo.seconds % 60

    return if (dias > 0) {
        getString(R.string.tempo_com_dias, dias, horas, minutos, segundos)
    } else {
        getString(R.string.tempo_sem_dias, horas, minutos, segundos)
    }
}
