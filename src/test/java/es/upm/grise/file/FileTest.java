package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Paths;

import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	@Test
	void constructorInitializesEmptyContentAndKeepsTypeAndLocation() {
		Location location = () -> Paths.get("resources", "file");
		for (FileType type : FileType.values()) {
			File file = new File(type, location);
			assertNotNull(file.getContent());
			assertTrue(file.getContent().isEmpty());
			assertSame(type, file.getType());
			assertSame(location, file.getLocation());
		}
	}

	@Test
	void constructorKeepsNullLocation() {
		assertNull(new File(FileType.PROPERTY, null).getLocation());
	}

	@Test
	void instancesHaveIndependentContent() throws Exception {
		File first = new File(FileType.PROPERTY, null);
		File second = new File(FileType.PROPERTY, null);
		assertNotSame(first.getContent(), second.getContent());
		first.addProperty("A=B".toCharArray());
		assertTrue(second.getContent().isEmpty());
	}

	@Test
	void addPropertyStoresTheSpecifiedExample() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("DATE=20250919".toCharArray());
		assertContent(file, "DATE=20250919".toCharArray());
	}

	@Test
	void addPropertyAppendsWithoutAddingSeparators() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=B".toCharArray());
		file.addProperty("C=D".toCharArray());
		assertContent(file, "A=BC=D".toCharArray());
	}

	@Test
	void addPropertyPreservesUnicodeAndWhitespace() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		char[] property = " \u0100=\u4e2d\ud83d\ude00 ".toCharArray();
		file.addProperty(property);
		assertContent(file, property);
	}

	@Test
	void addPropertyRejectsNullOnEitherFileType() {
		for (FileType type : FileType.values()) {
			File file = new File(type, null);
			assertThrows(InvalidContentException.class, () -> file.addProperty(null));
			assertTrue(file.getContent().isEmpty());
		}
	}

	@Test
	void addPropertyRejectsImageFiles() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[] { 137, 80, 78, 71 });
		assertThrows(WrongFileTypeException.class, () -> file.addProperty("A=B".toCharArray()));
		assertContent(file, new char[] { 137, 80, 78, 71 });
	}

	@Test
	void addPropertyRejectsMalformedPairsWithoutChangingExistingContent() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=B".toCharArray());
		// A pair needs a non-empty key and value, separated by exactly one '='.
		for (String invalid : new String[] { "", "key", "=value", "key=", "=", "a=b=c", "a==b" }) {
			assertThrows(InvalidContentException.class,
					() -> file.addProperty(invalid.toCharArray()), invalid);
			assertContent(file, "A=B".toCharArray());
		}
	}

	@Test
	void addPropertyRejectsNullWithoutChangingExistingContent() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=B".toCharArray());
		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
		assertContent(file, "A=B".toCharArray());
	}

	@Test
	void addPropertyDoesNotRetainTheInputArray() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		char[] input = "A=B".toCharArray();
		file.addProperty(input);
		input[0] = 'Z';
		assertContent(file, "A=B".toCharArray());
	}

	@Test
	void addImageBytesAcceptsTheEntireByteRange() throws Exception {
		File file = new File(FileType.IMAGE, null);
		char[] bytes = new char[256];
		for (int i = 0; i < bytes.length; i++) {
			bytes[i] = (char) i;
		}
		file.addImageBytes(bytes);
		assertContent(file, bytes);
	}

	@Test
	void addImageBytesAppendsToExistingContent() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[] { 137, 80 });
		file.addImageBytes(new char[] { 78, 71, 0, 255 });
		assertContent(file, new char[] { 137, 80, 78, 71, 0, 255 });
	}

	@Test
	void addImageBytesAcceptsEmptyFragments() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[0]);
		assertTrue(file.getContent().isEmpty());
		file.addImageBytes(new char[] { 255 });
		file.addImageBytes(new char[0]);
		assertContent(file, new char[] { 255 });
	}

	@Test
	void addImageBytesRejectsNullOnEitherFileType() {
		for (FileType type : FileType.values()) {
			File file = new File(type, null);
			assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
			assertTrue(file.getContent().isEmpty());
		}
	}

	@Test
	void addImageBytesRejectsPropertyFilesWithoutChangingTheirContent() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=B".toCharArray());
		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[] { 0, 255 }));
		assertContent(file, "A=B".toCharArray());
	}

	@Test
	void addImageBytesRejectsEmptyFragmentsOnPropertyFiles() {
		File file = new File(FileType.PROPERTY, null);
		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[0]));
		assertTrue(file.getContent().isEmpty());
	}

	@Test
	void addImageBytesRejectsCharactersAbove255() {
		File file = new File(FileType.IMAGE, null);
		for (char invalid : new char[] { 256, 257, Character.MAX_VALUE }) {
			assertThrows(WrongEncodingException.class, () -> file.addImageBytes(new char[] { invalid }));
			assertTrue(file.getContent().isEmpty());
		}
	}

	@Test
	void addImageBytesValidatesTheWholeFragmentBeforeAppending() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[] { 137, 80 });
		for (char[] invalid : new char[][] { { 256, 1, 2 }, { 1, 256, 2 }, { 1, 2, 256 } }) {
			assertThrows(WrongEncodingException.class, () -> file.addImageBytes(invalid));
			assertContent(file, new char[] { 137, 80 });
		}
	}

	@Test
	void addImageBytesRejectsNullWithoutChangingExistingContent() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[] { 0, 255 });
		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
		assertContent(file, new char[] { 0, 255 });
	}

	@Test
	void addImageBytesDoesNotRetainTheInputArray() throws Exception {
		File file = new File(FileType.IMAGE, null);
		char[] input = { 0, 255 };
		file.addImageBytes(input);
		input[0] = 100;
		assertContent(file, new char[] { 0, 255 });
	}

	@Test
	void getCRC32ReturnsZeroForEmptyContentOnEitherFileType() {
		for (FileType type : FileType.values()) {
			assertEquals(0L, new File(type, null).getCRC32());
		}
	}

	@Test
	void getCRC32MatchesTheStandardImageCheckVector() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes("123456789".toCharArray());
		// Standard CRC-32 check value; also verifies an unsigned result above Integer.MAX_VALUE.
		assertEquals(0xcbf43926L, file.getCRC32());
	}

	@Test
	void getCRC32UsesOneBytePerImageCharacterIncludingZeroAndHighBytes() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes(new char[] { 0, 127, 128, 255 });
		assertEquals(0x686887b7L, file.getCRC32());
	}

	@Test
	void getCRC32UsesBothBytesOfAsciiPropertyCharactersWithoutABom() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("A=B".toCharArray());
		// Reference CRC of bytes 00 41 00 3d 00 42 (UTF-16BE, no BOM).
		assertEquals(0x60308625L, file.getCRC32());
	}

	@Test
	void getCRC32PreservesUnicodeHighBytesAndSurrogatePairs() throws Exception {
		File file = new File(FileType.PROPERTY, null);
		file.addProperty("\u0100=\u4e2d\ud83d\ude00".toCharArray());
		// Reference CRC of bytes 01 00 00 3d 4e 2d d8 3d de 00.
		assertEquals(0x19174857L, file.getCRC32());
	}

	@Test
	void getCRC32IncludesAllAppendedImageFragmentsAndDoesNotMutateContent() throws Exception {
		File file = new File(FileType.IMAGE, null);
		file.addImageBytes("1234".toCharArray());
		file.getCRC32();
		file.addImageBytes("56789".toCharArray());
		assertEquals(0xcbf43926L, file.getCRC32());
		assertEquals(0xcbf43926L, file.getCRC32());
		assertContent(file, "123456789".toCharArray());
	}

	@Test
	void getCRC32IncludesAllAppendedPropertiesAndDoesNotMutateContent() throws Exception {
		File fragmented = new File(FileType.PROPERTY, null);
		fragmented.addProperty("A=B".toCharArray());
		fragmented.getCRC32();
		fragmented.addProperty("C=D".toCharArray());
		// Independent reference CRC for the concatenated UTF-16BE content A=BC=D.
		assertEquals(0x22a89246L, fragmented.getCRC32());
		assertEquals(0x22a89246L, fragmented.getCRC32());
		assertContent(fragmented, "A=BC=D".toCharArray());
	}

	private static void assertContent(File file, char[] expected) {
		assertEquals(expected.length, file.getContent().size());
		for (int i = 0; i < expected.length; i++) {
			assertEquals(Character.valueOf(expected[i]), file.getContent().get(i), "Character at index " + i);
		}
	}

}
