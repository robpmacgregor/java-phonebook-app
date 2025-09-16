package contacts;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.*;

interface Factory<T> {
    T create();
}

class ContactsApp {
    PrintStream printStream;
    Scanner scanner;
    PhonebookFactory phonebookFactory;
    ContactFactory contactFactory;

    public ContactsApp(InputStream inputStream, PrintStream printStream, PhonebookFactory phonebookFactory, ContactFactory contactFactory) {
        this.printStream = printStream;
        this.scanner = new Scanner(inputStream);
        this.phonebookFactory = phonebookFactory;
        this.contactFactory = contactFactory;
    }

    public void start() {
        String firstName = getFirstNameFromInput();
        String lastName = getLastNameFromInput();
        String phoneNumber = getPhoneNumberFromInput();

        Phonebook phonebook = phonebookFactory.create();
        Contact contact = contactFactory.create(firstName, lastName, phoneNumber);
        phonebook.addContact(contact);

        Output successMessage = new Output(printStream,
                "A record was created! \n" +
                "A Phone Book with a single record created!");

        successMessage.println();

    }

    private String getFirstNameFromInput() {
        StringInput input = new StringInput(scanner,"Enter the name of the person:\n");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return input.getValue();
    }

    private String getLastNameFromInput() {
        StringInput input = new StringInput(scanner,"Enter the surname of the person:\n");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return input.getValue();
    }

    private String getPhoneNumberFromInput() {
        StringInput input = new StringInput(scanner,"Enter the number:\n");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return input.getValue();
    }
}

class Phonebook {
    HashMap<String, Contact> contacts = new HashMap<>();

    public void addContact(Contact contact) {
        String key = contact.getLastName() + ", " + contact.getFirstName();
        contacts.put(key, contact);
    }
    public Contact getContact(String key) {
        return contacts.get(key);
    }
}

class Contact {
    private String firstName;
    private String lastName;
    private String phoneNumber;

    public Contact(String firstName, String lastName, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = phoneNumber;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }
}

class Output {
    String message;
    PrintStream printStream;

    public Output(PrintStream printStream, String message) {
        this.printStream = printStream;
        this.message = message;
    }

    public void println() {
        printStream.println(message);
    }
}

abstract class Input<T> {
    protected String label;
    protected Scanner scanner;

    public Input(Scanner scanner, String label) {
        this.label = label;
        this.scanner = scanner;
    }

    public String getLabel() {
        return label;
    }

    abstract public T getValue();
}

class StringInput extends Input<String> {
    public StringInput(Scanner scanner, String label) {
        super(scanner, label);
    }

    public String getValue() {
        return scanner.next();
    }
}
class PhonebookFactory {
    public Phonebook create() {
        return new Phonebook();
    }
}

class ContactFactory{
    public Contact create(String firstName, String lastName, String phoneNumber) {
        return new Contact(firstName, lastName, phoneNumber);
    }
}

public class Main {
    public static void main(String[] args) {
        ContactsApp app = new ContactsApp(
                System.in,
                System.out,
                new PhonebookFactory(),
                new ContactFactory());

        app.start();
    }
}
