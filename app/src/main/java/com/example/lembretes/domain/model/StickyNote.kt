package com.example.lembretes.domain.model

import android.os.Parcelable
import com.example.lembretes.data.entity.LembreteEntity
import kotlinx.android.parcel.Parcelize

typealias StickyNoteDomain =StickyNote
@Parcelize
data class StickyNote(
    val id : Int?,
    val name :String ="",
    val description :String ="",
    val dateTime: Long = 0,
    var isRemember : Boolean =false,
    val noticafitionId: Long,
    val tags:MutableList<String> = mutableListOf()
) : Parcelable


fun StickyNote.toLembrete() = LembreteEntity(
    id = this.id,
    name = this.name,
    description = this.description,
    dateTime = this.dateTime,
    noticationId = this.noticafitionId,
    isRemember = this.isRemember,
    tags = this.tags

)



