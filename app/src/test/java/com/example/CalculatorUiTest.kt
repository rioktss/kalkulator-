package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.CalculatorDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.CalculatorRepository
import com.example.viewmodel.CalculatorViewModel
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalculatorUiTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var database: CalculatorDatabase
    private lateinit var viewModel: CalculatorViewModel

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CalculatorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val repository = CalculatorRepository(
            historyDao = database.historyDao(),
            settingsDataStore = SettingsDataStore(context),
        )
        viewModel = CalculatorViewModel(repository)
    }

    @After
    fun teardown() {
        database.close()
    }

    @Test
    fun `tapping circular keypad computes expression and opens iOS glass sheets`() {
        composeRule.setContent {
            CalculatorApp(viewModel = viewModel)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("key_2").performClick()
        composeRule.onNodeWithTag("key_add").performClick()
        composeRule.onNodeWithTag("key_3").performClick()
        composeRule.onNodeWithTag("key_mul").performClick()
        composeRule.onNodeWithTag("key_4").performClick()
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("display_live_result").assertTextEquals("= 14")

        composeRule.onNodeWithTag("key_eq").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("display_expression").assertTextEquals("14")

        // Toggle scientific mode
        composeRule.onNodeWithTag("top_mode_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("sci_sin").assertIsDisplayed()

        // Open History sheet
        composeRule.onNodeWithTag("top_history_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("history_list").assertIsDisplayed()
        composeRule.onNodeWithTag("history_back_button").performClick()
        composeRule.waitForIdle()

        // Open Converter sheet
        composeRule.onNodeWithTag("top_converter_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("converter_output_value").assertIsDisplayed()
        composeRule.onNodeWithTag("converter_back_button").performClick()
        composeRule.waitForIdle()

        // Open Settings sheet
        composeRule.onNodeWithTag("top_settings_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("slider_glass_opacity").assertIsDisplayed()
    }

    @Test
    fun `swiping horizontally on display deletes last character like iOS`() {
        composeRule.setContent {
            CalculatorApp(viewModel = viewModel)
        }
        composeRule.waitForIdle()

        composeRule.onNodeWithTag("key_1").performClick()
        composeRule.onNodeWithTag("key_2").performClick()
        composeRule.onNodeWithTag("key_3").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("display_expression").assertTextEquals("123")

        composeRule.onNodeWithTag("display_swipe_area").performTouchInput { swipeLeft() }
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("display_expression").assertTextEquals("12")
    }
}
