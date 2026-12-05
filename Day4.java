import java.util.*;
import java.nio.file.*;

public class Day4 {
	public static void main(String[] args) throws Throwable {
		Path inputPath = Path.of("Day4.txt");
		List<String> input = Files.readAllLines(inputPath);
		
		int cost = 0;

		for (String line : input) {
			// simple cases
			final String withoutUnk = line.replace("?", "");
			final int lengthWithoutUnk = withoutUnk.length();
			if (lengthWithoutUnk == 0) {
				cost += 1;
				continue;
			}

			if (lengthWithoutUnk == 1) {
				cost += 1;
				continue;
			}

			if (lengthWithoutUnk < line.length() - lengthWithoutUnk) {
				cost += line.length();
				continue;
			}

			// lengthWithoutUnk > 1
			Node first = null;
			Node next = first;
			Node second = null;
			for (int i = 0; i < line.length(); i++) {
				char cur = line.charAt(i);
				if (cur == '?') {
					second = new Node(null);
				} else {
					second = new Node(cur, null);
				}
				
				if (next != null) {
					next.next = second;
					next = second;
				} else {
					first = second;
					next = second;
				}
			}

			cost += getCost(line, first);
		}
	}

	static int getCost(String line, Node firstNode) {
		Node fixed = completion(line, firstNode, null, null, 0);
		//fixed = shrink(fixed);
		IO.println(fixed);
		return 0;
	}

	static Node completion(String line, Node target, Node outp, char[] inbuffer, int bufpos) {
		char[] buffer = inbuffer != null ? inbuffer : new char[1 << 16];
		int bp = bufpos;

		Node n = target;
		Node fo = outp;
		Node o = fo;

		while (n != null) {
			if (n.isUnknown()) {
				Node guess = new Node('r', null);
				if (o != null) {
					o.next = guess;
					o = guess;
				} else {
					fo = guess;
					o = fo;
				}
			} else {
				Node newoutput = new Node(n.ch, null);
				if (o != null) {
					o.next = newoutput;
					o = newoutput;
				} else {
					fo = newoutput;
					o = fo;
				}
			}
			n = n.next;
		}

		return fo;
	}

	static class Node {
		char ch;
		Node next;
		Node(char ch, Node next) {
			this.ch = ch;
			this.next = next;
		}
		Node(Node next) {
			this.ch = '\u0000';
			this.next = next;
		}
		boolean isUnknown() {
			return this.ch == '\u0000';
		}
		public boolean equals(Node other) {
			if (other == null) return false;
			return this.ch == other.ch;
		}
		public int hashCode() {
			return Objects.hashCode(ch);
		}
		public String toString() {
			StringBuilder sb = new StringBuilder();
			if (isUnknown()) {
				sb.append('0');
			} else {
				sb.append(ch);
			}
			Node n = next;
			while (n != null) {
				sb.append("->");
				if (n.isUnknown()) {
					sb.append('0');
				} else {
					sb.append(n.ch);
				}
				n = n.next;
			}
			return sb.toString();
		}
	}
}
// what we know:
// - line content
// - known line content
// what we dont know:
// - efficient instruction length
// - unknown inst in line