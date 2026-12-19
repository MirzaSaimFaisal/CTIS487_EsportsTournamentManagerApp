package com.example.ctis487_esportstournamentmanagerapp.utils

import android.content.Context
import android.media.SoundPool
import com.example.ctis487_esportstournamentmanagerapp.R

class SoundManager(context: Context) {

    private val soundPool = SoundPool.Builder()
        .setMaxStreams(5)
        .build()

    private val buttonClickSound: Int = soundPool.load(context, R.raw.button_click, 1)

    fun playButtonClick() {
        soundPool.play(buttonClickSound, 1f, 1f, 1, 0, 1f)
    }

    fun release() {
        soundPool.release()
    }
}