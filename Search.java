import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;

public class Search {
	public static void main(String[] args) {
		if (args.length != 3 || !args[0].equals("search")) {
			System.out.println("Invalid input: search <pattern> <file>");
			return;
		}

		String pattern = args[1];

		try (BufferedReader reader = new BufferedReader(new FileReader(args[2]))) {
			String line;
			while ((line = reader.readLine()) != null) {
				if (line.contains(pattern)) {
					System.out.println(line);
				}
			}
		} catch (IOException e) {
			System.err.println("Could not read file: " + e.getMessage());
		}
	}
}
