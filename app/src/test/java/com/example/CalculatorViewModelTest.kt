package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.AngleMode
import com.example.core.CalculatorMode
import com.example.data.database.CalculatorDatabase
import com.example.data.preferences.SettingsDataStore
import com.example.data.repository.CalculatorRepository
import com.example.viewmodel.CalculatorViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class CalculatorViewModelTest {

    private lateinit var database: CalculatorDatabase
    private lateinit var repository: CalculatorRepository
    private lateinit var viewModel: CalculatorViewModel
    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, CalculatorDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val settingsDataStore = SettingsDataStore(context)
        repository = CalculatorRepository(database.historyDao(), settingsDataStore)
        viewModel = CalculatorViewModel(repository)
    }

    @After
    fun teardown() {
        database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun `standard calculation evaluates with precedence and persists history`() = runTest {
        viewModel.onDigit("2")
        viewModel.onOperator("+")
        viewModel.onDigit("3")
        viewModel.onOperator("×")
        viewModel.onDigit("4")
        assertEquals("14", viewModel.calcState.value.liveResult)

        viewModel.onEquals()
        advanceUntilIdle()

        val state = viewModel.calcState.value
        assertEquals("14", state.expression)
        assertEquals("2 + 3 × 4".replace(" ", ""), state.previousExpression.replace(" ", ""))
        assertNull(state.errorMessage)

        val savedHistory = database.historyDao().getAllHistory().first()
        assertEquals(1, savedHistory.size)
        assertEquals("14", savedHistory.first().result)

        // Delete single item
        viewModel.deleteHistoryItem(savedHistory.first().id)
        advanceUntilIdle()
        assertTrue(database.historyDao().getAllHistory().first().isEmpty())
    }

    @Test
    fun `chained operations and scientific angle mode toggle work correctly`() = runTest {
        viewModel.setMode(CalculatorMode.SCIENTIFIC)
        assertEquals(AngleMode.DEG, viewModel.calcState.value.angleMode)

        viewModel.onFunction("sin(")
        viewModel.onDigit("3")
        viewModel.onDigit("0")
        viewModel.onEquals()
        advanceUntilIdle()
        assertEquals("0.5", viewModel.calcState.value.expression)

        // Chain × 10 = 5
        viewModel.onOperator("×")
        viewModel.onDigit("1")
        viewModel.onDigit("0")
        viewModel.onEquals()
        advanceUntilIdle()
        assertEquals("5", viewModel.calcState.value.expression)
    }

    @Test
    fun `division by zero sets safe error without crashing`() = runTest {
        viewModel.onDigit("9")
        viewModel.onOperator("÷")
        viewModel.onDigit("0")
        viewModel.onEquals()
        advanceUntilIdle()

        assertEquals("Cannot divide by zero", viewModel.calcState.value.errorMessage)
    }

    @Test
    fun `unit converter computes conversions accurately`() = runTest {
        advanceUntilIdle()
        viewModel.selectConverterCategory("length")
        viewModel.selectFromUnit("km")
        viewModel.selectToUnit("m")
        viewModel.onConverterKey("AC")
        viewModel.onConverterKey("3")
        viewModel.onConverterKey(".")
        viewModel.onConverterKey("5")

        assertEquals("3500", viewModel.converterState.value.outputText)
    }
}
