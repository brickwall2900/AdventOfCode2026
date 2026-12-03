import java.util.*;
import java.nio.file.*;

public class Day3 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day3.txt");
		List<String> input = Files.readAllLines(inputPath);

		if (input.isEmpty() || input.size() != input.get(0).length()) {
			throw new AssertionError();
		}

		final int sideLength = input.size();
		final boolean[] t = new boolean[sideLength * sideLength];
		for (int y = 0; y < sideLength; y++) {
			for (int x = 0; x < sideLength; x++) {
				String line = input.get(y);
				t[(x % sideLength) + (y * sideLength)] = line.charAt(x) == '#';
			}
		}

		int squares = 0;
		for (int s = 1; s < sideLength; s++) {
			for (int y = 0; y < sideLength - s; y++) {
				if (y+s>sideLength-1) continue;
				for (int x = 0; x < sideLength - s; x++) {
					if (x+s>sideLength-1) continue;
					boolean pr = (t[i(x, y, sideLength)] && t[i(x+s, y, sideLength)] && t[i(x, y+s, sideLength)] && t[i(x+s, y+s, sideLength)]);
					squares += pr ? 1 : 0;

				}
			}
		}
		IO.println(squares);
	}

	public static int i(int x, int y, int s) { return (x % s) + (y * s); }
}
