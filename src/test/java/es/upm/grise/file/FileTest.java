package es.upm.grise.file;

import static org.junit.jupiter.api.Assertions.*;

import java.util.ArrayList;

import org.junit.jupiter.api.Test;

class FileTest {

    @Test
    void smokeTest() {
        assertTrue(true);
    }

    // =====================================================
    // Constructor
    // =====================================================

    @Test
    void constructorInitializesAttributesCorrectly() {

        Location location = new Location();

        File file = new File(FileType.PROPERTY, location);

        assertNotNull(file.getContent());
        assertTrue(file.getContent().isEmpty());
        assertEquals(FileType.PROPERTY, file.getType());
        assertEquals(location, file.getLocation());
    }

    // =====================================================
    // addProperty()
    // =====================================================

    @Test
    void addPropertyAddsContentCorrectly() {

        File file = new File(FileType.PROPERTY, new Location());

        char[] content = "DATE=20250919".toCharArray();

        file.addProperty(content);

        assertEquals(content.length, file.getContent().size());
    }

    @Test
    void addPropertyAppendsToExistingContent() {

        File file = new File(FileType.PROPERTY, new Location());

        file.addProperty("A=1".toCharArray());
        file.addProperty("B=2".toCharArray());

        assertEquals(6, file.getContent().size());
    }

    @Test
    void addPropertyThrowsExceptionWhenContentIsNull() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addProperty(null));
    }

    @Test
    void addPropertyThrowsExceptionForImageFile() {

        File file = new File(FileType.IMAGE, new Location());

        assertThrows(
                WrongFileTypeException.class,
                () -> file.addProperty("A=1".toCharArray()));
    }

    @Test
    void addPropertyThrowsExceptionWithoutEquals() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addProperty("INVALID".toCharArray()));
    }

    @Test
    void addPropertyThrowsExceptionWithSeveralEquals() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addProperty("A=B=C".toCharArray()));
    }

    @Test
    void addPropertyThrowsExceptionWhenStartsWithEquals() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addProperty("=VALUE".toCharArray()));
    }

    @Test
    void addPropertyThrowsExceptionWhenEndsWithEquals() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addProperty("KEY=".toCharArray()));
    }

    // =====================================================
    // addImageBytes()
    // =====================================================

    @Test
    void addImageBytesAddsContentCorrectly() {

        File file = new File(FileType.IMAGE, new Location());

        char[] data = {1, 2, 3, 4};

        file.addImageBytes(data);

        assertEquals(4, file.getContent().size());
    }

    @Test
    void addImageBytesAppendsContent() {

        File file = new File(FileType.IMAGE, new Location());

        file.addImageBytes(new char[] {1, 2});
        file.addImageBytes(new char[] {3, 4});

        assertEquals(4, file.getContent().size());
    }

    @Test
    void addImageBytesThrowsExceptionWhenContentIsNull() {

        File file = new File(FileType.IMAGE, new Location());

        assertThrows(
                InvalidContentException.class,
                () -> file.addImageBytes(null));
    }

    @Test
    void addImageBytesThrowsExceptionForPropertyFile() {

        File file = new File(FileType.PROPERTY, new Location());

        assertThrows(
                WrongFileTypeException.class,
                () -> file.addImageBytes(new char[] {1, 2}));
    }

    @Test
    void addImageBytesThrowsExceptionWhenByteValueIsGreaterThan255() {

        File file = new File(FileType.IMAGE, new Location());

        char[] data = {(char) 256};

        assertThrows(
                WrongEncodingException.class,
                () -> file.addImageBytes(data));
    }

    // =====================================================
    // getCRC32()
    // =====================================================

    @Test
    void getCRC32ReturnsZeroWhenContentIsEmpty() {

        File file = new File(FileType.PROPERTY, new Location());

        assertEquals(0, file.getCRC32());
    }

    @Test
    void getCRC32PropertyReturnsValue() {

        File file = new File(FileType.PROPERTY, new Location());

        file.addProperty("A=1".toCharArray());

        long crc = file.getCRC32();

        assertNotEquals(0, crc);
    }

    @Test
    void getCRC32ImageReturnsValue() {

        File file = new File(FileType.IMAGE, new Location());

        file.addImageBytes(new char[] {1, 2, 3, 4});

        long crc = file.getCRC32();

        assertNotEquals(0, crc);
    }
}