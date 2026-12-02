package es.upm.grise.file;

import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertThrows;

import static org.mockito.Mockito.mock;

class FileTest {

	@Test
	public void constructorInitializesEmptyContentTypeAndLocation() {
		Location location = mock(Location.class);

		File file = new File(FileType.PROPERTY, location);

		assertNotNull(file.getContent());
		assertTrue(file.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, file.getType());
		assertSame(location, file.getLocation());
	}

	@Test
	public void constructorStoresImageTypeAndLocation() {
		Location location = mock(Location.class);

		File file = new File(FileType.IMAGE, location);

		assertEquals(FileType.IMAGE, file.getType());
		assertSame(location, file.getLocation());
	}

	@Test
	public void addPropertyAddsContentToPropertyFile() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("DATE=20250919".toCharArray());
		file.addProperty(";STATE=OK".toCharArray());

		assertEquals("DATE=20250919;STATE=OK",
				file.getContent().stream()
						.collect(StringBuilder::new, StringBuilder::append, StringBuilder::append)
						.toString());
	}

	@Test
	public void addPropertyRejectsNullContent() {
		File file = new File(FileType.PROPERTY, null);

		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
	}

	@Test
	public void addPropertyRejectsWrongFileType() {
		File file = new File(FileType.IMAGE, null);

		assertThrows(WrongFileTypeException.class,
				() -> file.addProperty("DATE=20250919".toCharArray()));
	}

	@Test
	public void addPropertyRejectsContentWithoutKeyValueFormat() {
		File file = new File(FileType.PROPERTY, null);

		assertThrows(InvalidContentException.class,
				() -> file.addProperty("DATE".toCharArray()));
		assertThrows(InvalidContentException.class,
				() -> file.addProperty("=20250919".toCharArray()));
		assertThrows(InvalidContentException.class,
				() -> file.addProperty("DATE=".toCharArray()));
		assertThrows(InvalidContentException.class,
				() -> file.addProperty("A=B=C".toCharArray()));
	}

	@Test
	public void addImageBytesAddsContentToImageFile() throws Exception {
		File file = new File(FileType.IMAGE, null);

		file.addImageBytes(new char[]{137, 80, 78, 71});

		assertEquals(4, file.getContent().size());
		assertEquals(Character.valueOf((char) 137), file.getContent().get(0));
		assertEquals(Character.valueOf((char) 80), file.getContent().get(1));
		assertEquals(Character.valueOf((char) 78), file.getContent().get(2));
		assertEquals(Character.valueOf((char) 71), file.getContent().get(3));
	}

	@Test
	public void addImageBytesAppendsToExistingContent() throws Exception {
		File file = new File(FileType.IMAGE, null);

		file.addImageBytes(new char[]{1, 2});
		file.addImageBytes(new char[]{3, 4});

		assertEquals(4, file.getContent().size());
		assertEquals(Character.valueOf((char) 3), file.getContent().get(2));
		assertEquals(Character.valueOf((char) 4), file.getContent().get(3));
	}

	@Test
	public void addImageBytesRejectsNullContent() {
		File file = new File(FileType.IMAGE, null);

		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
	}

	@Test
	public void addImageBytesRejectsWrongFileType() {
		File file = new File(FileType.PROPERTY, null);

		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[]{1}));
	}

	@Test
	public void addImageBytesRejectsCharactersAbove255WithoutChangingContent() {
		File file = new File(FileType.IMAGE, null);

		assertThrows(WrongEncodingException.class,
				() -> file.addImageBytes(new char[]{65, 256}));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	public void imageContentAtBoundary255IsAccepted() throws Exception {
		File file = new File(FileType.IMAGE, null);

		file.addImageBytes(new char[]{0, 255});

		assertEquals(2, file.getContent().size());
		assertEquals(Character.valueOf((char) 255), file.getContent().get(1));
	}

	@Test
	public void propertyCrcUsesBothBytesOfEachCharacter() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty(new char[]{'A', '=', 0x1234});

		byte[] expectedBytes = {0, 'A', 0, '=', 0x12, 0x34};
		assertEquals(FileUtils.calculateCRC32(expectedBytes), file.getCRC32());
	}

	@Test
	public void imageCrcUsesOnlyLowByteOfEachCharacter() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[]{0x0081, 0x00FF});

		byte[] expectedBytes = {(byte) 0x81, (byte) 0xFF};
		assertEquals(FileUtils.calculateCRC32(expectedBytes), file.getCRC32());
	}

	@Test
	public void emptyFileCrcIsZero() {
		assertEquals(0, new File(FileType.PROPERTY, null).getCRC32());
		assertEquals(0, new File(FileType.IMAGE, null).getCRC32());
	}

	@Test
	public void getLocationDelegatesStoredMockLocation() {
		Location location = mock(Location.class);
		java.nio.file.Path expectedPath = java.nio.file.Paths.get("image.png");
		org.mockito.Mockito.when(location.getLocation()).thenReturn(expectedPath);

		File file = new File(FileType.IMAGE, location);

		assertSame(expectedPath, file.getLocation().getLocation());
		org.mockito.Mockito.verify(location).getLocation();
	}

	@Test
	public void wrongTypeChecksTakePrecedenceOverEncodingForPropertyFile() {
		File file = new File(FileType.PROPERTY, null);

		assertThrows(WrongFileTypeException.class,
				() -> file.addImageBytes(new char[]{256}));
	}
}
