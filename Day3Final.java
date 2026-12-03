import java.util.*;
import java.nio.file.*;

public class Day3Part2 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day3.txt");
		List<String> input = Files.readAllLines(inputPath);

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
					for (int r = 0; r < s; r++) {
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
}
