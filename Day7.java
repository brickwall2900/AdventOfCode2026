import java.util.*;
import java.nio.file.*;

public class Day7 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day7.txt");
		List<String> input = Files.readAllLines(inputPath);
		Map<Object, Location> object2Location = new HashMap<>();
		Map<String, Object> identifierToObject = new HashMap<>();

		parse(input, object2Location, identifierToObject);
	}

	static void parse(List<String> lines, Map<Object, Location> object2Location, Map<String, Object> identifierToObject) {
		Parser p = new Parser();
		for (String line : lines) {
			p.parseLine(line);
			p.reset();
		}
	}

	static class Parser {
		private final Map<Object, Location> object2Location;
		private final Map<String, Object> identifierToObject;

		public Parser(Map<Object, Location> object2Location, Map<String, Object> identifierToObject) {
			this.object2Location = object2Location;
			this.identifierToObject = identifierToObject;
		}

		private int pos;
		private String line;
		private int len;

		void parseLine(String line) {
			this.line = line;
			pos = 0;
			len = line.length();

			String varName = readIdentifier();
			readLiteral("is");
			skipWhitespace();
			char p = peek();
			if (p == 'a') { // at
				readLiteral("at");
				int x = readInt32();
				readLiteral(",");
				int y = readInt32();

				Object identifier = identifierToObject.computeIfAbsent(varName, _ -> new Object());
				object2Location.put(identifier, new AbsoluteLocation(new Vector2i(x, y)));
			} else if (p == 'b') { // between
				String this = readIdentifier();
				readLiteral("and");
				String that = readIdentifier();

				Object identifier = identifierToObject.computeIfAbsent(varName, _ -> new Object());
				Object thisIdentifier = identifierToObject.computeIfAbsent(this, _ -> new Object());
				Object thatIdentifier = identifierToObject.computeIfAbsent(that, _ -> new Object());
				object2Location.put(identifier, new MidpointLocation(thisIdentifier, thatIdentifier));
			} else {
				int x = readInt32();
				readLiteral(",");
				int y = readInt32();
				readLiteral("from");
				String that = readIdentifier();

				Object identifier = identifierToObject.computeIfAbsent(varName, _ -> new Object());
				object2Location.put(identifier, new RelativeLocation(new Vector2i(x, y), that));
			}
		}

		int readInt32() {
			skipWhitespace();
			int number = 0;
			boolean negation = false;
			char signOrDigit = peek();
			negation = signOrDigit == '-';
			if (negation || signOrDigit == '+') read();
			while (true) {
				char ch = read();
				if (Character.isDigit(ch)) {
					number = (number * 10) + Integer.parseInt(String.valueOf(ch));
				} else {
					break;
				}
			}

			return number * (negation ? -1 : 1);
		}

		String readIdentifier() {
			skipWhitespace();

			StringBuilder sb = new StringBuilder();

			while (true) {
				char ch = read();
				if (Character.isLetter(ch)) {
					sb.append(ch);
				} else {
					break;
				}
			}

			return sb.toString();
		}

		void readLiteral(String literal) {
			skipWhitespace();
			for (int i = 0, c = literal.length(); i < c; i++) {
				char ch = read();
				if (literal.charAt(i) != ch) {
					throw new AssertionError(line);
				}
			}
		}

		char read() {
			return line.charAt(pos++);
		}

		char peek() {
			return line.charAt(pos + 1);
		}

		void skipWhitespace() {
			while (pos < len) {
				char ch = read();
				if (!Character.isWhitespace(ch)) break;
			}
		}
	}

	public record Vector2i(int x, int y) implements Cloneable {
		public Vector2i() { this(0, 0); }
		public Vector2i(int x, int y) { this.x = x; this.y = y; }

		public Vector2i add(Vector2i another) {
			return new Vector2i(this.x + another.x, this.y + another.y);
		}

		@Override
		public Vector2i clone() {
			return new Vector2i(this.x, this.y);
		}

		public static Vector2i midpoint(Vector2i a, Vector2i b) {
			return new Vector2i((a.x + b.x) / 2, (a.y + b.y) / 2);
		}
	}
	public interface Location {
		Vector2i evaluate(Map<Object, Location> object2Location);
	}
	public record AbsoluteLocation(Vector2i location) implements Location {
		@Override
		public Vector2i evaluate(Map<Object, Location> object2Location) {
			return location.clone();
		}
	}
	public record RelativeLocation(Vector2i offsetLocation, Object from) {
		@Override
		public Vector2i evaluate(Map<Object, Location> object2Location) {
			Vector2i objectLocation = object2Location.get(from).evaluate(object2Location);
			return objectLocation.add(offsetLocation);
		}
	}
	public record MidpointLocation(Object x, Object y) {
		@Override
		public Vector2i evaluate(Map<Object, Location> object2Location) {
			Vector2i objectLocationX = object2Location.get(x).evaluate(object2Location);
			Vector2i objectLocationY = object2Location.get(y).evaluate(object2Location);
			return Vector2i.midpoint(objectLocationX, objectLocationY);
		}
	}
}
