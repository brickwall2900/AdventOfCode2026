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
		final boolean[] f = new boolean[slsq];
		for (int s = 1; s < sideLength; s++) {
			for (int y = 0; y < sideLength-s; y++) {
				for (int x = 0; x < sideLength-s; x++) {
					for (int r = 0; r < s; r++) {
						final int tl = i(x+r, y, sideLength);
						final int tr = i(x+s, y+r, sideLength);
						final int bl = i(x, y+s-r, sideLength); // BL???
						final int br = i(x+s-r, y+s, sideLength);

						// rlly lazy way
						if (tl >= slsq || tr >= slsq || tl < 0 || tr < 0 || br >= slsq || bl >= slsq || br < 0 || bl < 0) {
							IO.println((x+r)+","+y+" "+(x+s)+","+(y+r)+" "+x+","+(y+s-r)+" "+(x+s-r)+","+(y+s)+" at r="+r+" s=" + (s) + " is out of bounds");
							continue;
						}

						// boolean m = (f[tl] && f[tr] && f[bl] && f[br]);
						// if (m) continue;
						// boolean pr = ((f[tl]=t[tl]) && (f[tr]=t[tr]) && (f[bl]=t[bl]) && (f[br]=t[br]));
						boolean pr = (t[tl] && t[tr] && t[bl] && t[br]);
						// IO.println(x + " " + y + " on r " + r + " s " + (s) + " C1 " + t[tl] + " ;;; " + (x+r) + " " + y);
						// IO.println(x + " " + y + " on r " + r + " s " + (s) + " C2 " + t[tr] + " ;;; " + (x+s) + " " + (y+r));
						// IO.println(x + " " + y + " on r " + r + " s " + (s) + " C3 " + t[bl] + " ;;; " + (x) + " " + (y+s-r));
						// IO.println(x + " " + y + " on r " + r + " s " + (s) + " C4 " + t[br] + " ;;; " + (x+s-r) + " " + (y+s));
						squares += pr ? 1 : 0;
						// if (pr) IO.println("SOLVED");
						// IO.println();
					}
				}
			}
		}
		IO.println(squares);
	}

	public static int i(int x, int y, int s) { return (x % s) + (y * s); }
}
