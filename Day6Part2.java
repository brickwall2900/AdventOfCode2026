import java.util.*;
import java.util.stream.*;
import java.nio.file.*;

public class Day6Part2 {
	static final int FUCKED = -0b01;
	static final int CORNER =  0b01;
	static final int SIDE   =  0b10;
	static final int INNER  =  0b11;
	static final int[] side2pattern = new int[] { FUCKED, FUCKED, CORNER, SIDE, INNER };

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

		int[] survey = new int[5];
		Map<Integer, List<Integer>> lightPerPattern = new HashMap<>();
		Map<Integer, Integer> patterns = new HashMap<>();
		for (Map.Entry<Integer, Set<Integer>> entry : new HashSet<>(connections.entrySet())) {
			int theLight = entry.getKey();
			Set<Integer> connected = entry.getValue();

			survey[connected.size()]++;
			lightPerPattern.computeIfAbsent(connected.size(), _ -> new ArrayList<>()).add(theLight);
			patterns.put(theLight, side2pattern[connected.size()]);
		}


		IO.println(Arrays.toString(survey));
		int sideLength = (int)Math.sqrt(survey[2] + survey[3] + survey[4]);
			
		int[] idTests = new int[] { 1, 2, 3 };
		int[] idTestX = new int[] { 30, 59, 35 };
		int[] idTestY = new int[] { 47, 29, 56 };
		int idToTranslate = 2026;
		for (int o = 0; o < 4; o++) {
			int[] lights = buildSquare(sideLength, o, connections, lightPerPattern, patterns);
			for (int i = 0; i < idTests.length; i++) {
				int id = idTests[i];
				int[] expectedPos = new int[] { idTestX[i], idTestY[i] };
				
				int[] initPos = new int[2];
				int[] idPos = new int[2];
				int[] idTranslatePos = new int[2];
				int[] translatePos = new int[2];
				int[] translationOffsets = new int[2];

				getPositionOfId(lights, id, sideLength, initPos);
				getTranslationOffsets(initPos, expectedPos, translationOffsets);
				getPositionOfId(lights, idToTranslate, sideLength, idPos);
				getTranslation(idPos, translationOffsets, idTranslatePos);
				IO.println("o=%d, id=%d, initPos=%d,%d off=%d,%d unpos=%d,%d translate=%d,%d".formatted(o, id, initPos[0], initPos[1], translationOffsets[0], translationOffsets[1], idPos[0], idPos[1], idTranslatePos[0], idTranslatePos[1]));
			}
			IO.println("---- End of orientation ----");
		}


		// int indexOfOne = search(lights, 1);
		// int onePosX = indexOfOne % sideLength;
		// int onePosY = indexOfOne / sideLength;
		// IO.println("Position of ID=1 (untransformed): (%d, %d)".formatted(onePosX, onePosY));
		// int oneExpectedPosX = 30;
		// int oneExpectedPosY = 47;
		// int transformX = oneExpectedPosX - onePosX;
		// int transformY = oneExpectedPosY - onePosY;
		// IO.println("Position transformation: (%d, %d)".formatted(transformX, transformY));
		// IO.println("Position of ID=1 (transformed): (%d, %d)".formatted(onePosX + transformX, onePosY + transformY));
		// int indexOfTwo = search(lights, 2);
		// int twoPosX = indexOfTwo % sideLength;
		// int twoPosY = indexOfTwo / sideLength;
		// IO.println("Position of ID=2 (untransformed): (%d, %d)".formatted(twoPosX, twoPosY));
		// IO.println("Position of ID=2 (transformed): (%d, %d)".formatted(twoPosX + transformX, twoPosY + transformY));
		// int indexOfThree = search(lights, 3);
		// int threePosX = indexOfThree % sideLength;
		// int threePosY = indexOfThree / sideLength;
		// IO.println("Position of ID=3 (untransformed): (%d, %d)".formatted(threePosX, threePosY));
		// IO.println("Position of ID=3 (transformed): (%d, %d)".formatted(threePosX + transformX, threePosY + transformY));
	}

	static void getPositionOfId(int[] lights, int id, int sideLength, int outPos[]) {
		int index = search(lights, id);
		outPos[0] = index % sideLength;
		outPos[1] = index / sideLength;
	}

	static void getTranslationOffsets(int[] inPos, int inExpectedPos[], int[] outTranslateOffsets) {
		outTranslateOffsets[0] = inExpectedPos[0] - inPos[0]; // x + ? = ex; ? = ex - x
		outTranslateOffsets[1] = inExpectedPos[1] - inPos[1];
	}

	static void getTranslation(int[] inPos, int[] inTranslate, int[] outPos) {
		outPos[0] = inPos[0] + inTranslate[0];
		outPos[1] = inPos[1] + inTranslate[1];
	}

	static int[] buildSquare(int sideLength,
	 						 int orientation,
	 						 Map<Integer, Set<Integer>> connections,
	 						 Map<Integer, List<Integer>> shits,
	 						 Map<Integer, Integer> patterns) {
		int sideLengthSq = sideLength * sideLength;
		int[] lights = new int[sideLengthSq];
		Arrays.fill(lights, -1);

		IO.println("The side length is %d".formatted(sideLength));
		if ((sideLength % 2) == 0) throw new AssertionError();

		// middle wont change regardless of which corner we choose
		List<Integer> corners = shits.get(2);
		int currentLight = corners.get(orientation);
		// put that in the first grid array
		lights[i(0, 0, sideLength)] = currentLight;
		IO.println("top-left corner = %d".formatted(currentLight));

		// top, left, bottom, right;
		final int[] xDirections = new int[4], yDirections = new int[4];
		final boolean[] directionsAllowed = new boolean[4];
		final Set<Integer> ignored = new HashSet<>();
		ignored.add(currentLight);

		// do the fucking algorithm
		for (int i = 0, c = lights.length; i < c; i++) {
			int x = i % sideLength;
			int y = i / sideLength;
			int thatLight = lights[i];
			Set<Integer> connectedLights = connections.get(thatLight);
			if (connectedLights == null) {
				thatLight = ignored.iterator().next(); // some dumb edge case
				connectedLights = connections.get(thatLight);
			}
			
			xDirections[0] = xDirections[2] = x;
			xDirections[1] = x+1;			
			xDirections[3] = x-1;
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
					directionsAllowed[1] = nx < sideLength;
					directionsAllowed[2] = ny < sideLength;
					directionsAllowed[3] = nx > 0;

					if (!directionsAllowed[j]) continue;

					int nPattern = getPattern(nx, ny, sideLength);
					if (nPattern != pattern || lights[i(nx, ny, sideLength)] != -1) continue;
					lights[i(nx, ny, sideLength)] = connectedLight;
					good = true;
					break;
				}
				if (!good) throw new AssertionError();
				ignored.add(connectedLight);
			}
		}
		IO.println("%dx%d Square Built of orientation %d".formatted(sideLength, sideLength, orientation));
		return lights;
	}

	static int search(int[] lights, int light) {
		for (int i = 0, c = lights.length; i < c; i++) {
			if (lights[i] == light) return i;
		}
		return -1;
	}

	public static int getPattern(int x, int y, int sideLength) {
		if ((x == 0 || x == sideLength - 1) && (y == 0 || y == sideLength - 1)) return CORNER;
		else if ((x == 0 || x == sideLength - 1) || (y == 0 || y == sideLength - 1)) return SIDE;
		else if ((x > 0 && x < sideLength) && (y > 0 && y < sideLength)) return INNER;
		else return FUCKED;
	}

	public static int i(int x, int y, int s) { return (x % s) + (y * s); }
}
