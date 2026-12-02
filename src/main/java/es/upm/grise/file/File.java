package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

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

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (this.type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}

		String propertyStr = new String(content);
		int equalsIndex = propertyStr.indexOf('=');
		if (equalsIndex <= 0 || equalsIndex == propertyStr.length() - 1) {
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
		if (this.content.isEmpty()) {
			return 0;
		}

		byte[] bytes;
		if (this.type == FileType.IMAGE) {
			bytes = new byte[this.content.size()];
			for (int i = 0; i < this.content.size(); i++) {
				char c = this.content.get(i);
				bytes[i] = (byte) (c & 0xFF);
			}
		} else {
			bytes = new byte[this.content.size() * 2];
			for (int i = 0; i < this.content.size(); i++) {
				char c = this.content.get(i);
				bytes[2 * i] = (byte) ((c >> 8) & 0xFF);
				bytes[2 * i + 1] = (byte) (c & 0xFF);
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
