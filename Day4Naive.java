import java.util.*;
import java.nio.file.*;

public class Day4 {
	static final int[] _toOrdinate = new int[26];
	static final char[] _fromOrdinate = new char[] { 'r', 'o', 'y', 'g', 'b', 'v' };

	static {
		_toOrdinate['r' - 'a'] = 0;
		_toOrdinate['o' - 'a'] = 1;
		_toOrdinate['y' - 'a'] = 2;
		_toOrdinate['g' - 'a'] = 3;
		_toOrdinate['b' - 'a'] = 4;
		_toOrdinate['v' - 'a'] = 5;
	}

	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day4.txt");
		List<String> input = Files.readAllLines(inputPath);
		
		int cost = 0;

		for (String line : input) {
			// simple cases
			final String withoutUnk = line.replace("?", "");
			final int lengthWithoutUnk = withoutUnk.length();
			int inc = 0;
			if (lengthWithoutUnk == 0) {
				inc += 1;
			} else if (lengthWithoutUnk == 1) {
				inc += 1;
			} else if (lengthWithoutUnk == line.length()) {
				// no unknowns
				inc += getSmallestSubstringLengthThatCorrespondsTo(line);
			} else {
				// simply bruteforce it
				inc += getSmallestSubstringLengthThatCorrespondsToWhileFuckingGuessing(line);

			}
			IO.println("Cost increase for " + line + " = +" + inc);
		}
	}

	static int getSmallestSubstringLengthThatCorrespondsTo(String s) {
		if (s.length() == 1) return 1;

		int u = 1;
		int m = s.length();
		while (u < m) {
			String b = s.substring(0, u);
			String r = b.repeat(Math.ceilDiv(m, b.length()));
			if (r.contains(s)) {
				return u;
			}
			u++;
		}
		return u;
	}

	static int getSmallestSubstringLengthThatCorrespondsToWhileFuckingGuessing(String s) {
		if (s.length() == 1) return 1;

		int u = 1;
		int m = s.length();
		while (u < m) {
			String b = s.substring(0, u);
			String r = b.repeat(Math.ceilDiv(m, b.length()));
			// sigh because string are immutable
			char[] c = r.toCharArray();
			char[] c2 = c.clone();
			int uc = r.length() - r.replace("?", "").length();
			int[] q = new int[r.length()];
			// each string to guess adds up *6
			// 6^something my ass
			while (true) {
				int w = 0;
				boolean o = false, f = true;
				while (q.length>w) {
					o = (q[w]+1+(o?_fromOrdinate.length:0))>_fromOrdinate.length;
					q[w]=(q[w]+1+(o?_fromOrdinate.length:0))%_fromOrdinate.length;
					w++;
				}
				for (int j = 0; j<q.length;j++) {
					if (q[j] != 0) f= false;
				}
				if (f) break;
				for (int p = 0, cp = 0; p < uc; p++) {
					while (c2.length-1 > cp && c2[cp] != '?') cp++;
					c2[cp] = _fromOrdinate[q[cp]];
				}
				String v = String.valueOf(c2);
				IO.println(r + " " + v + " " + s);
				if (v.contains(s)) {
					return u;
				}
			}
			u++;
		}
		return u;
	}
}
