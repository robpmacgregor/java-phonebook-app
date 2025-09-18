import java.util.ArrayList;
import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class Main {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String text = scanner.nextLine();

        Pattern pattern = Pattern.compile("(?i)(?<=password:?)\\s*[0-9a-zA-Z]+");

        Matcher matcher = pattern.matcher(text);

        ArrayList<String> matches = new ArrayList<>();

            while (matcher.find()) {
               matches.add(matcher.group().trim());
            }

            if (matches.isEmpty()) {
                System.out.println("No passwords found.");
            } else {
                matches.forEach(System.out::println);
            }

    }
}