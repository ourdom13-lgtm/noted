package com.noted.app

import com.noted.app.data.tagsIn
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class TagsTest {

    @Test
    fun readsTagsOutOfTheWriting() {
        assertEquals(listOf("angkor", "travel"), tagsIn("Sunrise at Angkor #angkor #travel"))
    }

    @Test
    fun ignoresColourCodesAndAmounts() {
        assertTrue(tagsIn("paper #FFF and #1A2B3C and #123").isEmpty())
    }

    @Test
    fun acceptsKhmerTags() {
        assertEquals(listOf("ខ្មែរ"), tagsIn("ភាសា #ខ្មែរ"))
    }

    @Test
    fun doesNotMatchInTheMiddleOfAWord() {
        assertTrue(tagsIn("issue#12 and a@b.com#x").isEmpty())
    }

    @Test
    fun keepsOneCopyOfARepeatedTag() {
        assertEquals(listOf("todo"), tagsIn("#todo #todo more #todo"))
    }

    @Test
    fun stopsAtPunctuation() {
        assertEquals(listOf("todo"), tagsIn("finish this #todo, then rest"))
    }
}
