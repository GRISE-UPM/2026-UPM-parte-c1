package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

import java.util.ArrayList;
import java.util.List;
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
		location = mock(Location.class);
		propertyFile = new File(FileType.PROPERTY, location);
		imageFile = new File(FileType.IMAGE, location);
	}

	/*
	 * Utilidades
	 */

	private static List<Character> toList(char[] chars) {
		List<Character> list = new ArrayList<Character>();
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
	public void constructorInitializesEmptyNonNullContent() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
	}

	@Test
	public void constructorAssignsType() {
		assertEquals(FileType.PROPERTY, propertyFile.getType());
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
	public void addPropertyAddsValidKeyValue() throws Exception {
		char[] property = "DATE=20250919".toCharArray();

		propertyFile.addProperty(property);

		assertEquals(toList(property), propertyFile.getContent());
	}

	@Test
	public void addPropertyAppendsToExistingContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());
		propertyFile.addProperty("NAME=logo".toCharArray());

		assertEquals(toList("DATE=20250919NAME=logo".toCharArray()), propertyFile.getContent());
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
	public void addPropertyWithoutEqualsThrowsInvalidContentException() {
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
	public void addPropertyEmptyArrayThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(new char[0]));
	}

	@Test
	public void addPropertyInvalidContentDoesNotModifyContent() throws Exception {
		propertyFile.addProperty("DATE=20250919".toCharArray());

		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty("INVALID".toCharArray()));

		assertEquals(toList("DATE=20250919".toCharArray()), propertyFile.getContent());
	}

	@Test
	public void addPropertyAcceptsUnicodeCharacters() {
		assertDoesNotThrow(() -> propertyFile.addProperty("CIUDAD=Logroño€".toCharArray()));
	}

	/*
	 * addImageBytes
	 */

	@Test
	public void addImageBytesAddsValidBytes() throws Exception {
		char[] bytes = { 0, 'P', 'N', 'G', 255 };

		imageFile.addImageBytes(bytes);

		assertEquals(toList(bytes), imageFile.getContent());
	}

	@Test
	public void addImageBytesAppendsToExistingContent() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2 });
		imageFile.addImageBytes(new char[] { 3, 4 });

		assertEquals(toList(new char[] { 1, 2, 3, 4 }), imageFile.getContent());
	}

	@Test
	public void addImageBytesNullContentThrowsInvalidContentException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
	}

	@Test
	public void addImageBytesOnPropertyFileThrowsWrongFileTypeException() {
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(new char[] { 1, 2, 3 }));
	}

	@Test
	public void addImageBytesAcceptsBoundaryValue255() {
		assertDoesNotThrow(() -> imageFile.addImageBytes(new char[] { 255 }));
	}

	@Test
	public void addImageBytesCharGreaterThan255ThrowsWrongEncodingException() {
		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 256 }));
	}

	@Test
	public void addImageBytesWrongEncodingDoesNotModifyContent() throws Exception {
		imageFile.addImageBytes(new char[] { 10 });

		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(new char[] { 20, 300, 30 }));

		assertEquals(toList(new char[] { 10 }), imageFile.getContent());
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
	public void getCRC32ImageFileUsesOnlyLeastSignificantByte() throws Exception {
		imageFile.addImageBytes(new char[] { 0x89, 'P', 'N', 'G' });

		long expected = crc32(new byte[] { (byte) 0x89, 'P', 'N', 'G' });

		assertEquals(expected, imageFile.getCRC32());
	}

	@Test
	public void getCRC32PropertyFileUsesBothBytesOfEachChar() throws Exception {
		propertyFile.addProperty("A=€".toCharArray()); // '€' = 0x20AC

		long expected = crc32(new byte[] { 0x00, 'A', 0x00, '=', 0x20, (byte) 0xAC });

		assertEquals(expected, propertyFile.getCRC32());
	}

	@Test
	public void getCRC32ImageFileIgnoresHowBytesWereAdded() throws Exception {
		imageFile.addImageBytes(new char[] { 1, 2 });
		imageFile.addImageBytes(new char[] { 3 });

		File other = new File(FileType.IMAGE, location);
		other.addImageBytes(new char[] { 1, 2, 3 });

		assertEquals(other.getCRC32(), imageFile.getCRC32());
	}

	@Test
	public void getCRC32DependsOnFileType() throws Exception {
		// "A=B" como PROPERTY (2 bytes por char) frente a los mismos chars como IMAGE (1 byte)
		propertyFile.addProperty("A=B".toCharArray());
		imageFile.addImageBytes("A=B".toCharArray());

		assertEquals(crc32(new byte[] { 0, 'A', 0, '=', 0, 'B' }), propertyFile.getCRC32());
		assertEquals(crc32(new byte[] { 'A', '=', 'B' }), imageFile.getCRC32());
	}

}
