import java.util.*;
import java.nio.file.*;

public class Day3Part2 {
	public static void main(String[] args) throws Throwable {
		boolean part2 = false;
		if (args.length >= 1) {
			String opt = args[0];
			if (!opt.equalsIgnoreCase("part2")) {
				throw new IllegalArgumentException("java Day3Final.java [part2 | <none>]");
			} else {
				part2 = true;
			}
		}

		List<String> input = readLines();

		if (input.isEmpty() || input.size() != input.get(0).length()) {
			throw new AssertionError();
		}

		final int sideLength = input.size();
		final int slsq = sideLength * sideLength;
		final boolean[] t = new boolean[slsq];
		for (int y = 0; y < sideLength; y++) {
			for (int x = 0; x < sideLength; x++) {
				String line = input.get(y);
				t[(x % sideLength) + (y * sideLength)] = line.charAt(x) == '#';
			}
		}

		int squares = 0;

		for (int s = 1; s < sideLength; s++) {
			for (int y = 0; y < sideLength-s; y++) {
				for (int x = 0; x < sideLength-s; x++) {
					for (int r = 0; r < (part2 ? s : 1); r++) {
						final int tl = i(x+r, y, sideLength);
						final int tr = i(x+s, y+r, sideLength);
						final int bl = i(x, y+s-r, sideLength); // BL???
						final int br = i(x+s-r, y+s, sideLength);

						boolean yes = (t[tl] && t[tr] && t[bl] && t[br]);
						squares += yes ? 1 : 0;
					}
				}
			}
		}
		IO.println(squares);
	}

	public static int i(int x, int y, int s) { return (x % s) + (y * s); }

	// IO Functions

	public static List<String> readLines() {
		final List<String> lines = new ArrayList<>();
		String s;
		while ((s = IO.readln()) != null) {
			lines.add(s);
		}
		return lines;
	}

	public static String read() {
		final StringBuilder sb = new StringBuilder();
		String s = IO.readln();
		while (s != null) {
			sb.append(s);

			s = IO.readln();
			if (s != null) { sb.append('\n'); }
		}
		return sb.toString();
	}
}
