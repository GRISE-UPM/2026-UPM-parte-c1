package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	// First 8 bytes of any PNG file (they include values above 127)
	private static final char[] PNG_SIGNATURE = { 137, 80, 78, 71, 13, 10, 26, 10 };

	private Location location;
	private File propertyFile;
	private File imageFile;

	@BeforeEach
	public void setUp() {
		location = mock(Location.class);
		propertyFile = new File(FileType.PROPERTY, location);
		imageFile = new File(FileType.IMAGE, location);
	}

	/*
	 * Helpers
	 */

	private static List<Character> chars(String s) {
		List<Character> list = new ArrayList<Character>();
		for (char c : s.toCharArray()) {
			list.add(c);
		}
		return list;
	}

	private static List<Character> chars(char[] array) {
		return chars(new String(array));
	}

	private static long crc32(byte[] bytes) {
		CRC32 crc = new CRC32();
		crc.update(bytes);
		return crc.getValue();
	}

	private static byte[] leastSignificantBytes(char[] array) {
		byte[] bytes = new byte[array.length];
		for (int i = 0; i < array.length; i++) {
			bytes[i] = (byte) array[i];
		}
		return bytes;
	}

	/*
	 * Constructor
	 */

	@Test
	public void newFileHasEmptyNonNullContent() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
		assertNotNull(imageFile.getContent());
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void newFileKeepsTypeFromConstructor() {
		assertEquals(FileType.PROPERTY, propertyFile.getType());
		assertEquals(FileType.IMAGE, imageFile.getType());
	}

	@Test
	public void newFileKeepsLocationFromConstructor() {
		assertSame(location, propertyFile.getLocation());
		assertSame(location, imageFile.getLocation());
	}

	/*
	 * addProperty
	 */

	@Test
	public void addPropertyAddsKeyValueToEmptyContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		assertEquals(chars("DATE=20250919"), propertyFile.getContent());
	}

	@Test
	public void addPropertyAppendsToExistingContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());
		propertyFile.addProperty("NAME=logo".toCharArray());

		assertEquals(chars("DATE=20250919NAME=logo"), propertyFile.getContent());
	}

	@Test
	public void addPropertyAcceptsUnicodeCharacters() throws Exception {
		propertyFile.addProperty("CIUDAD=Logroño€".toCharArray());

		assertEquals(chars("CIUDAD=Logroño€"), propertyFile.getContent());
	}

	@Test
	public void addPropertyWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyToImageFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("DATE=20250919".toCharArray()));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithEmptyContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithoutSeparatorThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE20250919".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithoutKeyThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=20250919".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithoutValueThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithOnlySeparatorThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addPropertyWithTwoSeparatorsThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE=2025=0919".toCharArray()));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void invalidPropertyDoesNotModifyExistingContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("NAME".toCharArray()));
		assertEquals(chars("DATE=20250919"), propertyFile.getContent());
	}

	/*
	 * addImageBytes
	 */

	@Test
	public void addImageBytesAddsBytesToEmptyContent() throws Exception {
		imageFile.addImageBytes(PNG_SIGNATURE);

		assertEquals(chars(PNG_SIGNATURE), imageFile.getContent());
	}

	@Test
	public void addImageBytesAppendsToExistingContent() throws Exception {
		char[] first = { 137, 80, 78, 71 };
		char[] second = { 13, 10, 26, 10 };

		imageFile.addImageBytes(first);
		imageFile.addImageBytes(second);

		assertEquals(chars(PNG_SIGNATURE), imageFile.getContent());
	}

	@Test
	public void addImageBytesAcceptsLimitValues0And255() throws Exception {
		char[] limits = { 0, 255 };

		imageFile.addImageBytes(limits);

		assertEquals(chars(limits), imageFile.getContent());
	}

	@Test
	public void addImageBytesWithEmptyArrayKeepsContentUnchanged() throws Exception {
		imageFile.addImageBytes(PNG_SIGNATURE);
		imageFile.addImageBytes(new char[0]);

		assertEquals(chars(PNG_SIGNATURE), imageFile.getContent());
	}

	@Test
	public void addImageBytesWithNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesToPropertyFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(PNG_SIGNATURE));
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesWithCharAbove255ThrowsWrongEncodingException() {
		char[] wrong = { 137, 80, 256 };

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(wrong));
	}

	@Test
	public void addImageBytesWithWideCharThrowsWrongEncodingException() {
		char[] wrong = { '€' };

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(wrong));
	}

	@Test
	public void wrongEncodingDoesNotModifyExistingContent() throws Exception {
		imageFile.addImageBytes(PNG_SIGNATURE);
		char[] wrong = { 0, 256 };

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(wrong));
		assertEquals(chars(PNG_SIGNATURE), imageFile.getContent());
	}

	/*
	 * getCRC32
	 */

	@Test
	public void getCRC32OfEmptyPropertyFileIsZero() {
		assertEquals(0L, propertyFile.getCRC32());
	}

	@Test
	public void getCRC32OfEmptyImageFileIsZero() {
		assertEquals(0L, imageFile.getCRC32());
	}

	@Test
	public void getCRC32OfEmptyFileDoesNotCallFileUtils() {
		try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
			assertEquals(0L, imageFile.getCRC32());
			fileUtils.verify(() -> FileUtils.calculateCRC32(any()), never());
		}
	}

	@Test
	public void getCRC32OfPropertyFileUsesBothBytesOfEachChar() throws Exception {
		String property = "CIUDAD=Logroño€";
		propertyFile.addProperty(property.toCharArray());

		long expected = crc32(property.getBytes(StandardCharsets.UTF_16BE));

		assertEquals(expected, propertyFile.getCRC32());
	}

	@Test
	public void getCRC32OfPropertyFileDiffersFromLeastSignificantByteOnly() throws Exception {
		char[] property = "DATE=20250919".toCharArray();
		propertyFile.addProperty(property);

		assertNotEquals(crc32(leastSignificantBytes(property)), propertyFile.getCRC32());
	}

	@Test
	public void getCRC32OfImageFileUsesOnlyLeastSignificantByte() throws Exception {
		imageFile.addImageBytes(PNG_SIGNATURE);

		long expected = crc32(leastSignificantBytes(PNG_SIGNATURE));

		assertEquals(expected, imageFile.getCRC32());
	}

	@Test
	public void getCRC32CoversAllAppendedContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());
		propertyFile.addProperty("NAME=logo".toCharArray());

		long expected = crc32("DATE=20250919NAME=logo".getBytes(StandardCharsets.UTF_16BE));

		assertEquals(expected, propertyFile.getCRC32());
	}

	@Test
	public void getCRC32PassesImageBytesToFileUtilsAndReturnsItsValue() throws Exception {
		imageFile.addImageBytes(PNG_SIGNATURE);

		try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
			fileUtils.when(() -> FileUtils.calculateCRC32(any())).thenReturn(1234L);

			assertEquals(1234L, imageFile.getCRC32());

			ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
			fileUtils.verify(() -> FileUtils.calculateCRC32(captor.capture()));
			assertArrayEquals(leastSignificantBytes(PNG_SIGNATURE), captor.getValue());
		}
	}

	@Test
	public void getCRC32PassesPropertyBytesToFileUtilsAndReturnsItsValue() throws Exception {
		propertyFile.addProperty("K=é".toCharArray());

		try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
			fileUtils.when(() -> FileUtils.calculateCRC32(any())).thenReturn(5678L);

			assertEquals(5678L, propertyFile.getCRC32());

			ArgumentCaptor<byte[]> captor = ArgumentCaptor.forClass(byte[].class);
			fileUtils.verify(() -> FileUtils.calculateCRC32(captor.capture()));
			assertArrayEquals("K=é".getBytes(StandardCharsets.UTF_16BE), captor.getValue());
		}
	}

}
