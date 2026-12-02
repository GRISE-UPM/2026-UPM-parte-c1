package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.mockStatic;
import static org.mockito.Mockito.never;

import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.mockito.Mockito;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;
	private File propertyFile;
	private File imageFile;

	@BeforeEach
	void setUp() {
		location = mock(Location.class);
		Mockito.when(location.getLocation()).thenReturn(Path.of("resources", "file.txt"));
		propertyFile = new File(FileType.PROPERTY, location);
		imageFile = new File(FileType.IMAGE, location);
	}

	/*
	 * Helpers
	 */

	private static List<Character> chars(String s) {
		List<Character> list = new ArrayList<>();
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

	/*
	 * Constructor
	 */

	@Nested
	class Constructor {

		@Test
		void contentIsEmptyButNotNull() {
			assertNotNull(propertyFile.getContent());
			assertTrue(propertyFile.getContent().isEmpty());
		}

		@Test
		void contentIsEmptyButNotNullForImage() {
			assertNotNull(imageFile.getContent());
			assertTrue(imageFile.getContent().isEmpty());
		}

		@Test
		void typeIsAssignedFromConstructor() {
			assertEquals(FileType.PROPERTY, propertyFile.getType());
			assertEquals(FileType.IMAGE, imageFile.getType());
		}

		@Test
		void locationIsAssignedFromConstructor() {
			assertSame(location, propertyFile.getLocation());
			assertSame(location, imageFile.getLocation());
		}

		@Test
		void locationIsNotQueriedDuringConstruction() {
			Location otherLocation = mock(Location.class);
			new File(FileType.PROPERTY, otherLocation);
			Mockito.verifyNoInteractions(otherLocation);
		}
	}

	/*
	 * addProperty
	 */

	@Nested
	class AddProperty {

		@Test
		void addsKeyValueToEmptyContent() throws Exception {
			propertyFile.addProperty("DATE=20250919".toCharArray());
			assertEquals(chars("DATE=20250919"), propertyFile.getContent());
		}

		@Test
		void appendsToExistingContent() throws Exception {
			propertyFile.addProperty("DATE=20250919".toCharArray());
			propertyFile.addProperty("NAME=file".toCharArray());
			assertEquals(chars("DATE=20250919NAME=file"), propertyFile.getContent());
		}

		@Test
		void acceptsSingleCharacterKeyAndValue() throws Exception {
			propertyFile.addProperty("a=b".toCharArray());
			assertEquals(chars("a=b"), propertyFile.getContent());
		}

		@Test
		void acceptsUnicodeCharacters() throws Exception {
			propertyFile.addProperty("PRECIO=10€".toCharArray());
			assertEquals(chars("PRECIO=10€"), propertyFile.getContent());
		}

		@Test
		void nullContentThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
			assertTrue(propertyFile.getContent().isEmpty());
		}

		@Test
		void imageFileThrowsWrongFileTypeException() {
			assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("DATE=20250919".toCharArray()));
			assertTrue(imageFile.getContent().isEmpty());
		}

		@Test
		void nullContentOnImageFileThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> imageFile.addProperty(null));
		}

		@Test
		void invalidFormatOnImageFileThrowsWrongFileTypeException() {
			assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("DATE".toCharArray()));
		}

		@Test
		void emptyArrayThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
		}

		@Test
		void missingSeparatorThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE20250919".toCharArray()));
		}

		@Test
		void emptyKeyThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=20250919".toCharArray()));
		}

		@Test
		void emptyValueThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE=".toCharArray()));
		}

		@Test
		void onlySeparatorThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
		}

		@Test
		void severalSeparatorsThrowInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=B=C".toCharArray()));
		}

		@Test
		void invalidContentDoesNotModifyExistingContent() throws Exception {
			propertyFile.addProperty("DATE=20250919".toCharArray());

			assertAll(
					() -> assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null)),
					() -> assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("NAME".toCharArray())),
					() -> assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("A=B=C".toCharArray())));

			assertEquals(chars("DATE=20250919"), propertyFile.getContent());
		}
	}

	/*
	 * addImageBytes
	 */

	@Nested
	class AddImageBytes {

		private final char[] pngSignature = { 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };

		@Test
		void addsBytesToEmptyContent() throws Exception {
			imageFile.addImageBytes(pngSignature);
			assertEquals(chars(pngSignature), imageFile.getContent());
		}

		@Test
		void appendsToExistingContent() throws Exception {
			char[] chunk = { 0x00, 0x00, 0x00, 0x0D };
			imageFile.addImageBytes(pngSignature);
			imageFile.addImageBytes(chunk);

			List<Character> expected = chars(pngSignature);
			expected.addAll(chars(chunk));
			assertEquals(expected, imageFile.getContent());
		}

		@Test
		void acceptsEmptyArray() throws Exception {
			imageFile.addImageBytes(new char[0]);
			assertTrue(imageFile.getContent().isEmpty());
		}

		@Test
		void acceptsBoundaryValues() throws Exception {
			char[] boundaries = { 0, 255 };
			imageFile.addImageBytes(boundaries);
			assertEquals(chars(boundaries), imageFile.getContent());
		}

		@Test
		void nullContentThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
			assertTrue(imageFile.getContent().isEmpty());
		}

		@Test
		void propertyFileThrowsWrongFileTypeException() {
			assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(pngSignature));
			assertTrue(propertyFile.getContent().isEmpty());
		}

		@Test
		void nullContentOnPropertyFileThrowsInvalidContentException() {
			assertThrows(InvalidContentException.class, () -> propertyFile.addImageBytes(null));
		}

		@Test
		void wrongEncodingOnPropertyFileThrowsWrongFileTypeException() {
			assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 256 }));
		}

		@Test
		void characterGreaterThan255ThrowsWrongEncodingException() {
			assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 256 }));
		}

		@Test
		void maximumCharacterThrowsWrongEncodingException() {
			assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { Character.MAX_VALUE }));
		}

		@Test
		void wrongEncodingAnywhereInArrayDoesNotModifyExistingContent() throws Exception {
			imageFile.addImageBytes(pngSignature);

			assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 'A', 'B', 300 }));

			assertEquals(chars(pngSignature), imageFile.getContent());
		}
	}

	/*
	 * getCRC32
	 */

	@Nested
	class GetCRC32 {

		@Test
		void emptyPropertyFileReturnsZero() {
			assertEquals(0L, propertyFile.getCRC32());
		}

		@Test
		void emptyImageFileReturnsZero() {
			assertEquals(0L, imageFile.getCRC32());
		}

		@Test
		void emptyContentDoesNotCallFileUtils() {
			try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
				propertyFile.getCRC32();
				imageFile.getCRC32();
				fileUtils.verify(() -> FileUtils.calculateCRC32(any()), never());
			}
		}

		@Test
		void propertyFileUsesBothBytesOfEachCharacter() throws Exception {
			propertyFile.addProperty("DATE=20250919".toCharArray());

			byte[] expectedBytes = { 0, 'D', 0, 'A', 0, 'T', 0, 'E', 0, '=',
					0, '2', 0, '0', 0, '2', 0, '5', 0, '0', 0, '9', 0, '1', 0, '9' };
			assertEquals(crc32(expectedBytes), propertyFile.getCRC32());
		}

		@Test
		void propertyFileIncludesMostSignificantByte() throws Exception {
			// '€' is U+20AC: its most significant byte is not zero.
			propertyFile.addProperty("A=€".toCharArray());

			byte[] expectedBytes = { 0x00, 'A', 0x00, '=', 0x20, (byte) 0xAC };
			assertEquals(crc32(expectedBytes), propertyFile.getCRC32());
		}

		@Test
		void imageFileUsesOnlyLeastSignificantByte() throws Exception {
			char[] pngSignature = { 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };
			imageFile.addImageBytes(pngSignature);

			byte[] expectedBytes = { (byte) 0x89, 'P', 'N', 'G', 0x0D, 0x0A, 0x1A, 0x0A };
			assertEquals(crc32(expectedBytes), imageFile.getCRC32());
		}

		@Test
		void crcCoversAllAppendedContent() throws Exception {
			propertyFile.addProperty("A=1".toCharArray());
			propertyFile.addProperty("B=2".toCharArray());

			byte[] expectedBytes = { 0, 'A', 0, '=', 0, '1', 0, 'B', 0, '=', 0, '2' };
			assertEquals(crc32(expectedBytes), propertyFile.getCRC32());
		}

		@Test
		void sameContentWithDifferentTypeGivesDifferentCrc() throws Exception {
			propertyFile.addProperty("A=1".toCharArray());
			imageFile.addImageBytes("A=1".toCharArray());

			assertEquals(crc32(new byte[] { 0, 'A', 0, '=', 0, '1' }), propertyFile.getCRC32());
			assertEquals(crc32(new byte[] { 'A', '=', '1' }), imageFile.getCRC32());
		}

		@Test
		void propertyFileDelegatesToFileUtilsWithBothBytes() throws Exception {
			propertyFile.addProperty("A=€".toCharArray());
			byte[] expectedBytes = { 0x00, 'A', 0x00, '=', 0x20, (byte) 0xAC };

			try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
				fileUtils.when(() -> FileUtils.calculateCRC32(any())).thenReturn(42L);

				assertEquals(42L, propertyFile.getCRC32());
				fileUtils.verify(() -> FileUtils.calculateCRC32(expectedBytes));
			}
		}

		@Test
		void imageFileDelegatesToFileUtilsWithLeastSignificantByte() throws Exception {
			imageFile.addImageBytes(new char[] { 0x89, 'P', 0xFF });
			byte[] expectedBytes = { (byte) 0x89, 'P', (byte) 0xFF };

			try (MockedStatic<FileUtils> fileUtils = mockStatic(FileUtils.class)) {
				fileUtils.when(() -> FileUtils.calculateCRC32(any())).thenReturn(7L);

				assertEquals(7L, imageFile.getCRC32());
				fileUtils.verify(() -> FileUtils.calculateCRC32(expectedBytes));
			}
		}
	}
}
