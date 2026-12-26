package no.maddin.spielstand

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

class GameStoreTest {
    private class FakeStorage(var text: String? = null) : GameStorage {
        var setAside: String? = null
        var broken = false
        var unreadable = false
        override fun read() = if (unreadable) error("read error") else text
        override fun write(text: String) {
            if (broken) error("disk full")
            this.text = text
        }
        override fun setAsideDamaged() {
            setAside = text
            text = null
        }
    }

    @Test
    fun everyChangeIsSavedAndComesBack() {
        val storage = FakeStorage()
        val store = GameStore(storage)
        store.update { it.addPlayer("Anna Å") }
        store.update { it.addRound(mapOf(it.players[0].id to -12)) }
        assertEquals(store.game.value, GameStore(storage).game.value)
    }

    @Test
    fun startsEmptyWithoutAFile() {
        assertTrue(GameStore(FakeStorage()).game.value.players.isEmpty())
    }

    @Test
    fun damagedFileIsSetAside() {
        val storage = FakeStorage("{oops")
        val store = GameStore(storage)
        assertTrue(store.game.value.players.isEmpty())
        assertEquals("{oops", storage.setAside)
    }

    @Test
    fun fileThatCannotBeReadIsSetAsideToo() {
        val storage = FakeStorage("a game").apply { unreadable = true }
        GameStore(storage).update { it.addPlayer("Anna") }
        assertEquals("a game", storage.setAside)
    }

    @Test
    fun readsFilesFromNewerVersionsWithExtraFields() {
        val storage = FakeStorage("""{"id":"x","players":[{"id":1,"name":"A","color":3}],"nextId":2,"rule":"low"}""")
        assertEquals("A", GameStore(storage).game.value.players[0].name)
    }

    @Test
    fun failedSaveIsReportedAndClearsAfterASuccessfulOne() {
        val storage = FakeStorage()
        val store = GameStore(storage)
        storage.broken = true
        store.update { it.addPlayer("Anna") }
        assertTrue(store.saveFailed.value)
        assertEquals(1, store.game.value.players.size)
        storage.broken = false
        store.update { it.addPlayer("Ben") }
        assertFalse(store.saveFailed.value)
    }

    @Test
    fun newGameGetsANewId() {
        val store = GameStore(FakeStorage())
        val before = store.game.value.id
        store.newGame()
        assertNotEquals(before, store.game.value.id)
    }

    private fun storeWithHalfARound(storage: FakeStorage) = GameStore(storage).apply {
        update { it.addPlayer("Anna").addPlayer("Ben") }
        update { it.startRound() }
        update { game -> game.editDraft { draft -> draft.edit { it.digit(7) }.next() } }
    }

    @Test
    fun halfEnteredRoundComesBackAfterTheAppIsClosed() {
        val storage = FakeStorage()
        storeWithHalfARound(storage)
        val reopened = GameStore(storage)
        reopened.update { it.startRound() }
        val draft = reopened.game.value.draft!!
        assertEquals(mapOf(1 to 7), draft.scores)
        assertEquals(2, draft.currentPlayer)
    }

    @Test
    fun savingTheRoundClosesTheDraft() {
        val storage = FakeStorage()
        storeWithHalfARound(storage).update { it.saveDraft() }
        val saved = GameStore(storage).game.value
        assertEquals(listOf(mapOf(1 to 7)), saved.rounds.map { it.scores })
        assertNull(saved.draft)
        assertEquals(saved, saved.saveDraft())
    }

    @Test
    fun draftWithoutScoresIsNotSavedAsARound() {
        val game = Game("x").addPlayer("Anna").startRound()
        assertEquals(game, game.saveDraft())
    }

    @Test
    fun newGameDropsTheDraft() {
        val store = storeWithHalfARound(FakeStorage())
        store.newGame()
        assertNull(store.game.value.draft)
    }

    @Test
    fun draftFollowsPlayersRemovedAndAdded() {
        val game = storeWithHalfARound(FakeStorage()).game.value
        val changed = game.removePlayer(1).addPlayer("Clara").startRound()
        assertEquals(changed.players.map { it.id }, changed.draft!!.playerIds)
        assertFalse(changed.draft.hasScores)
    }
}
