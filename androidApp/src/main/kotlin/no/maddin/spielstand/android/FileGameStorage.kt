package no.maddin.spielstand.android

import android.util.AtomicFile
import no.maddin.spielstand.GameStorage
import java.io.File
import java.io.FileNotFoundException
import java.io.IOException

/** Keeps the game in one JSON file. A write that fails halfway leaves the old file in place. */
class FileGameStorage(private val directory: File) : GameStorage {
    private val target = File(directory, "game.json")
    private val file = AtomicFile(target)

    override fun read(): String? = try {
        file.readFully().decodeToString()
    } catch (e: FileNotFoundException) {
        // Also thrown for a file that exists but can't be opened.
        if (target.exists()) throw e
        null
    }

    override fun write(text: String) {
        val stream = file.startWrite()
        try {
            stream.write(text.encodeToByteArray())
            file.finishWrite(stream)
        } catch (e: IOException) {
            file.failWrite(stream)
            throw e
        }
    }

    override fun setAsideDamaged() {
        target.renameTo(File(directory, "game-damaged-${System.currentTimeMillis()}.json"))
    }
}
