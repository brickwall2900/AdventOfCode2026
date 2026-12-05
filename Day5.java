import java.util.*;
import java.util.stream.*;
import java.nio.file.*;

public class Day5 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day5.txt");
		String input = Files.readString(inputPath);
		Button[] buttons = parseButtons(input);
		IO.println(Arrays.toString(buttons));
		IO.println(getSum(buttons));
	}

	static int getSum(Button[] buttons) {
		Node[] rootNodes = Stream.of(buttons).filter(x -> x instanceof AppendButton || true).map(Node::new).toArray(Node[]::new);

		for (Node node : rootNodes) {
			for (Button butt : buttons) {
				Node n = node.sex(butt);
				for (Button ass : buttons) {
					n.sex(ass);
				}
			}
		}

		Map<Integer, List<List<Button>>> allInts = new TreeMap<>();
		for (Node node : rootNodes) {
			node.collectPossibleDigits(allInts, 0);
		}
		for (Map.Entry<Integer, List<List<Button>>> entry : allInts.entrySet()) {
			IO.println(entry.getKey() + " -> " + entry.getValue());
		}

		return allInts.keySet().stream().mapToInt(x -> x).sum();
	}

	public static class Node {
		private Set<Node> children = new HashSet<>();
		private Node parent;
		private Button button;
		private int depth;

		public Node(Button button) {
			this.button = button;
			this.depth = 0;
		}

		@Override
		public boolean equals(Object o) {
			return o != null && (o instanceof Node) && Objects.equals(((Node) o).button, button);
		}

		public Node sex(Button button) {
			if (!children.contains(button)) {
				Node child = new Node(button);
				child.parent = this;
				child.depth = this.depth++;
				children.add(child);
				return child;
			}
			return null;
		}

		public void collectPossibleDigits(Map<Integer, List<List<Button>>> list, int current) {
			// depth-first
			for (Node child : children) {
				// StringBuilder sb = new StringBuilder();
				// Node p = child;
				// while (p != null) {
				// 	sb.append(p.button);
				// 	p = p.parent;
				// }
				// IO.println("evaludating " + button.push(current) + " for " + sb.toString());
				child.collectPossibleDigits(list, button.push(current));
			}

			// we are at the depth
			// imagine that lol

			// if (this.button instanceof ReplaceButton) {
			// 	StringBuilder sb = new StringBuilder();
			// 	Node p = this;
			// 	while (p != null) {
			// 		sb.append(p.button);
			// 		p = p.parent;
			// 	}
			// 	int x = button.push(current);
			// 	IO.println(x + " for " + sb.toString());

			// 	list.add(x);
			// } else {
			// 	list.add(button.push(current));
			// }

			StringBuilder sb = new StringBuilder();
			List<Button> buttons = new ArrayList<>();
			Node p = this;
			while (p != null) {
				sb.append(p.button);
				buttons.addFirst(p.button);
				p = p.parent;
			}
			int x = button.push(current);
			IO.println(x + " for " + sb.toString());
			list.computeIfAbsent(x, (_) -> new ArrayList<>()).add(buttons);
		}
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
}
