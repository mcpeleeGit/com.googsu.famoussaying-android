package com.googsu.famoussaying.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class QuoteNoteTest {
    @Test fun noteIdentityUsesBothContentAndAuthorWithoutDelimiterCollisions() {
        assertNotEquals(Quote("ab", "c").noteKey(), Quote("a", "bc").noteKey())
        assertNotEquals(Quote("same", "one").noteKey(), Quote("same", "two").noteKey())
        assertEquals(Quote("same", "one", 1).noteKey(), Quote("same", "one", 2).noteKey())
    }

    @Test fun sharingIncludesMultilineNoteAndOmitsEmptyNoteSection() {
        val quote = Quote("문장", "작가")
        assertEquals("문장\n- 작가\n\n나의 메모\n첫 생각\n다음 생각", quote.shareText(" 첫 생각\n다음 생각 "))
        assertEquals("문장\n- 작가", quote.shareText(" \n "))
    }

    @Test fun missingContentUsesTheSameFallbackAsTheCard() {
        assertEquals(Quote(null, null).noteKey(), Quote("", "").noteKey())
        assertEquals("명언이 없습니다.\n- 작자 미상", Quote(null, null).shareText(""))
    }
}
