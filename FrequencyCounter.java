import java.util.HashMap;
import java.util.Map;

public class FrequencyCounter {
    public static void main(String[] args) {
        int[] numbers = {1, 2, 8, 2, 1, 4, 2, 8, 1, 1};
        
        Map<Integer, Integer> frequencies = new HashMap<>();

        for (int num : numbers) {
            // If num is absent, put 1. If present, add 1 to the old value.
            frequencies.merge(num, 1, Integer::sum);
        }

        System.out.println(frequencies); // Output: {1=4, 2=3, 4=1, 8=2}
    }
}
