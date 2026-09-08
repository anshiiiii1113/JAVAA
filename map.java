import java.util.HashMap; 

public class map { 
    public static void main(String[] args) {
        // HashMap<Integer, String> map = new HashMap<>();
        // map.put(1, "one");
        // map.put(2, "two");
        // map.put(3, "three");
        
        
        // for (HashMap.Entry<Integer, String> entry : map.entrySet()) {
        //     System.out.println(entry.getKey() + " = " + entry.getValue());
        // }
        

        // for (Integer key : map.keySet()) {
        //     System.out.println(key + " = " + map.get(key));
        // }
        HashMap<String, String> map2 = new HashMap<>();
        map2.put("a", "apple");
        map2.put("b", "banana");
        map2.put("c", "cherry");
        map2.put("d", "date");
        
                for(String key : map2.keySet()) {
                    System.out.println(key + " = " + map2.get(key));
                }
                // for(String value : map2.values()) {
                //     System.out.println(value);
                // }
        }

    
} 
