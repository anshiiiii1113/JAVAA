import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.util.*;

/**
 * Plagiarism detection using word stemming, n-grams, and cosine / Jaccard similarity.
 *
 * Usage:
 *   javac PlagiarismChecker.java
 *   java PlagiarismChecker                  (runs demo)
 *   java PlagiarismChecker doc1.txt doc2.txt
 *   java PlagiarismChecker doc1.txt doc2.txt 3   (optional n-gram size, default 2)
 */
public class PlagiarismChecker {

    private static final int DEFAULT_NGRAM_SIZE = 2;

    // Common English stop words; extend as needed
    private static final Set<String> STOP_WORDS = Collections.unmodifiableSet(new HashSet<>(Arrays.asList(
            "a", "an", "the", "and", "or", "but", "is", "are", "was", "were", "of", "to",
            "in", "on", "at", "for", "with", "by", "it", "its", "this", "that", "as", "be",
            "can", "from", "has", "have", "had", "not", "they", "their", "which", "who")));

    /** Lowercase, handle apostrophes, strip punctuation, drop stop words, and stem tokens. */
    static List<String> tokenize(String text) {
        List<String> tokens = new ArrayList<>();
        if (text == null || text.isEmpty()) {
            return tokens;
        }
        String normalized = text.toLowerCase().replace("'", "").replace("\u2019", "");
        for (String w : normalized.split("[^\\p{L}\\p{N}]+")) {
            if (!w.isEmpty() && !STOP_WORDS.contains(w)) {
                String stemmed = stem(w);
                if (!stemmed.isEmpty() && !STOP_WORDS.contains(stemmed)) {
                    tokens.add(stemmed);
                }
            }
        }
        return tokens;
    }

    /**
     * Lightweight rule-based English stemmer.
     * Normalizes common plurals, verb tenses, and derivational suffixes
     * so words like "jumps", "jumped", "jumping" map to "jump".
     */
    static String stem(String word) {
        if (word == null || word.length() <= 3) {
            return word == null ? "" : word;
        }

        String s = word;

        // Step 1: Plurals and 3rd-person singular verbs
        if (s.endsWith("ies") && s.length() > 4) {
            s = s.substring(0, s.length() - 3) + "y";
        } else if (s.endsWith("ves") && s.length() > 4) {
            s = s.substring(0, s.length() - 3) + "f";
        } else if (s.endsWith("es") && s.length() > 4
                && (s.endsWith("ses") || s.endsWith("xes") || s.endsWith("zes")
                || s.endsWith("ches") || s.endsWith("shes"))) {
            s = s.substring(0, s.length() - 2);
        } else if (s.endsWith("s") && !s.endsWith("ss") && !s.endsWith("us") && !s.endsWith("is")) {
            s = s.substring(0, s.length() - 1);
        }

        // Step 2: Past tense and progressive verbs (-ied, -ed, -ing)
        if (s.endsWith("ied") && s.length() > 4) {
            s = s.substring(0, s.length() - 3) + "y";
        } else if (s.endsWith("ing") && s.length() > 5) {
            String base = s.substring(0, s.length() - 3);
            if (containsVowel(base)) {
                s = normalizeShortStem(base);
            }
        } else if (s.endsWith("ed") && s.length() > 4) {
            String base = s.substring(0, s.length() - 2);
            if (containsVowel(base)) {
                s = normalizeShortStem(base);
            }
        }

        // Step 3: Common derivational suffixes
        String[] suffixes = {
                "ational", "ization", "fulness", "ousness", "iveness",
                "ation", "ement", "ment", "ness", "able", "ible",
                "ally", "ity", "ers", "er", "ly"
        };
        for (String suffix : suffixes) {
            if (s.endsWith(suffix) && s.length() - suffix.length() >= 3) {
                s = s.substring(0, s.length() - suffix.length());
                break;
            }
        }

        // Step 4: Normalize trailing silent 'e' on longer stems (e.g., "create" -> "creat")
        if (s.endsWith("e") && s.length() > 4) {
            s = s.substring(0, s.length() - 1);
        }

        return s;
    }

    private static boolean containsVowel(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == 'a' || c == 'e' || c == 'i' || c == 'o' || c == 'u' || c == 'y') {
                return true;
            }
        }
        return false;
    }

    private static String normalizeShortStem(String base) {
        int len = base.length();
        // Collapse double consonant (e.g., "running" -> "runn" -> "run")
        if (len >= 2 && base.charAt(len - 1) == base.charAt(len - 2)
                && "lsz".indexOf(base.charAt(len - 1)) == -1) {
            return base.substring(0, len - 1);
        }
        // Restore silent 'e' on very short stems (e.g., "using" -> "us" -> "use")
        if (len <= 2) {
            return base + "e";
        }
        return base;
    }

    /** Generate sliding word n-grams (e.g. bigrams for n=2, trigrams for n=3). */
    static List<String> ngrams(List<String> tokens, int n) {
        if (n < 1) {
            throw new IllegalArgumentException("n-gram size must be >= 1");
        }
        if (n == 1) {
            return new ArrayList<>(tokens);
        }
        List<String> result = new ArrayList<>();
        for (int i = 0; i <= tokens.size() - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                if (j > 0) sb.append(' ');
                sb.append(tokens.get(i + j));
            }
            result.add(sb.toString());
        }
        return result;
    }

    /** Build token/n-gram -> frequency map. */
    static Map<String, Integer> frequencyMap(List<String> items) {
        Map<String, Integer> freq = new HashMap<>();
        for (String item : items) {
            freq.merge(item, 1, Integer::sum);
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

    /** Jaccard similarity over unique items: |A intersection B| / |A union B|. */
    static double jaccardSimilarity(Set<String> a, Set<String> b) {
        if (a.isEmpty() && b.isEmpty()) return 0.0;
        Set<String> intersection = new HashSet<>(a);
        intersection.retainAll(b);
        Set<String> union = new HashSet<>(a);
        union.addAll(b);
        return union.isEmpty() ? 0.0 : (double) intersection.size() / union.size();
    }

    /** Overlap of vocabulary: shared unique words / unique words in the smaller doc. */
    static double vocabularyOverlap(Map<String, Integer> a, Map<String, Integer> b) {
        Set<String> shared = new HashSet<>(a.keySet());
        shared.retainAll(b.keySet());
        int smaller = Math.min(a.size(), b.size());
        return smaller == 0 ? 0.0 : (double) shared.size() / smaller;
    }

    static String verdict(double score) {
        if (score >= 0.85) return "Very likely plagiarized";
        if (score >= 0.65) return "Suspicious - review manually";
        if (score >= 0.35) return "Some similarity";
        return "Likely original";
    }

    public static void main(String[] args) {
        String text1, text2;
        int ngramSize = DEFAULT_NGRAM_SIZE;

        if (args.length == 1) {
            System.err.println("Usage: java PlagiarismChecker <file1> <file2> [ngramSize]");
            return;
        }

        if (args.length >= 2) {
            try {
                text1 = new String(Files.readAllBytes(Paths.get(args[0])), StandardCharsets.UTF_8);
                text2 = new String(Files.readAllBytes(Paths.get(args[1])), StandardCharsets.UTF_8);
            } catch (IOException e) {
                System.err.println("Error reading input file: " + e.getMessage());
                return;
            }
            if (args.length >= 3) {
                try {
                    ngramSize = Integer.parseInt(args[2]);
                    if (ngramSize < 1) {
                        System.err.println("n-gram size must be >= 1; using default " + DEFAULT_NGRAM_SIZE);
                        ngramSize = DEFAULT_NGRAM_SIZE;
                    }
                } catch (NumberFormatException e) {
                    System.err.println("Invalid n-gram size '" + args[2] + "'; using default " + DEFAULT_NGRAM_SIZE);
                }
            }
        } else {
            // Demo input showing stemming ("jumps"/"jumped", "dogs"/"dog") + n-grams
            text1 = "The quick brown fox jumps over the lazy dogs near the river bank.";
            text2 = "A quick brown fox jumped over a lazy dog close to the river bank.";
            System.out.println("(No files given - using demo sentences)\n");
        }

        List<String> tokens1 = tokenize(text1);
        List<String> tokens2 = tokenize(text2);

        Map<String, Integer> wordFreq1 = frequencyMap(tokens1);
        Map<String, Integer> wordFreq2 = frequencyMap(tokens2);

        List<String> ngrams1 = ngrams(tokens1, ngramSize);
        List<String> ngrams2 = ngrams(tokens2, ngramSize);
        Map<String, Integer> ngramFreq1 = frequencyMap(ngrams1);
        Map<String, Integer> ngramFreq2 = frequencyMap(ngrams2);

        double wordCosine = cosineSimilarity(wordFreq1, wordFreq2);
        double ngramCosine = cosineSimilarity(ngramFreq1, ngramFreq2);
        double ngramJaccard = jaccardSimilarity(ngramFreq1.keySet(), ngramFreq2.keySet());
        double overlap = vocabularyOverlap(wordFreq1, wordFreq2);

        // Weighted score: balances stemmed word overlap and phrase (n-gram) order
        double combinedScore = 0.5 * wordCosine + 0.5 * ngramCosine;

        Set<String> sharedNgrams = new TreeSet<>(ngramFreq1.keySet());
        sharedNgrams.retainAll(ngramFreq2.keySet());

        System.out.printf("Stemmed word cosine : %.2f%%%n", wordCosine * 100);
        System.out.printf("%d-gram cosine       : %.2f%%%n", ngramSize, ngramCosine * 100);
        System.out.printf("%d-gram Jaccard      : %.2f%%%n", ngramSize, ngramJaccard * 100);
        System.out.printf("Vocabulary overlap  : %.2f%%%n", overlap * 100);
        System.out.printf("Combined score      : %.2f%%%n", combinedScore * 100);
        System.out.println("Verdict             : " + verdict(combinedScore));
        System.out.println("Shared " + ngramSize + "-grams      : " + sharedNgrams);
    }
}
