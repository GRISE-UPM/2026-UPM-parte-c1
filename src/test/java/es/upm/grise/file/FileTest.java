package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.mock;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location mockLocation;
	private File propertyFile;
	private File imageFile;

	@BeforeEach
	public void setUp() {
		mockLocation = mock(Location.class);
		propertyFile = new File(FileType.PROPERTY, mockLocation);
		imageFile = new File(FileType.IMAGE, mockLocation);
	}

	/*
	 * Tests del constructor
	 */

	@Test
	public void testConstructorPropertyFile() {
		assertNotNull(propertyFile.getContent());
		assertTrue(propertyFile.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, propertyFile.getType());
		assertEquals(mockLocation, propertyFile.getLocation());
	}

	@Test
	public void testConstructorImageFile() {
		assertNotNull(imageFile.getContent());
		assertTrue(imageFile.getContent().isEmpty());
		assertEquals(FileType.IMAGE, imageFile.getType());
		assertEquals(mockLocation, imageFile.getLocation());
	}

	/*
	 * Tests de addProperty
	 */

	@Test
	public void testAddPropertyValid() throws InvalidContentException, WrongFileTypeException {
		char[] prop = "DATE=20250919".toCharArray();
		propertyFile.addProperty(prop);

		assertEquals(prop.length, propertyFile.getContent().size());
		for (int i = 0; i < prop.length; i++) {
			assertEquals(prop[i], propertyFile.getContent().get(i));
		}
	}

	@Test
	public void testAddPropertyAppendsToExistingContent() throws InvalidContentException, WrongFileTypeException {
		char[] prop1 = "KEY1=VAL1".toCharArray();
		char[] prop2 = "KEY2=VAL2".toCharArray();

		propertyFile.addProperty(prop1);
		propertyFile.addProperty(prop2);

		String expected = "KEY1=VAL1KEY2=VAL2";
		assertEquals(expected.length(), propertyFile.getContent().size());
		for (int i = 0; i < expected.length(); i++) {
			assertEquals(expected.charAt(i), propertyFile.getContent().get(i));
		}
	}

	@Test
	public void testAddPropertyNullContentThrowsException() {
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(null));
	}

	@Test
	public void testAddPropertyOnImageFileThrowsException() {
		char[] prop = "DATE=20250919".toCharArray();
		assertThrows(WrongFileTypeException.class, () -> imageFile.addProperty(prop));
	}

	@Test
	public void testAddPropertyInvalidFormatNoEqualsThrowsException() {
		char[] invalid = "INVALID_PROPERTY".toCharArray();
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(invalid));
	}

	@Test
	public void testAddPropertyInvalidFormatMissingKeyThrowsException() {
		char[] invalid = "=VALUE".toCharArray();
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(invalid));
	}

	@Test
	public void testAddPropertyInvalidFormatMissingValueThrowsException() {
		char[] invalid = "KEY=".toCharArray();
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(invalid));
	}

	@Test
	public void testAddPropertyEmptyArrayThrowsException() {
		char[] empty = new char[0];
		assertThrows(InvalidContentException.class, () -> propertyFile.addProperty(empty));
	}

	/*
	 * Tests de addImageBytes
	 */

	@Test
	public void testAddImageBytesValidBoundaryValues()
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		char[] bytes = { 0, 127, 255 };
		imageFile.addImageBytes(bytes);

		assertEquals(List.of((char) 0, (char) 127, (char) 255), imageFile.getContent());
	}

	@Test
	public void testAddImageBytesAppendsToExistingContent()
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		char[] part1 = { 10, 20 };
		char[] part2 = { 30, 40 };

		imageFile.addImageBytes(part1);
		imageFile.addImageBytes(part2);

		assertEquals(List.of((char) 10, (char) 20, (char) 30, (char) 40), imageFile.getContent());
	}

	@Test
	public void testAddImageBytesNullContentThrowsException() {
		assertThrows(InvalidContentException.class, () -> imageFile.addImageBytes(null));
	}

	@Test
	public void testAddImageBytesOnPropertyFileThrowsException() {
		char[] bytes = { 10, 20, 30 };
		assertThrows(WrongFileTypeException.class, () -> propertyFile.addImageBytes(bytes));
	}

	@Test
	public void testAddImageBytesCharGreaterThan255ThrowsException() {
		char[] invalidBytes = { 10, 256, 20 };
		assertThrows(WrongEncodingException.class, () -> imageFile.addImageBytes(invalidBytes));
		assertTrue(imageFile.getContent().isEmpty());
	}

	/*
	 * Tests de getCRC32
	 */

	@Test
	public void testGetCRC32EmptyPropertyFileReturnsZero() {
		assertEquals(0L, propertyFile.getCRC32());
	}

	@Test
	public void testGetCRC32EmptyImageFileReturnsZero() {
		assertEquals(0L, imageFile.getCRC32());
	}

	@Test
	public void testGetCRC32PropertyFileUsesTwoBytesPerChar()
			throws InvalidContentException, WrongFileTypeException {
		char[] prop = "A=€".toCharArray(); // '€' (0x20AC) requiere 2 bytes en UTF-16
		propertyFile.addProperty(prop);

		byte[] expectedBytes = new byte[prop.length * 2];
		for (int i = 0; i < prop.length; i++) {
			expectedBytes[2 * i] = (byte) ((prop[i] >> 8) & 0xFF);
			expectedBytes[2 * i + 1] = (byte) (prop[i] & 0xFF);
		}

		long expectedCRC = FileUtils.calculateCRC32(expectedBytes);
		assertEquals(expectedCRC, propertyFile.getCRC32());
	}

	@Test
	public void testGetCRC32ImageFileUsesOnlyLeastSignificantByte()
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		char[] imgBytes = { 0, 65, 255 };
		imageFile.addImageBytes(imgBytes);

		byte[] expectedBytes = new byte[] { 0, 65, (byte) 255 };
		long expectedCRC = FileUtils.calculateCRC32(expectedBytes);

		assertEquals(expectedCRC, imageFile.getCRC32());
	}

}
