package com.example.lembretes.presentation.viewmodel

import android.util.Log
import com.example.lembretes.domain.model.StickyNoteDomain
import com.example.lembretes.domain.usecase.sticknote.DeleteStickNoteUseCase
import com.example.lembretes.domain.usecase.sticknote.GetStickyNoteUseCase
import com.example.lembretes.domain.usecase.sticknote.UpdateStickNoteUseCase
import com.example.lembretes.domain.usecase.sticknote.ValidateStickNoteUseCase
import com.example.lembretes.presentation.model.StickNoteEnumFilterType
import com.example.lembretes.utils.TestDispatcherRule
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(MockitoJUnitRunner::class)
class StickNoteViewmodelTest {

    @get:Rule
    val dispatcherRule = TestDispatcherRule()

    @Mock
    lateinit var getNotes: GetStickyNoteUseCase

    @Mock
    lateinit var updateNote: UpdateStickNoteUseCase

    @Mock
    lateinit var deleteNote: DeleteStickNoteUseCase

    @Mock
    lateinit var validateNote: ValidateStickNoteUseCase

    @Test
    fun ShouldVerifStateInitialIsAEmptyList() = runTest {
        val viewModel = createViewModel()
        runCurrent()

        assertThat(viewModel.uiState.value.listData).isEmpty()
    }

    @Test
    fun getStickNotes_must_return_a_lis_of_sstickNote() = runTest {
        val reminders = listOf(sampleReminder)
        val viewModel = createViewModel(allNotes = reminders)

        viewModel.alterFilterType(StickNoteEnumFilterType.All)
        runCurrent()

        assertThat(viewModel.uiState.value.listData).isEqualTo(reminders)
    }

    @Test
    fun updateNotificatioStickNote() = runTest {
        val reminder = sampleReminder.copy(isRemember = true)
        Mockito.`when`(validateNote.validateUpdateNotifcation(reminder.dateTime)).thenReturn(true)
        val viewModel = createViewModel()
        val callbackMessages = mutableListOf<String?>()

        Mockito.mockStatic(Log::class.java).use {
            viewModel.updateNotificatioStickNote(reminder) { callbackMessages.add(it) }
            runCurrent()
        }

        Mockito.verify(updateNote).updateNotificatioStickNote(requireNotNull(reminder.id), true)
        assertThat(callbackMessages).containsExactly(null as String?)
    }

    @Test
    fun getStickNotesToday_must_return_stickNote_of_today() = runTest {
        val reminders = listOf(sampleReminder)
        val viewModel = createViewModel(todayNotes = reminders)
        runCurrent()

        assertThat(viewModel.uiState.value.listData).isEqualTo(reminders)
        assertThat(viewModel.uiState.value.filterType).isEqualTo(StickNoteEnumFilterType.Today)
    }

    @Test
    fun insertStickNote() {}

    private suspend fun createViewModel(
        allNotes: List<StickyNoteDomain> = emptyList(),
        todayNotes: List<StickyNoteDomain> = emptyList(),
    ): StickNoteViewmodel {
        Mockito.`when`(getNotes.getStickyNotes()).thenReturn(flowOf(allNotes))
        Mockito.`when`(getNotes.getStickNotesToday()).thenReturn(flowOf(todayNotes))
        return StickNoteViewmodel(getNotes, updateNote, deleteNote, validateNote)
    }

    private val sampleReminder = StickyNoteDomain(
        id = 1,
        name = "ler e caminhar",
        description = "caminhar duas horas e ler",
        dateTime = 1_694_304_000_000L,
        isRemember = false,
        noticafitionId = 12234,
        tags = mutableListOf()
    )
}
