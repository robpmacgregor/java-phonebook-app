import java.util.ArrayList;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String stringWithNumbers = scanner.nextLine();

        Pattern pattern = Pattern.compile("[0-9]{10,}");

        Matcher matcher = pattern.matcher(stringWithNumbers);

        ArrayList<String> matches = new ArrayList<>();
        while(matcher.find()) {
            matches.add(matcher.group());
        }

        if (matches.isEmpty()) {
            System.out.println("No matches found.");
        }

        matches.forEach(m -> System.out.println(m +":"+m.length()));
    }
}