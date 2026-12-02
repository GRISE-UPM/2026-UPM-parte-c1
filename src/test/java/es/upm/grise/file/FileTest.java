package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;

	@BeforeEach
	void setUp() {
		location = Mockito.mock(Location.class);
	}

	private static long expectedCRC32(byte[] bytes) {
		CRC32 crc = new CRC32();
		crc.update(bytes);
		return crc.getValue();
	}

	// ---------- Constructor ----------

	@Test
	void tc01_constructorContentIsEmptyNotNull() {
		File file = new File(FileType.PROPERTY, location);

		List<Character> content = file.getContent();

		assertNotNull(content);
		assertTrue(content.isEmpty());
	}

	@Test
	void tc02_constructorAssignsType() {
		File file = new File(FileType.IMAGE, location);

		FileType type = file.getType();

		assertEquals(FileType.IMAGE, type);
	}

	@Test
	void tc03_constructorAssignsLocation() {
		File file = new File(FileType.PROPERTY, location);

		Location result = file.getLocation();

		assertEquals(location, result);
	}

	// ---------- addProperty ----------

	@Test
	void tc04_addPropertyAppendsToExistingContent() throws Exception {
		File file = new File(FileType.PROPERTY, location);

		file.addProperty("A=1".toCharArray());
		file.addProperty("B=2".toCharArray());

		assertEquals(List.of('A', '=', '1', 'B', '=', '2'), file.getContent());
	}

	@Test
	void tc05_addPropertyNullContentThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location);

		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
	}

	@Test
	void tc06_addPropertyOnImageThrowsWrongFileType() {
		File file = new File(FileType.IMAGE, location);
		char[] property = "DATE=20250919".toCharArray();

		assertThrows(WrongFileTypeException.class, () -> file.addProperty(property));
	}

	@Test
	void tc07_addPropertyNullCheckedBeforeType() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
	}

	@Test
	void tc08_addPropertyTypeCheckedBeforeFormat() {
		File file = new File(FileType.IMAGE, location);
		char[] invalidFormat = "DATE20250919".toCharArray();

		assertThrows(WrongFileTypeException.class, () -> file.addProperty(invalidFormat));
	}

	@Test
	void tc09_addPropertyWithoutSeparatorThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location);
		char[] noSeparator = "DATE20250919".toCharArray();

		assertThrows(InvalidContentException.class, () -> file.addProperty(noSeparator));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void tc10_addPropertyWithTwoSeparatorsThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location);
		char[] twoSeparators = "A=B=C".toCharArray();

		assertThrows(InvalidContentException.class, () -> file.addProperty(twoSeparators));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void tc11_addPropertyWithEmptyKeyThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location);
		char[] emptyKey = "=20250919".toCharArray();

		assertThrows(InvalidContentException.class, () -> file.addProperty(emptyKey));
	}

	@Test
	void tc12_addPropertyWithEmptyValueThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location);
		char[] emptyValue = "DATE=".toCharArray();

		assertThrows(InvalidContentException.class, () -> file.addProperty(emptyValue));
	}

	// ---------- addImageBytes ----------

	@Test
	void tc13_addImageBytesAppendsAndAcceptsBoundaries0And255() throws Exception {
		File file = new File(FileType.IMAGE, location);

		file.addImageBytes(new char[] { 0, 137 });
		file.addImageBytes(new char[] { 255 });

		assertEquals(List.of((char) 0, (char) 137, (char) 255), file.getContent());
	}

	@Test
	void tc14_addImageBytesWith256ThrowsWrongEncodingAndKeepsContent() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes(new char[] { 1 });
		char[] outOfRange = { 10, 256 };

		assertThrows(WrongEncodingException.class, () -> file.addImageBytes(outOfRange));
		assertEquals(List.of((char) 1), file.getContent());
	}

	@Test
	void tc15_addImageBytesNullContentThrowsInvalidContent() {
		File file = new File(FileType.IMAGE, location);

		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
	}

	@Test
	void tc16_addImageBytesOnPropertyThrowsWrongFileType() {
		File file = new File(FileType.PROPERTY, location);
		char[] imageBytes = { 137, 80 };

		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(imageBytes));
	}

	@Test
	void tc17_addImageBytesTypeCheckedBeforeEncoding() {
		File file = new File(FileType.PROPERTY, location);
		char[] outOfRange = { 256 };

		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(outOfRange));
	}

	// ---------- getCRC32 ----------

	@Test
	void tc18_getCRC32OfEmptyContentIsZero() {
		File file = new File(FileType.PROPERTY, location);

		long crc = file.getCRC32();

		assertEquals(0L, crc);
	}

	@Test
	void tc19_getCRC32OfImageUsesLeastSignificantByte() throws Exception {
		File file = new File(FileType.IMAGE, location);
		file.addImageBytes(new char[] { 0x89, 'P', 'N', 'G' });
		long expected = expectedCRC32(new byte[] { (byte) 0x89, 0x50, 0x4E, 0x47 });

		long crc = file.getCRC32();

		assertEquals(expected, crc);
	}

	@Test
	void tc20_getCRC32OfPropertyUsesTwoBytesBigEndian() throws Exception {
		File file = new File(FileType.PROPERTY, location);
		file.addProperty(new char[] { 'K', '=', '\u20AC' });
		long expected = expectedCRC32(new byte[] { 0x00, 0x4B, 0x00, 0x3D, 0x20, (byte) 0xAC });

		long crc = file.getCRC32();

		assertEquals(expected, crc);
	}
}