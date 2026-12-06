import java.util.*;
import java.util.stream.*;
import java.nio.file.*;

public class Day6 {
	static final int FUCKED = -0b01;
	static final int CORNER =  0b01;
	static final int SIDE   =  0b10;
	static final int INNER  =  0b11;
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day6.txt");
		List<String> input = Files.readAllLines(inputPath);
		
		Map<Integer, Set<Integer>> connections = new HashMap<>();
		for (String line : input) {
			int dashIndex = line.indexOf('-');
			int theLight = Integer.parseInt(line.substring(0, dashIndex));
			Set<Integer> otherLights = Arrays.stream(line.substring(dashIndex+1, line.length()).split(",")).mapToInt(Integer::parseInt).boxed().collect(Collectors.toSet());
			connections.computeIfAbsent(theLight, _ -> new HashSet<>()).addAll(otherLights);
			for (Integer connectedLight : otherLights) {
				connections.computeIfAbsent(connectedLight, _ -> new HashSet<>()).add(theLight);
			}
		}

		final int[] side2pattern = new int[] { FUCKED, FUCKED, CORNER, SIDE, INNER };

		int[] survey = new int[5];
		Map<Integer, List<Integer>> shits = new HashMap<>();
		Map<Integer, Integer> patterns = new HashMap<>();
		for (Map.Entry<Integer, Set<Integer>> entry : new HashSet<>(connections.entrySet())) {
			int theLight = entry.getKey();
			Set<Integer> connected = entry.getValue();
			IO.println("On light=%d, connected=%s".formatted(theLight, connected));

			survey[connected.size()]++;
			shits.computeIfAbsent(connected.size(), _ -> new ArrayList<>()).add(theLight);
			patterns.put(theLight, side2pattern[connected.size()]);
		}


		IO.println(Arrays.toString(survey));
		int sideLength = (int)Math.sqrt(survey[2] + survey[3] + survey[4]);
		int sideLengthSq = sideLength * sideLength;
		int[] lights = new int[sideLengthSq];
		Arrays.fill(lights, -1);

		IO.println("The side length is %d".formatted(sideLength));
		if ((sideLength % 2) == 0) throw new AssertionError();

		// middle wont change regardless of which corner we choose
		List<Integer> corners = shits.get(2);
		int currentLight = corners.get(0);
		// put that in the first grid array
		lights[i(0, 0, sideLength)] = currentLight;
		IO.println("top-left corner = %d".formatted(corners.get(0)));

		// top, left, bottom, right;
		final int[] xDirections = new int[4], yDirections = new int[4];
		final boolean[] directionsAllowed = new boolean[4];
		final List<Integer> ignored = new ArrayList<>();
		final List<Integer> placed = new ArrayList<>();
		ignored.add(currentLight);
		placed.add(currentLight);

		// do the fucking algorithm
		for (int i = 0, c = lights.length; i < c; i++) {
			int x = i % sideLength;
			int y = i / sideLength;
			int thatLight = lights[i];
			Set<Integer> connectedLights = connections.get(thatLight);
			if (connectedLights == null) {
				thatLight = placed.getFirst();
				connectedLights = connections.get(thatLight);
			}
			
			xDirections[0] = xDirections[2] = x;
			xDirections[1] = x-1;			
			xDirections[3] = x+1;
			yDirections[1] = yDirections[3] = y;
			yDirections[0] = y-1;
			yDirections[2] = y+1;

			for (Integer iConnectedLight : connectedLights) {
				int connectedLight = iConnectedLight;
				if (ignored.contains(connectedLight)) continue;

				int pattern = patterns.get(connectedLight);
				boolean good = false;
				for (int j = 0; j < 4; j++) {
					int nx = xDirections[j];
					int ny = yDirections[j];

					directionsAllowed[0] = ny >= 0;
					directionsAllowed[1] = nx > 0;
					directionsAllowed[2] = ny < sideLength;
					directionsAllowed[3] = nx < sideLength;

					if (!directionsAllowed[j]) {
						IO.println("on processing %d for %d npos=(%d,%d) at cpos=(%d,%d) in direction %d; pattern %d; ignored direction".formatted(connectedLight, thatLight, nx, ny, x, y, j, pattern));
						continue;
					}
					int nPattern = getPattern(nx, ny, sideLength);
					if (nPattern != pattern) {
						IO.println("on processing %d for %d npos=(%d,%d) at cpos=(%d,%d) in direction %d; pattern %d against pattern %d; ignored pattern".formatted(connectedLight, thatLight, nx, ny, x, y, j, pattern, nPattern));
						continue;
					}
					if (lights[i(nx, ny, sideLength)] != -1) {
						IO.println("on processing %d for %d npos=(%d,%d) at cpos=(%d,%d) in direction %d; pattern %d against pattern %d; already taken </3".formatted(connectedLight, thatLight, nx, ny, x, y, j, pattern, nPattern));
						continue;
					}
					lights[i(nx, ny, sideLength)] = connectedLight;
					good = true;
					IO.println("on processing %d for %d npos=(%d,%d) at cpos=(%d,%d) in direction %d; pattern %d against pattern %d; successfully placed".formatted(connectedLight, thatLight, nx, ny, x, y, j, pattern, nPattern));
					break;
				}
				if (!good) throw new AssertionError();
				ignored.add(connectedLight);
				placed.add(connectedLight);
			}
		}
		IO.println("yay");

		StringBuilder sb = new StringBuilder();
		for (int i = 0, c = lights.length; i < c; i++) {
			int x = i % sideLength;
			int y = i / sideLength;
			sb.append("%5d".formatted(lights[i]));
			if (x == sideLength - 1) sb.append('\n');
		}
		Files.writeString(Path.of("result.txt"), Files.readString(Path.of("result.txt")) + '\n' + sb.toString());

		int theMiddleValue = lights[i(sideLength / 2, sideLength / 2, sideLength)];
		IO.println("Middle: " + theMiddleValue);
	}

	public static int getPattern(int x, int y, int sideLength) {
		if ((x == 0 || x == sideLength - 1) && (y == 0 || y == sideLength - 1)) return CORNER;
		else if ((x == 0 || x == sideLength - 1) || (y == 0 || y == sideLength - 1)) return SIDE;
		else if ((x > 0 && x < sideLength) && (y > 0 && y < sideLength)) return INNER;
		else return FUCKED;
	}

	public static int i(int x, int y, int s) { return (x % s) + (y * s); }
}
