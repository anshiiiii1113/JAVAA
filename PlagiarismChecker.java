import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Plagiarism detection using word frequency (bag-of-words) + cosine similarity.
 *
 * Usage:
 *   javac PlagiarismChecker.java
 *   java PlagiarismChecker doc1.txt doc2.txt
 */
public class PlagiarismChecker {

    // Small stop-word list; extend as needed
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
            "a", "an", "the", "and", "or", "but", "is", "are", "was", "were", "of", "to",
            "in", "on", "at", "for", "with", "by", "it", "this", "that", "as", "be"));

    /** Lowercase, strip punctuation, split into words, drop stop words. */
    static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        for (String w : text.toLowerCase().split("[^\\p{L}\\p{N}]+")) {
            if (!w.isEmpty() && !STOP_WORDS.contains(w)) {
                tokens.add(w);
            }
        }
        return tokens;
    }

    /** Build word -> frequency map. */
    static Map<String, Integer> wordFrequency(List<String> tokens) {
        Map<String, Integer> freq = new HashMap<>();
        for (String t : tokens) {
            freq.merge(t, 1, Integer::sum);
        }
        return freq;
    }

    /** Cosine similarity between two frequency maps: 0.0 (different) to 1.0 (identical). */
    static double cosineSimilarity(Map<String, Integer> a, Map<String, Integer> b) {
        double dot = 0, normA = 0, normB = 0;

        for (Map.Entry<String, Integer> e : a.entrySet()) {
            int fa = e.getValue();
            normA += (double) fa * fa;
            Integer fb = b.get(e.getKey());
            if (fb != null) {
                dot += (double) fa * fb;
            }
        }
        for (int fb : b.values()) {
            normB += (double) fb * fb;
        }
        if (normA == 0 || normB == 0) return 0.0;
        return dot / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /** Overlap of vocabulary: shared unique words / unique words in the smaller doc. */
    static double vocabularyOverlap(Map<String, Integer> a, Map<String, Integer> b) {
        Set<String> shared = new HashSet<>(a.keySet());
        shared.retainAll(b.keySet());
        int smaller = Math.min(a.size(), b.size());
        return smaller == 0 ? 0.0 : (double) shared.size() / smaller;
    }

    static String verdict(double score) {
        if (score >= 0.90) return "Very likely plagiarized";
        if (score >= 0.70) return "Suspicious - review manually";
        if (score >= 0.40) return "Some similarity";
        return "Likely original";
    }

    public static void main(String[] args) throws IOException {
        String text1, text2;
        if (args.length >= 2) {
            text1 = new String(Files.readAllBytes(Paths.get(args[0])));
            text2 = new String(Files.readAllBytes(Paths.get(args[1])));
        } else {
            // Demo input
            text1 = "The quick brown fox jumps over the lazy dog near the river bank.";
            text2 = "A quick brown fox leaps over a lazy dog close to the river bank.";
            System.out.println("(No files given - using demo sentences)\n");
        }

        Map<String, Integer> f1 = wordFrequency(tokenize(text1));
        Map<String, Integer> f2 = wordFrequency(tokenize(text2));

        double cosine = cosineSimilarity(f1, f2);
        double overlap = vocabularyOverlap(f1, f2);

        System.out.printf("Cosine similarity : %.2f%%%n", cosine * 100);
        System.out.printf("Vocabulary overlap: %.2f%%%n", overlap * 100);
        System.out.println("Verdict           : " + verdict(cosine));
    }
}
