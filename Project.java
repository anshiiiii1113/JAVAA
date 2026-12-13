import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * Plagiarism Detection System in Java
 * ------------------------------------
 * Features:
 * 1. String & Sequence Matching Algorithms:
 *    - Longest Common Subsequence (LCS - Relative Order Matching)
 *    - Longest Common Substring (Exact Consecutive Phrase Matching)
 *    - Word Overlap Percentage (Shared Content Token Analysis)
 * 2. Text Normalization & Stopword Filtering
 * 3. Interactive CLI with:
 *    - Direct text input comparison
 *    - File-to-file comparison (.txt)
 *    - Batch folder comparison (Pairwise matrix & ranked alerts)
 *    - Built-in live demo
 */
public class Project {

    // Common English Stopwords
    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "a", "about", "above", "after", "again", "against", "all", "am", "an", "and", "any", "are",
        "as", "at", "be", "because", "been", "before", "being", "below", "between", "both", "but",
        "by", "could", "did", "do", "does", "doing", "down", "during", "each", "few", "for", "from",
        "further", "had", "has", "have", "having", "he", "her", "here", "hers", "herself", "him",
        "himself", "his", "how", "i", "if", "in", "into", "is", "it", "its", "itself", "just",
        "me", "more", "most", "my", "myself", "no", "nor", "not", "now", "of", "off", "on", "once",
        "only", "or", "other", "our", "ours", "ourselves", "out", "over", "own", "s", "same", "she",
        "should", "so", "some", "such", "t", "than", "that", "the", "their", "theirs", "them",
        "themselves", "then", "there", "these", "they", "this", "those", "through", "to", "too",
        "under", "until", "up", "very", "was", "we", "were", "what", "when", "where", "which",
        "while", "who", "whom", "why", "will", "with", "would", "you", "your", "yours", "yourself",
        "yourselves"
    ));

    public static class DetectionResult {
        public String docAName;
        public String docBName;
        public int totalWordsA;
        public int totalWordsB;
        public double lcsSimilarity;
        public double wordOverlap;
        public int longestContiguousWords;
        public double overallScore;
        public List<String> commonKeywords;

        public String getRiskLevel() {
            if (overallScore >= 70.0) return "HIGH RISK (Potential Plagiarism)";
            if (overallScore >= 40.0) return "MODERATE SIMILARITY (Review Recommended)";
            return "LOW SIMILARITY (Likely Original)";
        }
    }

    // ==========================================
    // Preprocessing & Core Algorithm Methods
    // ==========================================

    /**
     * Cleans text and splits into lowercase tokens, optionally filtering stopwords.
     */
    public static List<String> preprocess(String text, boolean filterStopwords) {
        if (text == null) return Collections.emptyList();
        
        // Remove special characters, keep letters and digits
        String cleaned = text.toLowerCase().replaceAll("[^a-z0-9\\s]", " ");
        String[] rawTokens = cleaned.trim().split("\\s+");
        
        List<String> tokens = new ArrayList<>();
        for (String t : rawTokens) {
            if (t.isEmpty()) continue;
            if (filterStopwords && STOP_WORDS.contains(t)) continue;
            tokens.add(t);
        }
        return tokens;
    }

    /**
     * Builds a word frequency map.
     */
    public static Map<String, Integer> getFrequencyMap(List<String> tokens) {
        Map<String, Integer> freq = new HashMap<>();
        for (String token : tokens) {
            freq.put(token, freq.getOrDefault(token, 0) + 1);
        }
        return freq;
    }

    /**
     * Longest Common Subsequence (LCS) percentage.
     * Finds the longest sequence of words appearing in both texts in the same order.
     */
    public static double computeLCSSimilarity(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;
        
        int m = a.size();
        int n = b.size();
        int[][] dp = new int[m + 1][n + 1];

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.get(i - 1).equals(b.get(j - 1))) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                } else {
                    dp[i][j] = Math.max(dp[i - 1][j], dp[i][j - 1]);
                }
            }
        }
        int lcsLength = dp[m][n];
        return (2.0 * lcsLength / (m + n)) * 100.0;
    }

    /**
     * Longest Common Substring (Contiguous exact phrase match).
     * Finds the length of the longest consecutive sequence of identical words.
     */
    public static int computeLongestContiguousMatch(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0;

        int m = a.size();
        int n = b.size();
        int[][] dp = new int[m + 1][n + 1];
        int maxLen = 0;

        for (int i = 1; i <= m; i++) {
            for (int j = 1; j <= n; j++) {
                if (a.get(i - 1).equals(b.get(j - 1))) {
                    dp[i][j] = dp[i - 1][j - 1] + 1;
                    if (dp[i][j] > maxLen) {
                        maxLen = dp[i][j];
                    }
                } else {
                    dp[i][j] = 0;
                }
            }
        }
        return maxLen;
    }

    /**
     * Computes Word Overlap percentage between two token lists.
     */
    public static double computeWordOverlap(List<String> a, List<String> b) {
        if (a.isEmpty() || b.isEmpty()) return 0.0;

        Set<String> setA = new HashSet<>(a);
        Set<String> setB = new HashSet<>(b);

        int commonCount = 0;
        for (String word : setA) {
            if (setB.contains(word)) {
                commonCount++;
            }
        }

        int totalUnique = setA.size() + setB.size() - commonCount;
        if (totalUnique == 0) return 0.0;

        return ((double) commonCount / totalUnique) * 100.0;
    }

    /**
     * Compares two documents using Sequence Matching and Word Overlap.
     */
    public static DetectionResult detectPlagiarism(String nameA, String textA, String nameB, String textB) {
        List<String> tokensAWithStop = preprocess(textA, false);
        List<String> tokensBWithStop = preprocess(textB, false);

        List<String> tokensANoStop = preprocess(textA, true);
        List<String> tokensBNoStop = preprocess(textB, true);

        Map<String, Integer> freqA = getFrequencyMap(tokensANoStop);
        Map<String, Integer> freqB = getFrequencyMap(tokensBNoStop);

        // 1. Longest Common Subsequence (Relative order match)
        double lcs = computeLCSSimilarity(tokensANoStop, tokensBNoStop);

        // 2. Word Overlap (Content words)
        double overlap = computeWordOverlap(tokensANoStop, tokensBNoStop);

        // 3. Longest Consecutive Phrase Match
        int contiguousMatch = computeLongestContiguousMatch(tokensAWithStop, tokensBWithStop);

        // Overall Score: 60% LCS + 40% Word Overlap
        double overall = (lcs * 0.60) + (overlap * 0.40);

        // Shared top keywords
        List<String> commonWords = new ArrayList<>();
        for (String word : freqA.keySet()) {
            if (freqB.containsKey(word)) {
                commonWords.add(word);
            }
        }
        commonWords.sort((w1, w2) -> Integer.compare(
            freqB.get(w2) + freqA.get(w2),
            freqB.get(w1) + freqA.get(w1)
        ));
        if (commonWords.size() > 8) {
            commonWords = commonWords.subList(0, 8);
        }

        DetectionResult result = new DetectionResult();
        result.docAName = nameA;
        result.docBName = nameB;
        result.totalWordsA = tokensAWithStop.size();
        result.totalWordsB = tokensBWithStop.size();
        result.lcsSimilarity = Math.min(100.0, lcs);
        result.wordOverlap = Math.min(100.0, overlap);
        result.longestContiguousWords = contiguousMatch;
        result.overallScore = Math.min(100.0, overall);
        result.commonKeywords = commonWords;

        return result;
    }

    // ==========================================
    // UI & Reporting Utilities
    // ==========================================

    private static String getProgressBar(double percentage) {
        int totalBars = 20;
        int filled = (int) Math.round((percentage / 100.0) * totalBars);
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < totalBars; i++) {
            if (i < filled) sb.append("=");
            else sb.append(" ");
        }
        sb.append(String.format("] %5.1f%%", percentage));
        return sb.toString();
    }

    public static void printReport(DetectionResult res) {
        System.out.println("\n" + "=".repeat(62));
        System.out.println("                 PLAGIARISM DETECTION REPORT                 ");
        System.out.println("=".repeat(62));
        System.out.printf(" Document 1 : %-20s (Words: %d)%n", res.docAName, res.totalWordsA);
        System.out.printf(" Document 2 : %-20s (Words: %d)%n", res.docBName, res.totalWordsB);
        System.out.println("-".repeat(62));
        System.out.println(" Metric Analysis:");
        System.out.printf("   - Longest Subsequence (LCS) : %s%n", getProgressBar(res.lcsSimilarity));
        System.out.printf("   - Word Overlap              : %s%n", getProgressBar(res.wordOverlap));
        System.out.printf("   - Longest Verbatim Phrase   : %d consecutive words%n", res.longestContiguousWords);
        System.out.println("-".repeat(62));
        System.out.printf(" OVERALL SIMILARITY            : %s%n", getProgressBar(res.overallScore));
        System.out.printf(" VERDICT                       : %s%n", res.getRiskLevel());
        System.out.println("-".repeat(62));
        if (!res.commonKeywords.isEmpty()) {
            System.out.println(" Top Shared Keywords   : " + String.join(", ", res.commonKeywords));
        } else {
            System.out.println(" Top Shared Keywords   : None found.");
        }
        System.out.println("=".repeat(62) + "\n");
    }

    // ==========================================
    // Interactive Modes
    // ==========================================

    public static void handleDirectTextInput(Scanner scanner) {
        System.out.println("\n--- [Mode 1] Direct Text Input Comparison ---");
        System.out.println("Enter first text (end with an empty line or type END on a new line):");
        String textA = readMultiLineInput(scanner);

        System.out.println("Enter second text (end with an empty line or type END on a new line):");
        String textB = readMultiLineInput(scanner);

        if (textA.trim().isEmpty() || textB.trim().isEmpty()) {
            System.out.println("[Error] One or both texts were empty!");
            return;
        }

        DetectionResult res = detectPlagiarism("Input_Text_1", textA, "Input_Text_2", textB);
        printReport(res);
    }

    public static void handleFileComparison(Scanner scanner) {
        System.out.println("\n--- [Mode 2] File-to-File Comparison ---");
        System.out.print("Enter path for File 1 (e.g. essay1.txt): ");
        String pathA = scanner.nextLine().trim();
        System.out.print("Enter path for File 2 (e.g. essay2.txt): ");
        String pathB = scanner.nextLine().trim();

        try {
            String textA = new String(Files.readAllBytes(Paths.get(pathA)), StandardCharsets.UTF_8);
            String textB = new String(Files.readAllBytes(Paths.get(pathB)), StandardCharsets.UTF_8);

            DetectionResult res = detectPlagiarism(new File(pathA).getName(), textA, new File(pathB).getName(), textB);
            printReport(res);
        } catch (NoSuchFileException e) {
            System.out.println("[Error] File not found: " + e.getFile());
        } catch (IOException e) {
            System.out.println("[Error] Could not read files: " + e.getMessage());
        }
    }

    public static void handleDirectoryScan(Scanner scanner) {
        System.out.println("\n--- [Mode 3] Batch Directory Comparison ---");
        System.out.print("Enter directory path containing .txt files (or '.' for current directory): ");
        String dirPath = scanner.nextLine().trim();
        if (dirPath.isEmpty()) dirPath = ".";

        File folder = new File(dirPath);
        if (!folder.exists() || !folder.isDirectory()) {
            System.out.println("[Error] Invalid directory path.");
            return;
        }

        File[] files = folder.listFiles((d, name) -> name.toLowerCase().endsWith(".txt"));
        if (files == null || files.length < 2) {
            System.out.println("[Error] At least 2 '.txt' files are required in the folder for comparison.");
            return;
        }

        System.out.println("\nScanning " + files.length + " text files...");
        Map<String, String> fileContents = new HashMap<>();
        for (File f : files) {
            try {
                fileContents.put(f.getName(), new String(Files.readAllBytes(f.toPath()), StandardCharsets.UTF_8));
            } catch (IOException e) {
                System.out.println("Warning: Could not read " + f.getName());
            }
        }

        List<DetectionResult> results = new ArrayList<>();
        List<String> names = new ArrayList<>(fileContents.keySet());
        for (int i = 0; i < names.size(); i++) {
            for (int j = i + 1; j < names.size(); j++) {
                String nameA = names.get(i);
                String nameB = names.get(j);
                DetectionResult res = detectPlagiarism(nameA, fileContents.get(nameA), nameB, fileContents.get(nameB));
                results.add(res);
            }
        }

        results.sort((r1, r2) -> Double.compare(r2.overallScore, r1.overallScore));

        System.out.println("\n" + "=".repeat(68));
        System.out.println("                    PAIRWISE SIMILARITY RANKING                     ");
        System.out.println("=".repeat(68));
        System.out.printf("%-18s %-18s %-10s %-18s%n", "File A", "File B", "Score", "Verdict");
        System.out.println("-".repeat(68));
        for (DetectionResult r : results) {
            String shortVerdict = r.overallScore >= 70 ? "HIGH RISK" : (r.overallScore >= 40 ? "MODERATE" : "LOW");
            System.out.printf("%-18s %-18s %5.1f%%    %-18s%n", 
                truncate(r.docAName, 16), 
                truncate(r.docBName, 16), 
                r.overallScore, 
                shortVerdict);
        }
        System.out.println("=".repeat(68));
    }

    public static void runDemo() {
        System.out.println("\n========================================================");
        System.out.println("           RUNNING AUTOMATED TEST DEMONSTRATIONS        ");
        System.out.println("========================================================");

        // Test Case 1: Exact / Near Copy
        String originalDoc = "Artificial intelligence and machine learning are revolutionizing modern computer science. " +
                             "Algorithms can process large volumes of data to discover patterns, automate complex decisions, " +
                             "and drive innovations in natural language processing and computer vision.";
                             
        String copiedDoc = "Artificial intelligence and machine learning are revolutionizing modern computer science. " +
                           "Algorithms can process huge volumes of data to discover patterns, automate complex decisions, " +
                           "and drive innovations in natural language processing and robotics.";

        // Test Case 2: Paraphrased Content
        String paraphrasedDoc = "Modern computing is transformed by intelligent machine systems. Data analysis through " +
                                "advanced computational methods enables automated decision making and pattern identification " +
                                "across various computer vision tasks.";

        // Test Case 3: Completely Unrelated Topic
        String unrelatedDoc = "Photosynthesis is the biological process used by plants to convert light energy into chemical energy. " +
                              "Chlorophyll pigments absorb solar radiation to synthesize glucose from carbon dioxide and water molecules.";

        System.out.println("\n>>> [DEMO 1] Testing Suspected Plagiarism (Direct modification of original)");
        printReport(detectPlagiarism("Original_Essay.txt", originalDoc, "Student_Submission.txt", copiedDoc));

        System.out.println("\n>>> [DEMO 2] Testing Paraphrased Topic (Same concept, different wording)");
        printReport(detectPlagiarism("Original_Essay.txt", originalDoc, "Paraphrased_Essay.txt", paraphrasedDoc));

        System.out.println("\n>>> [DEMO 3] Testing Different Topics (AI vs Biology)");
        printReport(detectPlagiarism("AI_Essay.txt", originalDoc, "Biology_Paper.txt", unrelatedDoc));
    }

    private static String readMultiLineInput(Scanner scanner) {
        StringBuilder sb = new StringBuilder();
        while (scanner.hasNextLine()) {
            String line = scanner.nextLine();
            if (line.equalsIgnoreCase("END") || line.trim().isEmpty() && sb.length() > 0) {
                break;
            }
            sb.append(line).append("\n");
        }
        return sb.toString();
    }

    private static String truncate(String s, int maxLen) {
        if (s.length() <= maxLen) return s;
        return s.substring(0, maxLen - 2) + "..";
    }

    // ==========================================
    // Main Menu
    // ==========================================

    public static void main(String[] args) {
        // If command line argument '--demo' is passed, run demo directly
        if (args.length > 0 && args[0].equalsIgnoreCase("--demo")) {
            runDemo();
            return;
        }

        Scanner scanner = new Scanner(System.in);
        while (true) {
            System.out.println("\n" + "=".repeat(48));
            System.out.println("        JAVA PLAGIARISM DETECTION SYSTEM        ");
            System.out.println("=".repeat(48));
            System.out.println(" 1. Compare Two Direct Text Inputs");
            System.out.println(" 2. Compare Two Files (.txt)");
            System.out.println(" 3. Batch Directory Scan (.txt files in folder)");
            System.out.println(" 4. Run Automated Demo (Preloaded Test Cases)");
            System.out.println(" 5. Exit");
            System.out.println("-".repeat(48));
            System.out.print("Enter your choice (1-5): ");

            String choice = scanner.nextLine().trim();
            switch (choice) {
                case "1":
                    handleDirectTextInput(scanner);
                    break;
                case "2":
                    handleFileComparison(scanner);
                    break;
                case "3":
                    handleDirectoryScan(scanner);
                    break;
                case "4":
                    runDemo();
                    break;
                case "5":
                    System.out.println("\nExiting Plagiarism Detector. Goodbye!\n");
                    return;
                default:
                    System.out.println("[!] Invalid choice. Please enter a number between 1 and 5.");
            }
        }
    }
}


