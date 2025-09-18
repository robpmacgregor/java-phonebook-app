package contacts;

import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

interface Factory<T> {
    T create();
}

class ContactsApp {
    private PrintStream printStream;
    private Scanner scanner;
    private PhonebookFactory phonebookFactory;
    private ContactFactory contactFactory;
    private Menu menu;
    private Phonebook phonebook;

    public ContactsApp(InputStream inputStream, PrintStream printStream, PhonebookFactory phonebookFactory, ContactFactory contactFactory) {
        this.printStream = printStream;
        this.scanner = new Scanner(inputStream);
        this.phonebookFactory = phonebookFactory;
        this.contactFactory = contactFactory;
        this.menu = new Menu();
        this.phonebook = this.phonebookFactory.create();

    }
    class Menu {
        public static final String[] ACTIONS = new String[]{"add", "remove", "edit", "count", "list", "exit"};

        public String getAction() {
            StringInput input = new StringInput(scanner,"Enter action("+ Arrays.stream(ACTIONS).reduce("", (acc, nxt)-> acc + nxt + ", ").replaceAll(", $", "") +"): ");
            Output output = new Output(printStream, input.getLabel());
            output.println();
            return input.getValue();
        }
    }

    public void start() {
        boolean run = true;
        while (run) {
            String action = menu.getAction();
            Optional<String> preActionCheckError = preActionCheck(action);

            if (preActionCheckError.isPresent()) {
                Output errorMessage = new Output(printStream, preActionCheckError.get());
                errorMessage.println();
                continue;
            }
            switch (action) {
                case "add":
                        addAction();
                    break;
                case "remove":
                    listAction();
                    removeAction(
                            selectRecordAction()
                    );
                    break;
                case "edit":
                    listAction();
                    editAction(
                            selectRecordAction()
                    );
                    break;
                case "count":
                    countAction();
                    break;
                case "list":
                    listAction();
                    break;
                case "exit":
                    run = false;
                    break;
            }
        }
    }

    private void addAction() throws IllegalArgumentException {
        StringInput firstNameInput = new StringInput(scanner,"Enter the name:");
        Output firstNameOutput = new Output(printStream, firstNameInput.getLabel());
        firstNameOutput.println();
        String firstName = firstNameInput.getValue();
        StringInput lastNameInput = new StringInput(scanner,"Enter the surname:");
        Output lastNameOutput = new Output(printStream, lastNameInput.getLabel());
        lastNameOutput.println();
        String lastName = lastNameInput.getValue();
        StringInput numberInput = new StringInput(scanner,"Enter the number:");
        Output numberOutput = new Output(printStream, numberInput.getLabel());
        numberOutput.println();
        String number = numberInput.getValue();

        try{
            Contact contact = contactFactory.create(firstName, lastName, number);
            phonebook.addContact(contact);

        } catch (IllegalArgumentException e) {
            Contact contact = contactFactory.create(firstName, lastName);
            phonebook.addContact(contact);
            Output errorMessage = new Output(printStream, e.getMessage());
            errorMessage.println();
        }
        Output successMessage = new Output(printStream, "The record added.");
        successMessage.println();
    }

    private void listAction() {
        for (int i = 0; i < phonebook.getLength(); i++) {
            Contact contact = phonebook.getContacts().get(i);
            Output output = new Output(
                    printStream,
                    (i+1) + ". " + contact.getFirstName() + " " +
                            contact.getLastName() + ", " + contact.getPhoneNumber()
            );
            output.println();
        }
    }

    private int selectRecordAction() {
        StringInput input = new StringInput(scanner,"Select a record:");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return Integer.parseInt(input.getValue()) -1;
    }

    private void removeAction(int id) {
        phonebook.removeContact(id);

        Output successMessage = new Output(printStream, "The record removed!");
        successMessage.println();
    }

    private void countAction() {
        int count = phonebook.getLength();
        Output countMessage = new Output(printStream, "The Phone Book has " + count + " records.");
        countMessage.println();
    }

    private Optional<String> preActionCheck(String action) {
        return switch (action) {
            case "edit" -> (phonebook.getLength() == 0) ? Optional.of("No records to edit!") : Optional.empty();
            case "remove" -> (phonebook.getLength() == 0) ? Optional.of("No records to remove!") : Optional.empty();
            default -> Optional.empty();
        };
    }

    private void editAction(int id) {
        Contact contact = phonebook.getContact(id);

        StringInput fieldInput = new StringInput(scanner,"Select a field (name, surname, number):");
        Output fieldOutput = new Output(printStream, fieldInput.getLabel());
        fieldOutput.println();

        editContactProperty(fieldInput.getValue(), contact);

        try{
            phonebook.editContact(id, contact);
            Output successMessage = new Output(printStream, "The record updated!");
            successMessage.println();
        } catch (IllegalArgumentException e) {
            Output errorMessage = new Output(printStream, e.getMessage());
            errorMessage.println();
        }
    }

    private void editContactProperty(String property, Contact contact) {
        switch (property){
            case "name":
                StringInput firstNameInput = new StringInput(scanner,"Enter the name:");
                Output firstNameOutput = new Output(printStream, firstNameInput.getLabel());
                firstNameOutput.println();
                String firstName = firstNameInput.getValue();
                contact.setFirstName(firstName);
                break;
            case "surname":
                StringInput lastNameInput = new StringInput(scanner,"Enter the surname:");
                Output lastNameOutput = new Output(printStream, lastNameInput.getLabel());
                lastNameOutput.println();
                String lastName = lastNameInput.getValue();
                contact.setLastName(lastName);
                break;
            case "number":
                StringInput numberInput = new StringInput(scanner,"Enter the number:");
                Output numberOutput = new Output(printStream, numberInput.getLabel());
                numberOutput.println();
                String number = numberInput.getValue();
                try {
                    contact.setPhoneNumber(number);
                } catch (IllegalArgumentException e) {
                    contact.unsetPhoneNumber();
                    Output errorMessage = new Output(printStream, e.getMessage());
                    errorMessage.println();
                }
                break;
        }
    }
}

class Phonebook {
    ArrayList<Contact> contacts = new ArrayList<>();

    public void addContact(Contact contact) {
        contacts.add(contact);
    }
    public Contact getContact(int index) {
        return contacts.get(index);
    }
    public ArrayList<Contact> getContacts() {
        return contacts;
    }
    public void removeContact(int id) {
        contacts.remove(id);
    }

    public void editContact(int id, Contact contact) {
        contacts.set(id, contact);
    }

    public int getLength() {
        return contacts.size();
    }
}

class Contact {
    private String firstName;
    private String lastName;
    private String phoneNumber;

    private static final String PHONE_NUMBER_REGEX = "\\+?(?:\\([0-9a-zA-Z]+\\)(?:[-\\s][0-9a-zA-Z]{2,})?|[0-9a-zA-Z]+(?:[-\\s]\\([0-9a-zA-Z]{2,}\\))?)(?:[-\\s][0-9a-zA-Z]{2,})*";

    private static final String PHONE_NUMBER_PLACEHOLDER = "[no number]";

    public Contact(String firstName, String lastName, String phoneNumber) {
        this.firstName = firstName;
        this.lastName = lastName;
        setPhoneNumber(phoneNumber);
    }

    public Contact(String firstName, String lastName) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.phoneNumber = PHONE_NUMBER_PLACEHOLDER;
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

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public void setPhoneNumber(String phoneNumber) {
        Pattern pattern = Pattern.compile(PHONE_NUMBER_REGEX, Pattern.CASE_INSENSITIVE);
        Matcher matcher = pattern.matcher(phoneNumber);

        if(!matcher.matches()) {
            throw new IllegalArgumentException("Wrong number format!");
        }
        this.phoneNumber = phoneNumber;
    }

    public void unsetPhoneNumber() {

        this.phoneNumber = PHONE_NUMBER_PLACEHOLDER;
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
        return scanner.nextLine();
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
    public Contact create(String firstName, String lastName) {
        return new Contact(firstName, lastName);
    }
}



public class Main {
    public static void main(String[] args) {
        ContactsApp app = new ContactsApp(
                System.in,
                System.out,
                new PhonebookFactory(),
                new ContactFactory()
        );

        app.start();
    }
}
