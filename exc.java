class Calculator {

    void accept(int a, int b) {

        if (a == 0 || b == 0) {
            throw new ArithmeticException("Don't use 0");
        }

        System.out.println(a);
        System.out.println(b);
    }
}

public class exc {
    public static void main(String[] args) {

         Calculator obj = new Calculator();

               obj.accept(10, 0);
      
    
}