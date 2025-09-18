 import java.util.ArrayList;
 import java.util.Scanner;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


class FindTheKeys {
    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);

        String text = scanner.nextLine();

        Pattern pattern = Pattern.compile("(?<=the\\s{1,10}key\\s{1,10}is\\s{1,10})([?!#aeiou]+|[0-9b-df-hj-np-tv-z]+)(?=\\s|$)", Pattern.CASE_INSENSITIVE);

        Matcher matcher = pattern.matcher(text);

        ArrayList<String> matches = new ArrayList<>();

        while(matcher.find()) {
            matches.add(matcher.group());
        }

        matches.forEach(System.out::println);

    }
}