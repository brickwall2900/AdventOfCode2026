import java.util.*;
import java.nio.file.*;

public class Day4Part2 {
	public static void main(String[] args) throws Throwable {
		boolean part2 = false;
		if (args.length >= 1) {
			String opt = args[0];
			if (!opt.equalsIgnoreCase("part2")) {
				throw new IllegalArgumentException("java Day4Final.java [part2 | <none>]");
			} else {
				part2 = true;
			}
		}

		int cost = 0;
		if (!part2) {
			List<String> input = readLines();
			for (String line : input) {
				// simple cases
				final String withoutUnk = line.replace("?", "");
				final int lengthWithoutUnk = withoutUnk.length();
				int increase = 0;
				if (lengthWithoutUnk == 0 || lengthWithoutUnk == 1) {
					increase = 1;
				} else {
					increase = getCost(line);
				}
				cost += increase;
			}
		} else {
			String line = read().replace("\n", "").trim();
			cost = getCost(line);
		}
		IO.println("FINAL COST = " + cost);
	}

	static int getCost(String line) {
		int min = line.length();
		for (int i = 0, c = line.length(); i < c; i++) {
			String s = rebuild(line, i);
			if (s != null) {
				min = Math.min(s.length() - i, min);
			}
		}
		return min;
	}

	static String rebuild(String insts, int mapSubtract) {
		int instCount = insts.length();

		if (instCount - mapSubtract <= 0) return null;

		final int ml = instCount - mapSubtract;
		char[] mapping = new char[ml];
		char[] rebuilt = new char[instCount];

		// first pass: for each instruction that isn't ?, create a mapping for them
		// we can find contradictions here where an instruction x at j in the mapping isn't the same
		// so we can fuck off early without running the second pass
		for (int i = 0, j = 0; i < instCount; i++, j = i % (instCount - mapSubtract)) {
			char instruction = insts.charAt(i);
			if (instruction != '?') {
				for (int k = 0; k < Math.ceilDiv(ml, Math.max(1, j)); k++) {
					if (k*ml+j >= ml) continue;
					if (mapping[(k*ml) + j] == '\u0000') {
						mapping[(k*ml) + j] = instruction;
					} else if (mapping[(k*ml) + j] != instruction) {
						return null;
					}
				}
			}
		}

		// second pass: now we begin rebuilding, finding replacements for unknown instructions
		for (int i = 0, j = 0; i < instCount; i++, j = i % (instCount - mapSubtract)) {
			char instruction = insts.charAt(i);
			for (int k = 0; k < Math.ceilDiv(ml, Math.max(1, j)); k++) {
				if (k*ml+j >= ml) continue;
				if (instruction == '?') {
					char replacement = '\u0000';
					
					if (mapping[(k*ml) + j] != '\u0000') { // find replacement along the mappings
						replacement = mapping[(k*ml) + j];
					}

					if (replacement == '\u0000') { // if not found on mappings, say we have some theoretical instruction
						replacement = 'r';
					}
					instruction = replacement; // replacement found
					break;
				}
			}
			rebuilt[i] = instruction;
		}

		return String.valueOf(rebuilt);
	}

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