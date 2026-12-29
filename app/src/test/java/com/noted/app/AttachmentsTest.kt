package com.noted.app

import com.noted.app.data.AttachKind
import com.noted.app.data.Attachment
import com.noted.app.data.Attachments
import com.noted.app.data.Note
import com.noted.app.data.newId
import com.noted.app.data.sizeText
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/** The parts of attachments that can be reasoned about without a phone: names, sizes,
 *  which zip entries are safe to unpack, and what a note says about itself when its
 *  content is a picture rather than words. */
class AttachmentsTest {

    @Test
    fun `sizes read the way a file manager writes them`() {
        assertEquals("0 B", sizeText(0))
        assertEquals("1 KB", sizeText(1_000))
        assertEquals("840 KB", sizeText(840_000))
        assertEquals("1.2 MB", sizeText(1_200_000))
        assertEquals("2.0 GB", sizeText(2_000_000_000))
    }

    @Test
    fun `extensions follow the mime type`() {
        assertEquals("jpg", Attachments.extFor("image/jpeg"))
        assertEquals("png", Attachments.extFor("image/png"))
        assertEquals("heic", Attachments.extFor("image/heic"))
        assertEquals("pdf", Attachments.extFor("application/pdf"))
        assertEquals("bin", Attachments.extFor("application/octet-stream"))
        assertEquals("bin", Attachments.extFor(""))
    }

    @Test
    fun `only file names this app could write are unpacked from a backup`() {
        val id = newId()
        assertTrue(Attachments.isSafeEntry("$id.jpg"))
        assertTrue(Attachments.isSafeEntry("$id.bin"))
        assertFalse(Attachments.isSafeEntry("../../etc/passwd"))
        assertFalse(Attachments.isSafeEntry("not-an-id.jpg"))
        assertFalse(Attachments.isSafeEntry("$id.jpg.php"))
        assertFalse(Attachments.isSafeEntry("$id"))
        assertFalse(Attachments.isSafeEntry(""))
    }

    @Test
    fun `a note holding only a photo still has content, a label and a search hit`() {
        val photo = Attachment(name = "Sunset over Tonle Sap.jpg", mime = "image/jpeg", bytes = 1_400_000, kind = AttachKind.Photo)
        val note = Note(attachments = listOf(photo))

        assertTrue(note.hasContent)
        assertEquals("Sunset over Tonle Sap.jpg", note.label)
        assertEquals(1, note.photos.size)
        assertEquals(0, note.documents.size)
        assertTrue(note.matches("tonle"))
        assertFalse(note.matches("nothing here"))
    }

    @Test
    fun `documents and photos are counted apart`() {
        val note = Note(
            attachments = listOf(
                Attachment(mime = "image/png", kind = AttachKind.Photo),
                Attachment(mime = "application/pdf", kind = AttachKind.Document),
                Attachment(name = "voice.m4a", mime = "audio/mp4", kind = AttachKind.Document)
            )
        )
        assertEquals(1, note.photos.size)
        assertEquals(2, note.documents.size)
    }

    @Test
    fun `an unnamed attachment borrows its kind as a name`() {
        assertTrue(Attachment(kind = AttachKind.Document).label.isNotBlank())
        assertTrue(Attachment(kind = AttachKind.Photo).label.isNotBlank())
    }
}
