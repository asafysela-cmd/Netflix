import java.util.*;
import java.util.stream.Collectors;

public class RecommendationEngine {

//   חישוב דמיון קוסינוס משוקלל
    public static double calculateSimilarity(double[] v1, double[] v2, double[] weights) {
        // בדיקות תקינות
        if (v1 == null || v2 == null || weights == null) {
            throw new IllegalArgumentException("Vectors cannot be null");
        }
        if (v1.length != v2.length || v1.length != weights.length) {
            throw new IllegalArgumentException("Vectors and weights must be same length"); //
        }
        if (v1.length == 0) {
            throw new IllegalArgumentException("Vectors cannot be empty");
        }

        double dotProduct = 0.0;
        double normA = 0.0;
        double normB = 0.0;

        for (int i = 0; i < v1.length; i++) {
            double w = weights[i];
            double val1 = v1[i] * w;
            double val2 = v2[i] * w;

            dotProduct += val1 * val2;
            normA += Math.pow(val1, 2);
            normB += Math.pow(val2, 2);
        }

        if (normA == 0 || normB == 0) return 0.0;

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    // החזרת המלצות (3 הסרטים הדומים ביותר)
    public static List<String> getRecommendations(List<Movie> allMovies, double[] targetAttributes, double[] weights, int limit, String excludeTitle) {
        List<Map.Entry<String, Double>> scores = new ArrayList<>();

        for (Movie movie : allMovies) {
            if (excludeTitle != null && movie.getTitle().equalsIgnoreCase(excludeTitle)) {
                continue;
            }
            double similarity = calculateSimilarity(targetAttributes, movie.getAttributes(), weights);
            scores.add(new AbstractMap.SimpleEntry<>(movie.getTitle(), similarity));
        }

        scores.sort((a, b) -> Double.compare(b.getValue(), a.getValue()));

        return scores.stream()
                .limit(limit)
                .map(entry -> String.format("%s (Score: %.4f)", entry.getKey(), entry.getValue()))
                .collect(Collectors.toList());
    }
}