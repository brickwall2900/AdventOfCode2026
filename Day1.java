import java.util.*;
import java.nio.file.*;

public class Day1 {
	public static void main() throws Exception {
		Path input = Path.of("Day1.txt");
		List<String> lines = Files.readAllLines(input);
		HashMap<Integer, Integer> count = new HashMap<>();

		// iterate through the id array once
		for (String line : lines) {
			int id = Integer.parseInt(line);
			count.put(id, count.getOrDefault(id, 0) + 1);
		}

		TreeMap<Integer, List<Integer>> buckets = new TreeMap<>((x, y) -> -Integer.compare(x, y));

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

		System.out.println(result);
	}
}
