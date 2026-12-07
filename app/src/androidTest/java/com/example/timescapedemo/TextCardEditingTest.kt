package com.example.timescapedemo

import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.os.SystemClock
import android.view.View
import android.view.inspector.WindowInspector
import android.widget.EditText
import androidx.appcompat.widget.Toolbar
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.runner.lifecycle.ActivityLifecycleMonitorRegistry
import androidx.test.runner.lifecycle.Stage
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class TextCardEditingTest {
    @Test
    fun creatingDoubleSidedTextCardPersistsBothFacesAndEnablesFlipping() = fixture { f ->
        f.add()
        f.input(R.id.inputTitle, "New card")
        f.input(R.id.inputSnippet, "  New front  ")
        f.input(R.id.inputBackSnippet, "  New back  ")
        f.save()
        f.onMain {
            assertEquals("New front", f.flow.cards.first().snippet)
            assertEquals("New back", f.flow.cards.first().backSnippet)
            assertEquals("New back", f.persistedCard(100).getString("backSnippet"))
        }
        f.recreate()
        f.focus(100)
        f.flip(HandwritingFace.BACK)
        f.onMain { assertEquals("New back", f.holder.snippet.text.toString()) }
        f.flip(HandwritingFace.FRONT)
        f.onMain { assertEquals("New front", f.holder.snippet.text.toString()) }
    }

    @Test
    fun editingEachFaceFocusesItsInputAndPreservesTheOtherFace() = fixture { f ->
        f.focus(1)
        f.flip(HandwritingFace.BACK)
        f.edit()
        f.assertInputFocused(R.id.inputBackSnippet)
        f.input(R.id.inputBackSnippet, "  Edited back  ")
        f.save()
        f.await { f.holder.snippet.text.toString() == "Edited back" }
        f.onMain {
            assertEquals("Original front", f.flow.cards.single().snippet)
            assertEquals("Edited back", f.flow.cards.single().backSnippet)
        }
        f.flip(HandwritingFace.FRONT)
        f.edit()
        f.assertInputFocused(R.id.inputSnippet)
        f.input(R.id.inputSnippet, "Edited front")
        f.save()
        f.recreate()
        f.onMain {
            assertEquals("Edited front", f.flow.cards.single().snippet)
            assertEquals("Edited back", f.flow.cards.single().backSnippet)
            assertEquals("Edited back", f.persistedCard(1).getString("backSnippet"))
        }
    }

    @Test
    fun clearingBackWhileViewingItReturnsToFrontAndKeepsSingleSidedCardsCompatible() = fixture { f ->
        f.focus(1)
        f.flip(HandwritingFace.BACK)
        f.edit()
        f.input(R.id.inputBackSnippet, "   ")
        f.save()
        f.await {
            f.adapter.currentFaceFor(0) == HandwritingFace.FRONT &&
                f.holder.snippet.text.toString() == "Original front"
        }
        f.onMain {
            assertNull(f.flow.cards.single().backSnippet)
            assertFalse(f.adapter.canFlipCardAt(0))
            assertFalse(f.persistedCard(1).has("backSnippet"))
        }
        f.add()
        f.input(R.id.inputSnippet, "Single sided")
        f.save()
        f.recreate()
        f.focus(100)
        f.onMain {
            assertEquals("Single sided", f.flow.cards.first().snippet)
            assertNull(f.flow.cards.first().backSnippet)
            assertFalse(f.adapter.canFlipCardAt(0))
            assertNull(f.flow.cards.last().backSnippet)
        }
    }

    @Test
    fun importingJsonAddsOrderedDoubleSidedCardsToCurrentFlowAndPersistsNewlines() = fixture { f ->
        val front = "\u63d0\u4ea4\u7533\u8bf7"
        val back = "Submit a claim\n\nRelated phrases:\nFile an insurance claim\n\nExample:\nSubmit a claim for reimbursement."
        val secondBack = "Amplify\n\nAmplify someone's voice\nAmplify a \"message\""
        val json = JSONObject().put("version", 1).put("title", "News study")
            .put("cards", JSONArray(listOf(
                JSONObject().put("front", front).put("back", back),
                JSONObject().put("front", "Amplify").put("back", secondBack)
            ))).toString()
        f.importCards()
        f.input(R.id.inputTextCardJson, json)
        f.save()
        f.await { f.flow.cards.size == 3 }
        f.onMain {
            assertEquals("Text card editing fixture", f.flow.name)
            assertEquals(listOf(100L, 101L, 1L), f.flow.cards.map { it.id })
            assertEquals(listOf(front, "Amplify", "Original front"), f.flow.cards.map { it.snippet })
            assertEquals(listOf(back, secondBack, "Original back"), f.flow.cards.map { it.backSnippet })
            assertTrue(f.flow.cards.take(2).all { it.title.isEmpty() })
        }
        f.recreate()
        f.onMain {
            assertEquals(back, f.persistedCard(100).getString("backSnippet"))
            assertEquals(secondBack, f.persistedCard(101).getString("backSnippet"))
        }
        f.focus(100)
        f.flip(HandwritingFace.BACK)
        f.onMain { assertEquals(back, f.holder.snippet.text.toString()) }
    }

    @Test
    fun invalidJsonDoesNotPartiallyImportOrDismissAndCanBeCorrected() = fixture { f ->
        f.importCards()
        for (json in listOf(
            "",
            "{broken",
            """{"version":2,"cards":[{"front":"Question","back":"Answer"}]}""",
            """{"version":"1","cards":[{"front":"Question","back":"Answer"}]}""",
            """{"version":1,"cards":[]}""",
            """{"version":1,"cards":[{"front":"Question"}]}""",
            """{"version":1,"cards":[{"front":"Valid","back":"Valid"},{"front":"Invalid","back":123}]}""",
            """{"version":1,"cards":[{"front":" ","back":"Answer"}]}""",
            """{"version":1,"cards":[{"front":"Question","back":"Answer"}]} trailing text"""
        )) {
            f.input(R.id.inputTextCardJson, json)
            f.save()
            f.assertImportRejected(json)
        }
        f.input(R.id.inputTextCardJson,
            """{"version":1,"cards":[{"front":"Single sided","back":"   "}]}""")
        f.save()
        f.await { f.flow.cards.size == 2 }
        f.recreate()
        f.focus(100)
        f.onMain {
            assertEquals(listOf(100L, 1L), f.flow.cards.map { it.id })
            assertNull(f.flow.cards.first().backSnippet)
            assertFalse(f.adapter.canFlipCardAt(0))
            assertEquals("Original back", f.flow.cards.last().backSnippet)
        }
    }

    @Test
    fun cancellingWhileJsonIsParsingDoesNotCreateCards() = fixture { f ->
        f.importCards()
        f.input(R.id.inputTextCardJson,
            """{"version":1,"cards":[{"front":"Question","back":"Answer"}]}""")
        f.cancelImportAfterStarting()
        f.recreate()
        f.onMain {
            assertEquals(listOf(1L), f.flow.cards.map { it.id })
            assertEquals("Original front", f.persistedCard(1).getString("snippet"))
        }
    }

    private fun fixture(test: (Fixture) -> Unit) {
        val instrumentation = InstrumentationRegistry.getInstrumentation()
        assumeTrue("Requires explicitly isolated app data",
            InstrumentationRegistry.getArguments().getString("isolatedTextCardData") == "true")
        check(instrumentation.targetContext.packageName.endsWith(".textcardtest")) {
            "Text card editing fixtures must run in an isolated test application"
        }
        val prefs = instrumentation.targetContext.getSharedPreferences("timescape_state", Context.MODE_PRIVATE)
        val saved = listOf("flows", "selected_flow_index", "next_card_id", "next_flow_id",
            "two_flow_landscape_enabled").associateWith { prefs.all[it] }
        try {
            val card = JSONObject().put("id", 1).put("title", "Original card")
                .put("snippet", "Original front").put("backSnippet", "Original back")
            val flow = JSONObject().put("id", 42).put("name", "Text card editing fixture")
                .put("cards", JSONArray(listOf(card))).put("lastViewedCardId", 1)
                .put("lastViewedCardIndex", 0).put("lastViewedCardFocused", true)
            val video = JSONObject().put("id", 0).put("name", "Movies").put("cards", JSONArray())
            assertTrue(prefs.edit().putString("flows", JSONArray(listOf(video, flow)).toString())
                .putInt("selected_flow_index", 1).putLong("next_card_id", 100)
                .putLong("next_flow_id", 43).putBoolean("two_flow_landscape_enabled", false).commit())
            ActivityScenario.launch(TimescapeFlowTestActivity::class.java).use { scenario ->
                val fixture = Fixture(prefs)
                try {
                    scenario.onActivity { host -> host.startActivity(Intent(host, MainActivity::class.java)) }
                    fixture.ready()
                    test(fixture)
                } finally {
                    fixture.close()
                }
            }
        } finally {
            val editor = prefs.edit()
            saved.forEach { (key, value) ->
                when (value) {
                    null -> editor.remove(key)
                    is String -> editor.putString(key, value)
                    is Int -> editor.putInt(key, value)
                    is Long -> editor.putLong(key, value)
                    is Boolean -> editor.putBoolean(key, value)
                    else -> error("Unsupported fixture preference $key")
                }
            }
            assertTrue(editor.commit())
        }
    }

    private class Fixture(private val prefs: SharedPreferences) {
        private var main: MainActivity? = null
        private val activity get() = requireNotNull(main)
        val flow get() = requireNotNull((field(activity, "flows") as? List<*>)
            ?.filterIsInstance<CardFlow>()?.firstOrNull { it.id == 42L })
        private val controller get() = requireNotNull((field(activity, "flowControllers") as? Map<*, *>)?.get(42L))
        private val recycler get() = requireNotNull(field(controller, "recycler") as? RecyclerView)
        val adapter get() = requireNotNull(field(controller, "adapter") as? CardsAdapter)
        private val manager get() = requireNotNull(field(controller, "layoutManager") as? RightRailFlowLayoutManager)
        val holder get() = requireNotNull(recycler.findViewHolderForAdapterPosition(
            manager.currentSelectionIndex() ?: manager.nearestIndex()) as? CardsAdapter.VH)

        fun ready(previous: MainActivity? = null) {
            await {
                main = ActivityLifecycleMonitorRegistry.getInstance().getActivitiesInStage(Stage.RESUMED)
                    .filterIsInstance<MainActivity>().singleOrNull()
                val current = main ?: return@await false
                if (current === previous) return@await false
                val controller = (field(activity, "flowControllers") as? Map<*, *>)?.get(42L)
                controller != null && field(controller, "cardsReadyForTransition") == true &&
                    field(activity, "selectedFlowIndex") == 1 && field(activity, "searchMenuItem") != null
            }
        }

        private fun menuAction(id: Int) = onMain {
            val toolbar = requireNotNull(field(activity, "toolbar") as? Toolbar)
            assertTrue(toolbar.menu.performIdentifierAction(id, 0))
        }

        fun add() = menuAction(R.id.action_add_card)

        fun importCards() = menuAction(R.id.action_import_text_cards)

        fun edit() = onMain {
            val index = requireNotNull(manager.currentSelectionIndex())
            activity.javaClass.getDeclaredMethod("editCard", CardFlow::class.java,
                CardItem::class.java, HandwritingFace::class.java).apply { isAccessible = true }
                .invoke(activity, flow, adapter.getItemAt(index), adapter.currentFaceFor(index))
        }

        private fun dialog(): View = WindowInspector.getGlobalWindowViews().single {
            it.findViewById<View>(R.id.inputBackSnippet) != null ||
                it.findViewById<View>(R.id.inputTextCardJson) != null
        }

        fun input(id: Int, text: String) = onMain {
            dialog().findViewById<EditText>(id).setText(text)
        }

        fun assertInputFocused(id: Int) = onMain {
            assertTrue(dialog().findViewById<View>(id).hasFocus())
        }

        fun save() = onMain {
            assertTrue(dialog().findViewById<View>(android.R.id.button1).performClick())
        }

        fun assertImportRejected(text: String) {
            await {
                dialog().findViewById<EditText>(R.id.inputTextCardJson).error != null &&
                    dialog().findViewById<View>(android.R.id.button1).isEnabled
            }
            onMain {
                assertEquals(text, dialog().findViewById<EditText>(R.id.inputTextCardJson).text.toString())
                assertEquals(listOf(1L), flow.cards.map { it.id })
                assertEquals(100L, field(activity, "nextCardId"))
            }
        }

        fun cancelImportAfterStarting() = onMain {
            val root = dialog()
            assertTrue(root.findViewById<View>(android.R.id.button1).performClick())
            assertTrue(root.findViewById<View>(android.R.id.button2).performClick())
        }

        fun focus(id: Long) {
            onMain { manager.restoreState(adapter.currentList.indexOfFirst { it.id == id }, true) }
            await {
                val index = manager.currentSelectionIndex() ?: return@await false
                adapter.getItemAt(index)?.id == id && manager.isFocused(index) &&
                    holder.presentation.expansionProgress == 1f && holder.isFaceReady
            }
        }

        fun flip(face: HandwritingFace) {
            onMain { assertNotNull(adapter.toggleCardFace(holder)) }
            await { holder.boundFace == face && !holder.flip.isFlipping && holder.isFaceReady }
        }

        fun recreate() {
            val previous = activity
            onMain { previous.recreate() }
            ready(previous)
        }

        fun persistedCard(id: Long): JSONObject {
            val flows = JSONArray(requireNotNull(prefs.getString("flows", null)))
            val cards = (0 until flows.length()).map(flows::getJSONObject)
                .first { it.getLong("id") == 42L }.getJSONArray("cards")
            return (0 until cards.length()).map(cards::getJSONObject).first { it.getLong("id") == id }
        }

        fun onMain(action: () -> Unit) {
            InstrumentationRegistry.getInstrumentation().runOnMainSync(action)
        }

        fun await(condition: () -> Boolean) {
            val deadline = SystemClock.uptimeMillis() + 10000
            while (SystemClock.uptimeMillis() < deadline) {
                var complete = false
                onMain { complete = condition() }
                if (complete) return
                SystemClock.sleep(40)
            }
            throw AssertionError("Text card editing did not settle")
        }

        fun close() {
            main?.let { closing ->
                onMain { closing.finish() }
                await { closing.isDestroyed }
            }
        }
    }

    companion object {
        private fun field(owner: Any, name: String): Any? =
            owner.javaClass.getDeclaredField(name).apply { isAccessible = true }.get(owner)
    }
}
