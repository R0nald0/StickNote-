package com.example.lembretes.data.repository

import com.example.lembretes.data.dao.LembreteDao
import com.example.lembretes.data.entity.LembreteEntity
import com.example.lembretes.domain.model.StickyNoteDomain
import com.example.lembretes.domain.model.toLembrete
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mock
import org.mockito.Mockito
import org.mockito.junit.MockitoJUnitRunner

@RunWith(MockitoJUnitRunner::class)
class StickNoteRepositoryImplTest {

    @Mock
    lateinit var lembreteDao: LembreteDao

    private lateinit var repository: StickNoteRepositoryImpl
    private val reminderDate = 1_694_304_000_000L

    @Before
    fun setUp() {
        repository = StickNoteRepositoryImpl(lembreteDao)
    }

    @Test
    fun getStickyNotes_must_findAll_stickNote() = runTest {
        Mockito.`when`(lembreteDao.findAll()).thenReturn(savedReminders())

        val reminders = repository.getStickyNotes().first()

        assertThat(reminders).hasSize(3)
        assertThat(reminders.first().name).isEqualTo("ler e caminhar")
    }

    @Test
    fun getStickNoteByDatePeriodic_must_return_a_flow_of_stickNotes_by_periodic_date() = runTest {
        Mockito.`when`(lembreteDao.findStickNoteByDate(reminderDate, reminderDate))
            .thenReturn(savedReminders())

        val reminders = repository.getStickByPeriodicDate(reminderDate, reminderDate).first()

        assertThat(reminders).hasSize(3)
        assertThat(reminders[1].dateTime).isEqualTo(reminderDate)
    }

    @Test
    fun insert_must_add_stickNote_in_list() = runTest {
        val reminder = StickyNoteDomain(
            id = -1,
            name = "beber agua",
            description = "beber agua a cafa 15 minutos",
            dateTime = reminderDate,
            isRemember = false,
            noticafitionId = 123,
            tags = mutableListOf()
        )
        Mockito.`when`(lembreteDao.insertLembrete(reminder.toLembrete())).thenReturn(1L)

        assertThat(repository.insert(reminder)).isEqualTo(1L)
    }

    private fun savedReminders() = listOf(
        LembreteEntity(
            id = 1,
            name = "ler e caminhar",
            description = "caminhar duas horas e ler",
            dateTime = reminderDate,
            isRemember = false,
            tags = emptyList()
        ),
        LembreteEntity(
            id = 2,
            name = "ler e caminhar",
            description = "estudar kotlin",
            dateTime = reminderDate,
            isRemember = true,
            tags = emptyList()
        ),
        LembreteEntity(
            id = 3,
            name = "desenhar",
            description = "desenhar algo",
            dateTime = reminderDate,
            isRemember = false,
            tags = emptyList()
        )
    )
}
