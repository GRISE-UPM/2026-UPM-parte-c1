package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

public class File {

	private static final char SEPARATOR = '=';
	private static final char MAX_IMAGE_CHAR = 255;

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
	 * Method to code/test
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
	 * Method to code/test
	 */

	public void addImageBytes(char[] content)
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}
		for (char c : content) {
			if (c > MAX_IMAGE_CHAR) {
				throw new WrongEncodingException();
			}
		}
		append(content);
	}

	/*
	 * Method to code/test
	 */

	public long getCRC32() {
		if (content.isEmpty()) {
			return 0;
		}
		return FileUtils.calculateCRC32(toBytes());
	}

	/*
	 * Auxiliary methods
	 */

	// A property must have exactly one '=' with a non-empty key before it
	// and a non-empty value after it (e.g. DATE=20250919)
	private static boolean isKeyValue(char[] property) {
		int separatorIndex = -1;
		for (int i = 0; i < property.length; i++) {
			if (property[i] == SEPARATOR) {
				if (separatorIndex != -1) {
					return false;
				}
				separatorIndex = i;
			}
		}
		return separatorIndex > 0 && separatorIndex < property.length - 1;
	}

	private void append(char[] chars) {
		for (char c : chars) {
			this.content.add(c);
		}
	}

	// IMAGE: only the least significant byte of each char (8-bit PNG).
	// PROPERTY: both bytes of each char, most significant byte first.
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
			bytes[2 * i] = (byte) (c >>> 8);
			bytes[2 * i + 1] = (byte) (c & 0xFF);
		}
		return bytes;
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
