import java.util.Scanner;

class Main {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String regNum = scanner.nextLine(); // a valid or invalid registration number

        /* write your code here */
        String letterGroup = "ABEKMHOPCTYX";
        String regex = "[" + letterGroup + "][0-9]{3}[" + letterGroup+ "]{2}";

        System.out.println(regNum.matches(regex));
    }
}