package com.googsu.famoussaying.data

fun Quote.noteKey(): String {
    val content = text.orEmpty().ifBlank { "명언이 없습니다." }
    val name = author.orEmpty().ifBlank { "작자 미상" }
    return "${content.length}:$content$name"
}

fun Quote.shareText(note: String): String = buildString {
    append(text.orEmpty().ifBlank { "명언이 없습니다." })
    append("\n- ")
    append(author.orEmpty().ifBlank { "작자 미상" })
    if (note.isNotBlank()) {
        append("\n\n나의 메모\n")
        append(note.trim())
    }
}
