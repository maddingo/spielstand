package no.maddin.spielstand.android

import android.app.Application
import no.maddin.spielstand.GameStore

/** Holds the game, so it is loaded once and survives rotation. */
class SpielstandApplication : Application() {
    val store by lazy { GameStore(FileGameStorage(filesDir)) }
}
