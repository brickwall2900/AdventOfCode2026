import java.util.*;
import java.util.stream.*;
import java.nio.file.*;

public class Day5Final {
	public static void main(String[] args) throws Throwable {
		boolean part2 = false;
		if (args.length >= 1) {
			String opt = args[0];
			if (!opt.equalsIgnoreCase("part2")) {
				throw new IllegalArgumentException("java Day5Final.java [part2 | <none>]");
			} else {
				part2 = true;
			}
		}

		String input = read();
		Button[] buttons = parseButtons(input);
		IO.println(Arrays.toString(buttons));
		if (!part2) {
			IO.println(getSum(buttons));
		} else {
			IO.println(getSum2(buttons));
		}

	}

	static int getSum2(Button[] buttons) {
		boolean[] seen = new boolean[10000];
		short[] stack = new short[10000];
		int sp = 0;

		for (int i = 0; i < buttons.length; i++) {
			int value = buttons[i].push(0); // starting out value
			if (value > 9999) value = 0;
			stack[sp++] = (short) value;
		}

		while (sp > 0) {
			short value = stack[--sp];
			if (seen[value]) {
				continue;
			}

			seen[value] = true;
			for (int i = 0; i < buttons.length; i++) {
				int newValue = buttons[i].push(value); // starting out value
				if (newValue > 9999) newValue = 0;
				if (seen[newValue]) continue;
				stack[sp++] = (short) newValue;
			}
		}

		int sum = 0;
		for (int i = 0; i < seen.length; i++) {
			if (seen[i]) {
				sum += i;
			}
		}
		return sum;
	}

	// no i did not want to bring butt sex solution here
	static int getSum(Button[] buttons) {
		boolean[] seen = new boolean[100000];
		boolean[] seen2 = new boolean[100000];
		short[] stack = new short[100000];
		int sp = 0, ss = 0;

		for (int i = 0; i < buttons.length; i++) {
			int value = buttons[i].push(0); // starting out value
			IO.println(value);
			stack[ss++] = (short) (value | (0 << 13));
		}
		IO.println("---------");

		while (sp < ss) {
			short raw = stack[sp++];
			short value = (short) ((raw & (0b0001111111111111)));
			short depth = (short) ((raw & (0b1110000000000000)) >> 13);

			if (seen[value]) {
				continue;
			}

			seen[value] = true;
			for (int i = 0; i < buttons.length; i++) {
				int newValue = buttons[i].push(value);
				if (seen[newValue]) continue;
				if (seen2[newValue]) continue;
				IO.println(value + " (" + buttons[i] + ") d=" + depth + " -> " + newValue);
				if (depth+1 > 2) continue;
				stack[ss++] = (short) (newValue | ((depth+1) << 13));
				seen2[newValue] = true;
			}
		}

		int sum = 0;
		for (int i = 0; i < seen.length; i++) {
			if (seen[i]) {
				IO.println(i + " ");
				sum += i;
			}
		}
		return sum;
	}

	static Button[] parseButtons(String input) {
		List<Button> buttons = new ArrayList<>();
		int pos = 0;
		int len = input.length();
		boolean starting = false;
		while (pos < len) {
			char c = input.charAt(pos);
			if (Character.isDigit(c)) {
				if (pos+1<len && input.charAt(pos+1) == '-') { // A->B
					int endA = 1;
					for (; pos+endA<len && Character.isDigit(input.charAt(pos+endA)); endA++);
					int endB = endA + "->".length();
					for (; pos+endB<len && Character.isDigit(input.charAt(pos+endB)); endB++);
					buttons.add(new ReplaceButton(Integer.parseInt(input.substring(pos, pos+endA)), Integer.parseInt(input.substring(pos+endA+2, pos+endB))));
					pos += endB + 1;
				} else { // A
					int end = 1;
					for (; pos+end<len && Character.isDigit(input.charAt(pos+end)); end++);
					buttons.add(new AppendButton(Integer.parseInt(input.substring(pos, pos+end))));
					pos += end + 1;
				}
			} else if (c == 'o') { // oct
				buttons.add(new OctalButton());
				pos += "oct]".length();
			} else if (c == 'b') { // bksp
				buttons.add(new BackspaceButton());
				pos += "bksp]".length();
			} else if (c == '*') { // *A
				int end = 1;
				for (; pos+end<len && Character.isDigit(input.charAt(pos+end)); end++);
				buttons.add(new MultiplyButton(Integer.parseInt(input.substring(pos+1, pos+end))));
				pos += end + 1;
			} else if (c == '/') { // /A
				int end = 1;
				for (; pos+end<len && Character.isDigit(input.charAt(pos+end)); end++);
				buttons.add(new DivideButton(Integer.parseInt(input.substring(pos+1, pos+end))));
				pos += end + 1;
			} else {
				pos ++;
			}
		}
		return buttons.toArray(Button[]::new);
	}

	public static abstract class Button {
		public abstract int push(int current);
	}

	public static class AppendButton extends Button {
		private int digit;

		public AppendButton(int digit) { this.digit = digit; }

		@Override
		public int push(int current) {
			return (current * 10) + digit;
		}

		@Override
		public String toString() {
			return "(%d)".formatted(digit);
		}
	}

	public static class MultiplyButton extends Button {
		private int factor;

		public MultiplyButton(int factor) { this.factor = factor; }

		@Override
		public int push(int current) {
			return current * factor;
		}

		@Override
		public String toString() {
			return "(*%d)".formatted(factor);
		}
	}

	public static class DivideButton extends Button {
		private int factor;

		public DivideButton(int factor) { this.factor = factor; }

		@Override
		public int push(int current) {
			return Math.floorDiv(current, factor);
		}

		@Override
		public String toString() {
			return "(/%d)".formatted(factor);
		}
	}

	public static class ReplaceButton extends Button {
		private int from;
		private int to;

		public ReplaceButton(int from, int to) { this.from = from; this.to = to; }

		@Override
		public int push(int current) {
			if (current == 0 && from == 0) return to; // special case
			int output = 0;
			int placepos = 0;
			while (current != 0) {
				int value = current % 10;
				current /= 10;
				if (value == from) {
					output = output + (to * (int)Math.pow(10, placepos++));
				} else {
					output = output + (value * (int)Math.pow(10, placepos++));
				}
			}
			return output;
		}

		@Override
		public String toString() {
			return "(%d->%d)".formatted(from, to);
		}
	}

	public static class OctalButton extends Button {
		@Override
		public int push(int current) {
			int output = 0;
			int placepos = 0;
			while (current != 0) {
				int value = current % 8;
				current = current >> 3;
				output = output + (value * (int)Math.pow(10, placepos++));
			}

			return output;
		}

		@Override
		public String toString() {
			return "(oct)";
		}
	}

	public static class BackspaceButton extends Button {
		@Override
		public int push(int current) {
			return current / 10;
		}

		@Override
		public String toString() {
			return "(bksp)";
		}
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
