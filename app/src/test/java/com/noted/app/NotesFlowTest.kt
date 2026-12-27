package com.noted.app

import android.graphics.Bitmap
import android.view.inspector.WindowInspector
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextRange
import androidx.lifecycle.ViewModelProvider
import com.noted.app.viewmodel.NotesModel
import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35], qualifiers = "w393dp-h850dp-xxhdpi")
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NotesFlowTest {
    @get:Rule val compose = createAndroidComposeRule<MainActivity>()

    private fun capture(name: String) {
        val bitmap = compose.runOnIdle {
            val view = WindowInspector.getGlobalWindowViews().lastOrNull { it.isShown && it.height > 0 }
                ?: compose.activity.window.decorView
            Bitmap.createBitmap(view.width, view.height, Bitmap.Config.ARGB_8888).also {
                view.draw(android.graphics.Canvas(it))
            }
        }
        val directory = File("build/reports/noted").apply { mkdirs() }
        File(directory, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test fun createOrganizeAndRestore() {
        compose.waitUntil(15000) { compose.onAllNodesWithText("Japan trip").fetchSemanticsNodes().isNotEmpty() }
        capture("dashboard")
        compose.onNodeWithText("Work").performClick()
        compose.onNodeWithText("Team sync").assertIsDisplayed()
        compose.onNodeWithContentDescription("New note").performClick()
        compose.onNodeWithContentDescription("Title").performTextInput("Agenda")
        compose.onNodeWithContentDescription("Start writing…").performTextInput("Discuss the schedule")
        compose.onNodeWithText("Checklist").performClick()
        compose.onNodeWithContentDescription("List item").performTextInput("Send updates")
        compose.onNodeWithContentDescription("Add to favorites").performClick()
        capture("editor")
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("Agenda").assertIsDisplayed()
        compose.onNodeWithText("Favorites").performClick()
        compose.onNodeWithText("Agenda").assertIsDisplayed()
        compose.onNodeWithContentDescription("Options for Agenda").performClick()
        compose.onNodeWithText("Move to trash").performClick()
        compose.onNodeWithText("Agenda").assertDoesNotExist()
        compose.onNodeWithText("Folders").performClick()
        capture("folders")
        compose.onNodeWithText("Trash").performClick()
        compose.onNodeWithText("Agenda").performClick()
        compose.onNodeWithText("Restore note").performClick()
        compose.onNodeWithText("Trash is empty").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithText("Work").performClick()
        compose.onNodeWithText("Agenda").assertIsDisplayed()
    }

    @Test @Config(qualifiers = "w360dp-h756dp-xhdpi")
    fun searchEditingAndAppearance() {
        compose.waitUntil(15000) { compose.onAllNodesWithText("Notepad").fetchSemanticsNodes().isNotEmpty() }
        capture("small")
        compose.onNodeWithContentDescription("Search notes").performClick()
        compose.onNodeWithText("Search notes").performTextInput("oat")
        compose.onNodeWithText("Groceries").assertIsDisplayed()
        capture("search")
        compose.onNodeWithText("Japan trip").assertDoesNotExist()
        compose.onNodeWithContentDescription("Close search").performClick()
        compose.onNodeWithText("Japan trip").performClick()
        capture("travel")
        compose.onNodeWithContentDescription("Title").performTextReplacement("Tokyo in spring")
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithText("Japan trip").assertIsDisplayed()
        compose.onNodeWithContentDescription("Redo").performClick()
        compose.onNodeWithText("Tokyo in spring").assertIsDisplayed()
        compose.onNodeWithContentDescription("Undo").performClick()
        compose.onNodeWithText("Sticker").performClick()
        capture("stickers")
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithContentDescription("View and sort").performClick()
        capture("sort")
        compose.onNodeWithText("List").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        capture("list")
        compose.onNodeWithContentDescription("View and sort").performClick()
        compose.onNodeWithText("Grid").performClick()
        compose.onNodeWithContentDescription("Close").performClick()
        compose.onNodeWithText("Settings").performClick()
        capture("settings")
        compose.onNodeWithText("Theme").performClick()
        compose.onNodeWithText("Dark").performClick()
        compose.onNodeWithText("Notes").performClick()
        capture("dark")
        compose.onNodeWithText("Settings").performClick()
        compose.onNodeWithText("Theme").performClick()
        compose.onNodeWithText("Use device theme").performClick()
    }

    @Test fun styleAndReopen() {
        compose.waitUntil(15000) { compose.onAllNodesWithText("Notepad").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("New note").performClick()
        compose.onNodeWithContentDescription("Title").performTextInput("A day off")
        compose.onNodeWithContentDescription("Start writing…").performTextInput("Breakfast in the park")
        compose.onNodeWithContentDescription("Start writing…").performTextInputSelection(TextRange(0, 9))
        compose.onNodeWithText("Format").performClick()
        compose.onNodeWithContentDescription("Bold").performClick()
        compose.onNodeWithContentDescription("Italic").performClick()
        compose.onNodeWithContentDescription("Close formatting").performClick()
        compose.onNodeWithText("Color").performClick()
        compose.onNodeWithContentDescription("Sky").performClick()
        compose.onNodeWithText("Sticker").performClick()
        compose.onNodeWithContentDescription("Coffee").performClick()
        compose.onNodeWithText("Done").performClick()
        compose.onNodeWithText("A day off").performClick()
        compose.onNodeWithText("Breakfast in the park").assertIsDisplayed()
        compose.runOnIdle {
            val book = ViewModelProvider(compose.activity)[NotesModel::class.java].book!!
            assertEquals(3, book.notes.first { it.title == "A day off" }.runs.single().flags)
        }
        compose.onNodeWithText("Format").performClick()
        capture("styled")
        compose.onNodeWithContentDescription("Close formatting").performClick()
        compose.onNodeWithContentDescription("Note options").performClick()
        compose.onNodeWithText("Move to trash").performClick()
        compose.onNodeWithText("A day off").assertDoesNotExist()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Trash").performClick()
        compose.onNodeWithText("A day off").performClick()
        compose.onNodeWithText("Delete permanently").performClick()
        compose.onNodeWithText("Delete").performClick()
        compose.onNodeWithText("A day off").assertDoesNotExist()
    }

    @Test fun moveIntoNewFolderAndBack() {
        compose.waitUntil(15000) { compose.onAllNodesWithText("Notepad").fetchSemanticsNodes().isNotEmpty() }
        compose.onNodeWithContentDescription("Options for Groceries").performClick()
        capture("actions")
        compose.onNodeWithText("Move to folder").performClick()
        compose.onNodeWithText("New folder").performClick()
        capture("new-folder")
        compose.onNodeWithText("Folder name").performTextInput("Errands")
        compose.onNodeWithText("Create").performClick()
        compose.onNodeWithText("Folders").performClick()
        compose.onNodeWithText("Errands").performClick()
        compose.onNodeWithText("Groceries").assertIsDisplayed()
        compose.onNodeWithContentDescription("Back").performClick()
        compose.onNodeWithContentDescription("Options for Errands").performClick()
        compose.onNodeWithText("Delete folder").performClick()
        compose.onNodeWithText("Delete folder").performClick()
        compose.onNodeWithText("Unfiled").performClick()
        compose.onNodeWithText("Groceries").assertIsDisplayed()
        compose.onNodeWithContentDescription("Options for Groceries").performClick()
        compose.onNodeWithText("Move to folder").performClick()
        compose.onNodeWithText("Personal").performClick()
        compose.onNodeWithText("Groceries").assertDoesNotExist()
    }
}
