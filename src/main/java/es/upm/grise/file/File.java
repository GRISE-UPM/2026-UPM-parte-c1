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
		if (this.type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}
		if (!isValidProperty(content)) {
			throw new InvalidContentException();
		}
		for (char c : content) {
			this.content.add(c);
		}
	}

	/*
	 * Method to code/test
	 */

	public void addImageBytes(char[] content) throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (this.type == FileType.PROPERTY) {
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
			// Only least significant byte (8-bit PNG)
			bytes = new byte[content.size()];
			for (int i = 0; i < content.size(); i++) {
				bytes[i] = (byte) (content.get(i) & 0xFF);
			}
		} else {
			// Both bytes of each char (UTF-16)
			bytes = new byte[content.size() * 2];
			for (int i = 0; i < content.size(); i++) {
				char c = content.get(i);
				bytes[i * 2] = (byte) (c & 0xFF);          // low byte
				bytes[i * 2 + 1] = (byte) ((c >> 8) & 0xFF); // high byte
			}
		}

		return FileUtils.calculateCRC32(bytes);
	}

	/*
	 * Helper method to validate key=value format
	 */

	private boolean isValidProperty(char[] content) {
		if (content.length == 0) {
			return false;
		}
		int equalsCount = 0;
		int equalsIndex = -1;
		for (int i = 0; i < content.length; i++) {
			if (content[i] == '=') {
				equalsCount++;
				equalsIndex = i;
			}
		}
		if (equalsCount != 1) {
			return false;
		}
		// Key must be non-empty (before '=') and value must be non-empty (after '=')
		return equalsIndex > 0 && equalsIndex < content.length - 1;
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