import java.util.*;
import java.nio.file.*;

public class Day4SecondTry {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day4.txt");
		List<String> input = Files.readAllLines(inputPath);
		
		int cost = 0;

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
			IO.println(line + " = +" + increase);
			cost += increase;
		}
		IO.println("FINAL COST = " + cost);
	}

	static int getCost(String line) {
		//IO.println(line);

		int min = line.length();
		for (int i = 0, c = line.length(); i < c; i++) {
			String s = rebuild(line, i);
			if (s != null) {
				min = Math.min(s.length()-i, min);
				//IO.println("> " + i + " : " + s);
			}
		}
		//IO.println(min);
		return min;
	}

	static String rebuild(String insts, int mapSubtract) {
		int instCount = insts.length();

		if (instCount - mapSubtract <= 0) return null;

		final int ml = instCount - mapSubtract;
		char[] mapping = new char[ml];
		char[] rebuilt = new char[instCount];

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

		for (int i = 0, j = 0; i < instCount; i++, j = i % (instCount - mapSubtract)) {
			//IO.println(";;;;;; " + Arrays.toString(mapping));
			char instruction = insts.charAt(i);
			if (instruction == '?') {
				char replacement = '\u0000';
				for (int k = 0; k < Math.ceilDiv(ml, Math.max(1, j)); k++) {
					if (k*ml+j >= ml) continue;
					if (mapping[(k*ml) + j] != '\u0000') {
						//IO.println("replacement found at " + (k*ml) + " " + j);
						replacement = mapping[(k*ml) + j];
					}
				}
				//IO.println("repl for " + i + " -> " + replacement);
				if (replacement == '\u0000') {
					replacement = 'r';
					//IO.println("susbst whatvr replacement");
				}
				instruction = replacement;
			} else {
				//IO.println("--- " + Math.ceilDiv(ml, Math.max(1, j)) + " " + i + " " + j + " " + instruction);
				for (int k = 0; k < Math.ceilDiv(ml, Math.max(1, j)); k++) {
					if (k*ml+j >= ml) continue;
					//IO.println("chk " + k + " " + ((k*ml)+j) + " " + mapping[((k*ml)+j)] + " " + instruction);
					if (mapping[(k*ml) + j] == '\u0000') {
						mapping[(k*ml) + j] = instruction;
					} else if (mapping[(k*ml) + j] != instruction) {
						//IO.println("AAA");
						return null;
					}
				}
			}
			rebuilt[i] = instruction;
		}
		//IO.println("OK " + Arrays.toString(rebuilt));

		return String.valueOf(rebuilt);
	}
}
// what we know:
// - line content
// - known line content
// what we dont know:
// - efficient instruction length
// - unknown inst in line