import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.util.*;

public class Main {
    private static List<Movie> movies = new ArrayList<>();
    private static String[] attributeNames;
    private static double[] weights;

    public static void main(String[] args) {
        loadData("movies.csv"); //

        Scanner scanner = new Scanner(System.in);
        boolean running = true;

        while (running) {
            System.out.println("\n--- Movie Recommendation System ---");
            System.out.println("1. Find matches for a specific movie"); //
            System.out.println("2. Find matches based on preferences"); //
            System.out.println("3. Exit"); //
            System.out.print("Choose an option: ");

            String input = scanner.nextLine();

            switch (input) {
                case "1":
                    handleMovieMatch(scanner);
                    break;
                case "2":
                    handleUserPreferences(scanner);
                    break;
                case "3":
                    running = false;
                    break;
                default:
                    System.out.println("Invalid option.");
            }
        }
        scanner.close();
    }

    private static void loadData(String filename) {
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            int lineCount = 0;
            while ((line = br.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] parts = line.split(",");

                if (lineCount == 0) {
                    attributeNames = Arrays.copyOfRange(parts, 1, parts.length);
                } else if (lineCount == 1) {
                    weights = new double[parts.length - 1];
                    for (int i = 1; i < parts.length; i++) weights[i - 1] = Double.parseDouble(parts[i]);
                } else {
                    String title = parts[0];
                    double[] attrs = new double[parts.length - 1];
                    for (int i = 1; i < parts.length; i++) attrs[i - 1] = Double.parseDouble(parts[i]);
                    movies.add(new Movie(title, attrs));
                }
                lineCount++;
            }
        } catch (IOException | NumberFormatException e) {
            System.err.println("Error reading file: " + e.getMessage());
        }
    }

    private static void handleMovieMatch(Scanner scanner) {
        System.out.println("\nAvailable Movies:");
        for (int i = 0; i < movies.size(); i++) {
            System.out.println((i + 1) + ". " + movies.get(i).getTitle());
        }
        try {
            System.out.print("Select movie ID: ");
            int id = Integer.parseInt(scanner.nextLine());
            if (id < 1 || id > movies.size()) {
                System.out.println("Invalid ID.");
                return;
            }
            Movie selected = movies.get(id - 1);
            System.out.println("Recommendations for: " + selected.getTitle());
            List<String> recs = RecommendationEngine.getRecommendations(movies, selected.getAttributes(), weights, 3, selected.getTitle());
            recs.forEach(System.out::println);
        } catch (NumberFormatException e) {
            System.out.println("Invalid input.");
        }
    }

    private static void handleUserPreferences(Scanner scanner) {
        if (attributeNames == null) return;
        double[] userPrefs = new double[attributeNames.length];
        System.out.println("\nRate preferences (0-5):");
        for (int i = 0; i < attributeNames.length; i++) {
            while (true) {
                System.out.print("Rate " + attributeNames[i] + ": ");
                try {
                    double val = Double.parseDouble(scanner.nextLine());
                    if (val < 0 || val > 5) {
                        System.out.println("Use 0-5.");
                        continue;
                    }
                    userPrefs[i] = val / 5.0;
                    break;
                } catch (NumberFormatException e) {
                    System.out.println("Number dosent exsist.");
                }
            }
        }
        List<String> recs = RecommendationEngine.getRecommendations(movies, userPrefs, weights, 3, null);
        recs.forEach(System.out::println);
    }
}