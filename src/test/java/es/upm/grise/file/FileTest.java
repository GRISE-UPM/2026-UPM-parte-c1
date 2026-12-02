package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.*;

import java.nio.file.Paths;
import java.util.zip.CRC32;

import org.junit.jupiter.api.Test;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

class FileTest {

	private Location location() {
		return () -> Paths.get("resources", "file");
	}

	private long crcOf(byte[] bytes) {
		CRC32 crc = new CRC32();
		crc.update(bytes);
		return crc.getValue();
	}

	@Test
	public void constructorInitializesEmptyContentTypeAndLocation() {
		Location loc = location();
		File file = new File(FileType.PROPERTY, loc);
		assertNotNull(file.getContent());
		assertTrue(file.getContent().isEmpty());
		assertEquals(FileType.PROPERTY, file.getType());
		assertSame(loc, file.getLocation());
	}

	@Test
	public void addPropertyAppendsContent() throws Exception {
		File file = new File(FileType.PROPERTY, location());
		file.addProperty("DATE=20250919".toCharArray());
		file.addProperty("A=1".toCharArray());
		assertEquals("DATE=20250919A=1", toString(file));
	}

	@Test
	public void addPropertyNullThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location());
		assertThrows(InvalidContentException.class, () -> file.addProperty(null));
	}

	@Test
	public void addPropertyOnImageThrowsWrongFileType() {
		File file = new File(FileType.IMAGE, location());
		assertThrows(WrongFileTypeException.class, () -> file.addProperty("A=1".toCharArray()));
	}

	@Test
	public void addPropertyWithoutKeyValueFormatThrowsInvalidContent() {
		File file = new File(FileType.PROPERTY, location());
		assertThrows(InvalidContentException.class, () -> file.addProperty("SIN_IGUAL".toCharArray()));
		assertThrows(InvalidContentException.class, () -> file.addProperty("=valor".toCharArray()));
		assertThrows(InvalidContentException.class, () -> file.addProperty(new char[0]));
	}

	@Test
	public void addImageBytesAppendsContent() throws Exception {
		File file = new File(FileType.IMAGE, location());
		file.addImageBytes(new char[] { 137, 80, 78, 71 });
		file.addImageBytes(new char[] { 13, 10 });
		assertEquals(6, file.getContent().size());
		assertEquals(Character.valueOf((char) 137), file.getContent().get(0));
	}

	@Test
	public void addImageBytesNullThrowsInvalidContent() {
		File file = new File(FileType.IMAGE, location());
		assertThrows(InvalidContentException.class, () -> file.addImageBytes(null));
	}

	@Test
	public void addImageBytesOnPropertyThrowsWrongFileType() {
		File file = new File(FileType.PROPERTY, location());
		assertThrows(WrongFileTypeException.class, () -> file.addImageBytes(new char[] { 1 }));
	}

	@Test
	public void addImageBytesAbove255ThrowsWrongEncoding() {
		File file = new File(FileType.IMAGE, location());
		assertThrows(WrongEncodingException.class, () -> file.addImageBytes(new char[] { 'a', 256 }));
	}

	@Test
	public void crc32OfEmptyContentIsZero() {
		assertEquals(0L, new File(FileType.PROPERTY, location()).getCRC32());
		assertEquals(0L, new File(FileType.IMAGE, location()).getCRC32());
	}

	@Test
	public void crc32OfPropertyUsesBothBytesOfEachCharacter() throws Exception {
		File file = new File(FileType.PROPERTY, location());
		file.addProperty("A=ñ".toCharArray());
		byte[] expected = new byte[] { 0, 'A', 0, '=', 0, (byte) 0xF1 };
		// 'ñ' is U+00F1: high byte 0x00, low byte 0xF1
		assertEquals(crcOf(expected), file.getCRC32());
	}

	@Test
	public void crc32OfImageUsesOnlyLeastSignificantByte() throws Exception {
		File file = new File(FileType.IMAGE, location());
		file.addImageBytes(new char[] { 0x1234 & 0xFF, 200 });
		assertEquals(crcOf(new byte[] { 0x34, (byte) 200 }), file.getCRC32());
	}

	@Test
	public void crc32IsDeterministicForSameContent() throws Exception {
		File a = new File(FileType.PROPERTY, location());
		File b = new File(FileType.PROPERTY, location());
		a.addProperty("K=V".toCharArray());
		b.addProperty("K=V".toCharArray());
		assertEquals(a.getCRC32(), b.getCRC32());
	}

	@Test
	public void addPropertyWithEmptyValueIsAccepted() throws Exception {
		File file = new File(FileType.PROPERTY, location());
		file.addProperty("A=".toCharArray());
		assertEquals("A=", toString(file));
	}

	@Test
	public void failedAddPropertyLeavesContentUnchanged() throws Exception {
		File file = new File(FileType.PROPERTY, location());
		file.addProperty("A=1".toCharArray());
		assertThrows(InvalidContentException.class, () -> file.addProperty("SIN_IGUAL".toCharArray()));
		assertEquals("A=1", toString(file));
	}

	@Test
	public void failedAddImageBytesLeavesContentUnchanged() throws Exception {
		File file = new File(FileType.IMAGE, location());
		file.addImageBytes(new char[] { 1, 2 });
		assertThrows(WrongEncodingException.class, () -> file.addImageBytes(new char[] { 'a', 256 }));
		assertEquals(2, file.getContent().size());
		assertEquals(Character.valueOf((char) 2), file.getContent().get(1));
	}

	private String toString(File file) {
		StringBuilder sb = new StringBuilder();
		for (char c : file.getContent()) {
			sb.append(c);
		}
		return sb.toString();
	}

}
