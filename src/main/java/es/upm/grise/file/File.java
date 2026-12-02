package es.upm.grise.file;

import java.util.ArrayList;

public class File {

    private ArrayList<Character> content;

    private FileType type;

    private Location location;

    /*
     * Constructor
     */
    public File(FileType type, Location location) {
        this.content = new ArrayList<>();
        this.type = type;
        this.location = location;
    }

    /*
     * Method to code/test
     */
    public void addProperty(char[] content) {

        if (content == null) {
            throw new InvalidContentException();
        }

        if (type == FileType.IMAGE) {
            throw new WrongFileTypeException();
        }

        String property = new String(content);

        int equalCount = 0;
        for (char c : content) {
            if (c == '=') {
                equalCount++;
            }
        }

        if (equalCount != 1 || property.startsWith("=") || property.endsWith("=")) {
            throw new InvalidContentException();
        }

        for (char c : content) {
            this.content.add(c);
        }
    }

    /*
     * Method to code/test
     */
    public void addImageBytes(char[] content) {

        if (content == null) {
            throw new InvalidContentException();
        }

        if (type == FileType.PROPERTY) {
            throw new WrongFileTypeException();
        }

        for (char c : content) {
            if (c > 255) {
                throw new WrongEncodingException();
            }
        }

        for (char c : content) {
            this.content.add(c);
        }
    }

    /*
     * Method to code/test
     */
    public long getCRC32() {

        if (content.isEmpty()) {
            return 0;
        }

        byte[] bytes;

        if (type == FileType.IMAGE) {

            bytes = new byte[content.size()];

            for (int i = 0; i < content.size(); i++) {
                bytes[i] = (byte) (content.get(i) & 0xFF);
            }

        } else {

            bytes = new byte[content.size() * 2];

            for (int i = 0; i < content.size(); i++) {

                char c = content.get(i);

                bytes[i * 2] = (byte) ((c >> 8) & 0xFF);
                bytes[i * 2 + 1] = (byte) (c & 0xFF);
            }
        }

        return FileUtils.calculateCRC32(bytes);
    }

    /*
     * Others getters and setters
     */

    public ArrayList<Character> getContent() {
        return content;
    }

    public FileType getType() {
        return type;
    }

    public Location getLocation() {
        return location;
    }
}