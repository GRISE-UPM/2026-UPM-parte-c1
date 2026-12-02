package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.zip.CRC32;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location;
	private File propertyFile;
	private File imageFile;

	@BeforeEach
	public void setUp() {
		// Location is an interface that depends on the file system: we mock it
		location = mock(Location.class);
		propertyFile = new File(FileType.PROPERTY, location);
		imageFile = new File(FileType.IMAGE, location);
	}

	/*
	 * Helpers
	 */

	private static ArrayList<Character> toList(char[] chars) {
		ArrayList<Character> list = new ArrayList<Character>();
		for (char c : chars) {
			list.add(c);
		}
		return list;
	}

	private static long crc32(byte[] bytes) {
		CRC32 crc = new CRC32();
		crc.update(bytes);
		return crc.getValue();
	}

	/*
	 * Constructor
	 */

	@Test
	public void constructorInitializesEmptyNotNullContent() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void constructorAssignsPropertyType() {
		assertEquals(FileType.PROPERTY, propertyFile.getType());
	}

	@Test
	public void constructorAssignsImageType() {
		assertEquals(FileType.IMAGE, imageFile.getType());
	}

	@Test
	public void constructorAssignsLocation() {
		assertSame(location, propertyFile.getLocation());
		assertSame(location, imageFile.getLocation());
	}

	/*
	 * addProperty
	 */

	@Test
	public void addPropertyAddsKeyValueToEmptyContent() throws Exception {
		char[] property = "DATE=20250919".toCharArray();

		propertyFile.addProperty(property);

		assertEquals(toList(property), propertyFile.getContent());
	}

	@Test
	public void addPropertyAppendsToExistingContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());
		propertyFile.addProperty("NAME=File".toCharArray());

		assertEquals(toList("DATE=20250919NAME=File".toCharArray()), propertyFile.getContent());
	}

	@Test
	public void addPropertyAcceptsUnicodeCharacters() throws Exception {
		char[] property = "CIUDAD=Logroño€".toCharArray();

		propertyFile.addProperty(property);

		assertEquals(toList(property), propertyFile.getContent());
	}

	@Test
	public void addPropertyNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
	}

	@Test
	public void addPropertyOnImageFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty("DATE=20250919".toCharArray()));
	}

	@Test
	public void addPropertyWithoutSeparatorThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE20250919".toCharArray()));
	}

	@Test
	public void addPropertyWithoutKeyThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=20250919".toCharArray()));
	}

	@Test
	public void addPropertyWithoutValueThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("DATE=".toCharArray()));
	}

	@Test
	public void addPropertyOnlySeparatorThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("=".toCharArray()));
	}

	@Test
	public void addPropertyEmptyContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
	}

	@Test
	public void addPropertyInvalidContentDoesNotModifyExistingContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("INVALID".toCharArray()));

		assertEquals(toList("DATE=20250919".toCharArray()), propertyFile.getContent());
	}

	/*
	 * addImageBytes
	 */

	@Test
	public void addImageBytesAddsBytesToEmptyContent() throws Exception {
		char[] bytes = { 0x89, 'P', 'N', 'G' };

		imageFile.addImageBytes(bytes);

		assertEquals(toList(bytes), imageFile.getContent());
	}

	@Test
	public void addImageBytesAppendsToExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 0x89, 'P' });
		imageFile.addImageBytes(new char[] { 'N', 'G' });

		assertEquals(toList(new char[] { 0x89, 'P', 'N', 'G' }), imageFile.getContent());
	}

	@Test
	public void addImageBytesAcceptsLimitValues() throws Exception {
		char[] bytes = { 0, 255 };

		imageFile.addImageBytes(bytes);

		assertEquals(toList(bytes), imageFile.getContent());
	}

	@Test
	public void addImageBytesAcceptsEmptyArray() throws Exception {
		imageFile.addImageBytes(new char[0]);

		assertTrue(imageFile.getContent().isEmpty());
	}

	@Test
	public void addImageBytesNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
	}

	@Test
	public void addImageBytesOnPropertyFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 0x89 }));
	}

	@Test
	public void addImageBytesCharacterGreaterThan255ThrowsWrongEncodingException() {
		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 256 }));
	}

	@Test
	public void addImageBytesWrongEncodingDoesNotModifyExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 0x89 });

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 'P', 'N', 1000 }));

		assertEquals(toList(new char[] { 0x89 }), imageFile.getContent());
	}

	/*
	 * getCRC32
	 */

	@Test
	public void getCRC32EmptyPropertyFileReturnsZero() {
		assertEquals(0L, propertyFile.getCRC32());
	}

	@Test
	public void getCRC32EmptyImageFileReturnsZero() {
		assertEquals(0L, imageFile.getCRC32());
	}

	@Test
	public void getCRC32PropertyFileUsesBothBytesOfEachCharacter() throws Exception {
		// 'A' = 0x0041, '=' = 0x003D, '€' = 0x20AC
		propertyFile.addProperty("A=€".toCharArray());

		byte[] expected = { 0x00, 0x41, 0x00, 0x3D, 0x20, (byte) 0xAC };
		assertEquals(crc32(expected), propertyFile.getCRC32());
	}

	@Test
	public void getCRC32ImageFileUsesOnlyLeastSignificantByte() throws Exception {
		imageFile.addImageBytes(new char[] { 0x89, 'P', 'N', 'G', 0xFF });

		byte[] expected = { (byte) 0x89, 'P', 'N', 'G', (byte) 0xFF };
		assertEquals(crc32(expected), imageFile.getCRC32());
	}

	@Test
	public void getCRC32IsConsistentWithFileUtils() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		byte[] expected = new byte[26];
		char[] chars = "DATE=20250919".toCharArray();
		for (int i = 0; i < chars.length; i++) {
			expected[2 * i] = (byte) (chars[i] >> 8);
			expected[2 * i + 1] = (byte) chars[i];
		}
		assertEquals(FileUtils.calculateCRC32(expected), propertyFile.getCRC32());
	}

	@Test
	public void getCRC32SameCharactersDifferByFileType() throws Exception {
		propertyFile.addProperty("A=B".toCharArray());
		imageFile.addImageBytes("A=B".toCharArray());

		assertNotEquals(propertyFile.getCRC32(), imageFile.getCRC32());
		assertEquals(crc32(new byte[] { 'A', '=', 'B' }), imageFile.getCRC32());
	}

	@Test
	public void getCRC32DoesNotModifyContent() throws Exception {
		char[] bytes = { 0x89, 'P', 'N', 'G' };
		imageFile.addImageBytes(bytes);

		imageFile.getCRC32();

		assertArrayEquals(toList(bytes).toArray(), imageFile.getContent().toArray());
	}

}
