package dev.benedek.syncthingandroid.model

import org.junit.Assert.*
import org.junit.Test

class FolderTest {
	@Test
	fun validFolderIds() {
		assertTrue(Folder.isValidId("a"))
		assertTrue(Folder.isValidId("my-folder_1.0"))
		assertTrue(Folder.isValidId("a".repeat(630)))
		assertTrue(Folder.isValidId("-bfjdl-djfas-fadsklfjdsjfa-djfakjflsajflasjfksdjlafj-"))
		assertTrue(Folder.isValidId(" a"))
		assertTrue(Folder.isValidId("a "))
	}

	@Test
	fun invalidFolderIds() {
		assertFalse(Folder.isValidId(null))
		assertFalse(Folder.isValidId(""))
	}

	@Test
	fun addingAndRemovingDevices() {
		val folder = Folder(id = "test")

		// Initially missing
		assertNull(folder.getDevice("TEST-1"))

		// Add and find
		folder.addDevice("TEST-1")
		assertNotNull(folder.getDevice("TEST-1"))
		assertNull(folder.getDevice("TEST-2"))

		// Remove
		folder.removeDevice("TEST-1")
		assertNull(folder.getDevice("TEST-1"))
	}

}
