import java.util.*;
import java.nio.file.*;

public class Day1Improvised {
	public static void main(String[] args) throws Throwable {
		boolean part2 = false;
		if (args.length >= 1) {
			String opt = args[0];
			if (!opt.equalsIgnoreCase("reversed")) {
				throw new IllegalArgumentException("java Day1Improvised.java [part2 | <none>]");
			} else {
				part2 = true;
			}
		}
		final boolean reverse = part2;

		List<String> lines = readLines();
		HashMap<Integer, Integer> count = new HashMap<>();

		// iterate through the id array once
		for (String line : lines) {
			int id = Integer.parseInt(line);
			count.put(id, count.getOrDefault(id, 0) + 1);
		}

		TreeMap<Integer, List<Integer>> buckets = new TreeMap<>((x, y) -> Integer.compare(x, y) * (reverse ? 1 : -1));

		// then iterate them again
		int maxValue = 0;
		for (Map.Entry<Integer, Integer> entry : count.entrySet()) {
			int key = entry.getKey();
			int value = entry.getValue();
			buckets.computeIfAbsent(value, k -> new ArrayList<>()).add(key);
			maxValue = Math.max(maxValue, value);
		}

		int remain = 3;
		long result = 1;
		for (int key : buckets.keySet()) {
			List<Integer> ids = buckets.get(key);
			for (int i = 0; i < ids.size(); i++) {
				if (remain <= 0) {
					break;
				}
				remain--;
				IO.println(ids.get(i));
				result *= ids.get(i);
			}
		}

		IO.println(result);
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
