package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;
	private File property;
	private File image;

	@BeforeEach
	void setUp() {
		location = mock(Location.class);
		property = new File(FileType.PROPERTY, location);
		image = new File(FileType.IMAGE, location);
	}

	private static ArrayList<Character> toList(String s) {
		ArrayList<Character> list = new ArrayList<>();
		for (char c : s.toCharArray()) {
			list.add(c);
		}
		return list;
	}

	// ---------- Constructor ----------

	@Test
	void constructor_contentIsEmptyAndNotNull() {
		assertNotNull(property.getContent());
		assertTrue(property.getContent().isEmpty());
		assertNotNull(image.getContent());
		assertTrue(image.getContent().isEmpty());
	}

	@Test
	void constructor_assignsTypeAndLocation() {
		assertEquals(FileType.PROPERTY, property.getType());
		assertEquals(FileType.IMAGE, image.getType());
		assertSame(location, property.getLocation());
		assertSame(location, image.getLocation());
	}

	// ---------- addProperty ----------

	@Test
	void addProperty_validKeyValue_isAppended() throws Exception {
		property.addProperty("DATE=20250919".toCharArray());
		assertEquals(toList("DATE=20250919"), property.getContent());
	}

	@Test
	void addProperty_twice_appendsToExistingContent() throws Exception {
		property.addProperty("A=1".toCharArray());
		property.addProperty("B=2".toCharArray());
		assertEquals(toList("A=1B=2"), property.getContent());
	}

	@Test
	void addProperty_null_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty(null));
	}

	@Test
	void addProperty_onImage_throwsWrongFileType() {
		assertThrows(WrongFileTypeException.class, () -> image.addProperty("A=1".toCharArray()));
	}

	@Test
	void addProperty_nullOnImage_throwsInvalidContentFirst() {
		// la especificación lista primero la comprobación de null
		assertThrows(InvalidContentException.class, () -> image.addProperty(null));
	}

	@Test
	void addProperty_withoutEquals_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty("DATE".toCharArray()));
	}

	@Test
	void addProperty_empty_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty(new char[0]));
	}

	@Test
	void addProperty_withoutKey_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty("=value".toCharArray()));
	}

	@Test
	void addProperty_withoutValue_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty("key=".toCharArray()));
	}

	@Test
	void addProperty_invalid_doesNotModifyContent() {
		assertThrows(InvalidContentException.class, () -> property.addProperty("DATE".toCharArray()));
		assertTrue(property.getContent().isEmpty());
	}

	@Test
	void addProperty_acceptsNonLatinUnicode() throws Exception {
		property.addProperty("NOMBRE=Ñandú€".toCharArray());
		assertEquals(toList("NOMBRE=Ñandú€"), property.getContent());
	}

	// ---------- addImageBytes ----------

	@Test
	void addImageBytes_valid_isAppended() throws Exception {
		image.addImageBytes(new char[] { 0, 137, 80, 78, 71, 255 });
		assertEquals(toList("\u0000\u0089PNG\u00ff"), image.getContent());
	}

	@Test
	void addImageBytes_twice_appendsToExistingContent() throws Exception {
		image.addImageBytes(new char[] { 1, 2 });
		image.addImageBytes(new char[] { 3 });
		assertEquals(toList("\u0001\u0002\u0003"), image.getContent());
	}

	@Test
	void addImageBytes_null_throwsInvalidContent() {
		assertThrows(InvalidContentException.class, () -> image.addImageBytes(null));
	}

	@Test
	void addImageBytes_onProperty_throwsWrongFileType() {
		assertThrows(WrongFileTypeException.class, () -> property.addImageBytes(new char[] { 1 }));
	}

	@Test
	void addImageBytes_nullOnProperty_throwsInvalidContentFirst() {
		assertThrows(InvalidContentException.class, () -> property.addImageBytes(null));
	}

	@Test
	void addImageBytes_charAbove255_throwsWrongEncoding() {
		assertThrows(WrongEncodingException.class, () -> image.addImageBytes(new char[] { 1, 256 }));
	}

	@Test
	void addImageBytes_charExactly255_isAccepted() throws Exception {
		image.addImageBytes(new char[] { 255 });
		assertEquals(1, image.getContent().size());
	}

	@Test
	void addImageBytes_wrongEncoding_doesNotModifyContent() {
		assertThrows(WrongEncodingException.class, () -> image.addImageBytes(new char[] { 1, 300 }));
		assertTrue(image.getContent().isEmpty());
	}

	// ---------- getCRC32 ----------

	@Test
	void getCRC32_emptyProperty_returnsZero() {
		assertEquals(0L, property.getCRC32());
	}

	@Test
	void getCRC32_emptyImage_returnsZero() {
		assertEquals(0L, image.getCRC32());
	}

	@Test
	void getCRC32_property_usesBothBytesOfEachChar() throws Exception {
		property.addProperty("A=1".toCharArray());
		// cada char -> 2 bytes (alto, bajo)
		byte[] expected = { 0, 'A', 0, '=', 0, '1' };
		assertEquals(FileUtils.calculateCRC32(expected), property.getCRC32());
	}

	@Test
	void getCRC32_property_nonLatinCharUsesHighByte() throws Exception {
		property.addProperty("A=€".toCharArray()); // € = U+20AC
		byte[] expected = { 0, 'A', 0, '=', 0x20, (byte) 0xAC };
		assertEquals(FileUtils.calculateCRC32(expected), property.getCRC32());
	}

	@Test
	void getCRC32_image_usesOnlyLeastSignificantByte() throws Exception {
		image.addImageBytes(new char[] { 0, 137, 80, 255 });
		byte[] expected = { 0, (byte) 137, 80, (byte) 255 };
		assertEquals(FileUtils.calculateCRC32(expected), image.getCRC32());
	}

	@Test
	void getCRC32_sameCharsDifferentType_giveDifferentCRC() throws Exception {
		property.addProperty("A=1".toCharArray());
		image.addImageBytes("A=1".toCharArray());
		assertTrue(property.getCRC32() != image.getCRC32());
	}
}