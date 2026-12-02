package es.upm.grise.file;

import java.util.ArrayList;

import es.upm.grise.file.exceptions.InvalidContentException;
import es.upm.grise.file.exceptions.WrongEncodingException;
import es.upm.grise.file.exceptions.WrongFileTypeException;

public class File {

	private static final char KEY_VALUE_SEPARATOR = '=';
	private static final int MAX_IMAGE_VALUE = 255;

	private ArrayList<Character> content;
	private FileType type;
	private Location location;

	public File(FileType type, Location location) {
		this.content = new ArrayList<>();
		this.type = type;
		this.location = location;
	}

	public void addProperty(char[] content) throws InvalidContentException, WrongFileTypeException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.IMAGE) {
			throw new WrongFileTypeException();
		}
		if (!isKeyValuePair(content)) {
			throw new InvalidContentException();
		}
		append(content);
	}

	public void addImageBytes(char[] content)
			throws InvalidContentException, WrongFileTypeException, WrongEncodingException {
		if (content == null) {
			throw new InvalidContentException();
		}
		if (type == FileType.PROPERTY) {
			throw new WrongFileTypeException();
		}
		for (char c : content) {
			if (c > MAX_IMAGE_VALUE) {
				throw new WrongEncodingException();
			}
		}
		append(content);
	}

	public long getCRC32() {
		if (content.isEmpty()) {
			return 0;
		}
		return FileUtils.calculateCRC32(toBytes());
	}

	public ArrayList<Character> getContent() {
		return content;
	}

	public FileType getType() {
		return type;
	}

	public Location getLocation() {
		return location;
	}

	private static boolean isKeyValuePair(char[] chars) {
		int separatorIndex = -1;
		for (int i = 0; i < chars.length; i++) {
			if (chars[i] == KEY_VALUE_SEPARATOR) {
				if (separatorIndex != -1) {
					return false;
				}
				separatorIndex = i;
			}
		}
		return separatorIndex > 0 && separatorIndex < chars.length - 1;
	}

	private void append(char[] chars) {
		for (char c : chars) {
			content.add(c);
		}
	}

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
			bytes[2 * i + 1] = (byte) c;
		}
		return bytes;
	}
}