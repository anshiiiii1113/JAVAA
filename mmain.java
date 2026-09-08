class Student {

    void show() {
        System.out.println("This is show method of Student");
    }

    void display() {
        System.out.println("This is display method of Student");
    }
}

class ChildStudent extends Student {

    void childMethod() {
        System.out.println("This is child method");
    }
}

public class mmain {
    public static void main(String[] args) {

        ChildStudent obj = new ChildStudent();

        obj.show();
        obj.display();

        
        obj.childMethod();
        System.out.println(obj instanceof ChildStudent);
        System.out.println(obj instanceof Student);
    }
}