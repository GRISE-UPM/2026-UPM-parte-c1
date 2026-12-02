package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

public class File {

	private static final char KEY_VALUE_SEPARATOR = '=';
	private static final int MAX_IMAGE_CHAR_VALUE = 255;

	private ArrayList<Character> content;
	private FileType type;
	private Location location;

	/*
	 * Constructor
	 */

	public File(FileType type, Location location) {
		this.content = new ArrayList<Character>();
		this.type = type;
		this.location = location;
	}

	/*
	 * Adds a key=value pair to the content of the file.
	 */

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {

		if (content == null) {
			throw new InvalidContentException();
		}

		if (type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}

		if (!isKeyValue(content)) {
			throw new InvalidContentException();
		}

		append(content);
	}

	/*
	 * Adds part of a PNG image to the content of the file.
	 */

	public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {

		if (content == null) {
			throw new InvalidContentException();
		}

		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}

		// Validate the whole array before adding anything, so that an invalid
		// array leaves the existing content untouched.
		for (char c : content) {
			if (c > MAX_IMAGE_CHAR_VALUE) {
				throw new WrongEncodingException();
			}
		}

		append(content);
	}

	/*
	 * Calculates the CRC32 of the content of the file.
	 */

	public long getCRC32() {

		if (content.isEmpty()) {
			return 0L;
		}

		return FileUtils.calculateCRC32(toBytes());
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

	/*
	 * Private helpers
	 */

	/*
	 * A valid key=value pair has exactly one separator, a non-empty key
	 * before it and a non-empty value after it.
	 */
	private static boolean isKeyValue(char[] content) {

		int separatorIndex = -1;

		for (int i = 0; i < content.length; i++) {
			if (content[i] == KEY_VALUE_SEPARATOR) {
				if (separatorIndex != -1) {
					return false;
				}
				separatorIndex = i;
			}
		}

		return separatorIndex > 0 && separatorIndex < content.length - 1;
	}

	private void append(char[] content) {
		for (char c : content) {
			this.content.add(c);
		}
	}

	/*
	 * IMAGE files use only the least significant byte of each character
	 * (8-bit PNG). Any other file uses both bytes of each character,
	 * most significant byte first.
	 */
	private byte[] toBytes() {

		if (type == FileType.IMAGE) {
			byte[] bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) (content.get(i) & 0xFF);
			}
			return bytes;
		}

		byte[] bytes = new byte[content.size() * 2];
		for (int i = 0; i < content.size(); i++) {
			char c = content.get(i);
			bytes[2 * i] = (byte) ((c >> 8) & 0xFF);
			bytes[2 * i + 1] = (byte) (c & 0xFF);
		}
		return bytes;
	}

}
