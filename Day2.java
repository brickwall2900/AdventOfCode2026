import java.util.*;
import java.nio.file.*;

public class Day2 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day2.txt");
		String input = Files.readString(inputPath);
		int pos = 0, dist = 0;
		char[] waypoints = new char[] { 'r', 'o', 'y', 'g', 'b', 'v' };
		for (int progPos = 0, progSize = input.length(); progPos < progSize; progPos++) {
			char targetWaypoint = input.charAt(progPos);
			while (true) {
				char nextWaypoint = waypoints[(++ pos) % waypoints.length];
				if (nextWaypoint == targetWaypoint) {
					break;
				}
			}
		}
		IO.println(pos);
	}
}
