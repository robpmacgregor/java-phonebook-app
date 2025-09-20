import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        Integer x = 100;
        Integer y = x;

        x++; x--;

        System.out.println(x == y);
    }
}