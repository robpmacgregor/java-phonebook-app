package contacts;

import java.io.InputStream;
import java.io.PrintStream;
import java.text.ParseException;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

class ContactsApp {
    private PrintStream printStream;
    private Scanner scanner;
    private PhonebookFactory phonebookFactory;
    private PersonFactory personFactory;
    private OrganisationFactory organisationFactory;
    private Menu menu;
    private Phonebook phonebook;
    private Validator validator;

    public ContactsApp(InputStream inputStream, PrintStream printStream, PhonebookFactory phonebookFactory, PersonFactory personFactory, OrganisationFactory organisationFactory, Validator validator) {
        this.printStream = printStream;
        this.scanner = new Scanner(inputStream);
        this.phonebookFactory = phonebookFactory;
        this.personFactory = personFactory;
        this.organisationFactory = organisationFactory;
        this.validator = validator;
        this.menu = new Menu();
        this.phonebook = this.phonebookFactory.create();

    }
    class Menu {
        public static final String[] ACTIONS = new String[]{"add", "remove", "edit", "count", "info", "exit"};

        public String getAction() {
            StringInput input = new StringInput(scanner,"Enter action("+ Arrays.stream(ACTIONS).reduce("", (acc, nxt)-> acc + nxt + ", ").replaceAll(", $", "") +"): ");
            Output output = new Output(printStream, input.getLabel());
            output.println();
            return input.getValue();
        }
    }

    public void start() throws ParseException {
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
                case "add" -> {
                    boolean added = false;
                    try {
                        added = addAction(
                                selectTypeAction()
                        );
                    } catch (RuntimeException e) {
                        Output errorMessage = new Output(printStream, e.getMessage());
                        errorMessage.println();
                    }
                    if (added) {
                        Output successMessage = new Output(printStream, "The record added.\n");
                        successMessage.println();
                    }
                }
                case "remove" -> {
                    listAction();
                    removeAction(
                            selectRecordAction()
                    );
                    Output successMessage = new Output(printStream, "The record removed!\n");
                    successMessage.println();
                }
                case "edit" -> {
                    boolean edited = false;
                    listAction();
                    try{
                        edited = editAction(
                                selectRecordAction()
                        );
                    } catch (IllegalArgumentException e) {
                        Output errorMessage = new Output(printStream, e.getMessage());
                        errorMessage.println();
                    }
                    if (edited) {
                        Output successMessage = new Output(printStream, "The record updated!\n");
                        successMessage.println();
                    }

                }
                case "count" -> {
                    int count = countAction();
                    Output countMessage = new Output(printStream, "The Phone Book has " + count + " records.\n");
                    countMessage.println();
                }
                case "info" -> {
                    listAction();
                    infoAction(
                            selectRecordAction()
                    );
                }

                case "exit" -> run = false;
            }
        }
    }

    private boolean addAction(String type) throws IllegalArgumentException, ParseException {
        Contact contact = switch (type.toUpperCase()) {
            case "PERSON" -> addPersonSubAction();
            case "ORGANIZATION" -> addOrganisationSubAction();
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
        phonebook.addContact(contact);

        return true;
    }

    private Contact addPersonSubAction() throws ParseException  {
        StringInput firstNameInput = new StringInput(scanner,"Enter the name:");
        Output firstNameOutput = new Output(printStream, firstNameInput.getLabel());
        firstNameOutput.println();
        String firstName = firstNameInput.getValue();

        StringInput lastNameInput = new StringInput(scanner,"Enter the surname:");
        Output lastNameOutput = new Output(printStream, lastNameInput.getLabel());
        lastNameOutput.println();
        String lastName = lastNameInput.getValue();

        StringInput dateOfBirthInput = new StringInput(scanner,"Enter the birth date:");
        Output dateOfBirthOutput = new Output(printStream, dateOfBirthInput.getLabel());
        dateOfBirthOutput.println();
        String dateOfBirth = dateOfBirthInput.getValue();

        if (!validator.validate(dateOfBirth, "dateOfBirth")) {
            Output dateOfBirthError = new Output(printStream, "Bad date of birth!");
            dateOfBirthError.println();
            dateOfBirth = Person.MISSING_DATA_PLACEHOLDER;
        }

        StringInput genderInput = new StringInput(scanner,"Enter the gender (M, F):");
        Output genderOutput = new Output(printStream, genderInput.getLabel());
        genderOutput.println();
        String gender = genderInput.getValue();

        if (!validator.validate(gender, "gender")) {
            Output genderError = new Output(printStream, "Bad gender!");
            genderError.println();
            gender = Person.MISSING_DATA_PLACEHOLDER;
        }

        StringInput numberInput = new StringInput(scanner,"Enter the number:");
        Output numberOutput = new Output(printStream, numberInput.getLabel());
        numberOutput.println();
        String number = numberInput.getValue();

        if (!validator.validate(number, "phoneNumber")) {
            new Output(printStream, "Wrong number format!").println();
            number = Person.PHONE_NUMBER_PLACEHOLDER;
        }

        return personFactory.create(firstName, lastName, dateOfBirth, gender, number);
    }

    private Contact addOrganisationSubAction() throws IllegalArgumentException {
        StringInput nameInput = new StringInput(scanner,"Enter the name:");
        Output nameOutput = new Output(printStream, nameInput.getLabel());
        nameOutput.println();
        String name = nameInput.getValue();

        StringInput addressInput = new StringInput(scanner,"Enter the address:");
        Output addressOutput = new Output(printStream, addressInput.getLabel());
        addressOutput.println();
        String address = addressInput.getValue();

        StringInput numberInput = new StringInput(scanner,"Enter the number:");
        Output numberOutput = new Output(printStream, numberInput.getLabel());
        numberOutput.println();
        String number = numberInput.getValue();

        return organisationFactory.create(name, address, number);
    }

    private void listAction() {
        for (int i = 0; i < phonebook.getLength(); i++) {
            Contact contact = phonebook.getContacts().get(i);

            Output output = new Output(
                    printStream,
                    (i+1) + ". " + new ListOutputTemplate(contact));
            output.println();
        }
    }

    class ListOutputTemplate {
        private Contact contact;
        public ListOutputTemplate(Contact contact) {
            this.contact = contact;
        }
        private String buildPersonString() {
            Person person = (Person) contact;
            return person.getFirstName() + " " + person.getLastName();
        }

        private String buildOrganisationString() {
            Organisation organisation = (Organisation) contact;
            return organisation.getName();
        }

        @Override
        public String toString() {
            return contact.isPerson() ? buildPersonString() :buildOrganisationString();
        }
    }

    private void infoAction(int id) {
        Contact contact = phonebook.getContact(id);

        Output output = new Output(printStream, new DetailOutputTemplate(contact).toString());
        output.println();
    }

    class DetailOutputTemplate {
        private Contact contact;
        public DetailOutputTemplate(Contact contact) {
            this.contact = contact;
        }
        private String buildPersonString() {
            Person person = (Person) contact;
            return String.format(
                    "Name: %s%n" +
                            "Surname: %s%n" +
                            "Birth date: %s%n" +
                            "Gender: %s%n" +
                            "Number: %s%n" +
                            "Time created: %s%n" +
                            "Time last edit: %s%n",
                    person.getFirstName(),
                    person.getLastName(),
                    person.getDateOfBirth(),
                    person.getGender(),
                    person.getPhoneNumber(),
                    person.getCreatedAt(),
                    person.getModifiedAt()
            );
        }

        private String buildOrganisationString() {
            Organisation organisation = (Organisation) contact;
            return String.format(
                    "Organization name: %s%n" +
                            "Address: %s%n" +
                            "Number: %s%n" +
                            "Time created: %s%n" +
                            "Time last edit: %s%n",
                    organisation.getName(),
                    organisation.getAddress(),
                    organisation.getPhoneNumber(),
                    organisation.getCreatedAt(),
                    organisation.getModifiedAt()
            );
        }

        @Override
        public String toString() {
            return contact.isPerson() ? buildPersonString() :buildOrganisationString();
        }
    }

    private int selectRecordAction() {
        StringInput input = new StringInput(scanner,"Select a record:");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return Integer.parseInt(input.getValue()) -1;
    }

    private String selectTypeAction() {
        StringInput input = new StringInput(scanner,"Enter the type (person, organization):");
        Output output = new Output(printStream, input.getLabel());
        output.println();
        return input.getValue();
    }

    private void removeAction(int id) {
        phonebook.removeContact(id);
    }

    private int countAction() {
        return phonebook.getLength();
    }

    private Optional<String> preActionCheck(String action) {
        return switch (action) {
            case "edit" -> (phonebook.getLength() == 0) ? Optional.of("No records to edit!") : Optional.empty();
            case "remove" -> (phonebook.getLength() == 0) ? Optional.of("No records to remove!") : Optional.empty();
            default -> Optional.empty();
        };
    }

    private boolean editAction(int id) {
        boolean edited = false;
        Contact contact = phonebook.getContact(id);

        if (contact.isPerson()) {
            edited = editPersonSubAction(contact);
        } else {
            edited = editOrganisationSubAction(contact);
        }

        phonebook.editContact(id, contact);
        return edited;
    }
    private boolean editPersonSubAction(Contact contact) {
        StringInput fieldInput = new StringInput(scanner,"Select a field (name, surname, gender, date of birth, number):");
        Output fieldOutput = new Output(printStream, fieldInput.getLabel());
        fieldOutput.println();
        String fieldValue = fieldInput.getValue();
        if (fieldValue.equals("number")) {
            return editContactProperty(fieldValue, contact);
        } else {
            return editPersonProperty(fieldValue, (Person) contact);
        }
    }

    private boolean editOrganisationSubAction(Contact contact) {
        StringInput fieldInput = new StringInput(scanner,"Select a field (name, address, number):");
        Output fieldOutput = new Output(printStream, fieldInput.getLabel());
        fieldOutput.println();
        String fieldValue = fieldInput.getValue();

        if (fieldValue.equals("number")) {
            return editContactProperty(fieldValue, contact);
        } else {
            return editOrganisationProperty(fieldValue, (Organisation) contact);
        }
    }

    private boolean editContactProperty(String property, Contact contact) throws IllegalArgumentException {
        switch (property.toUpperCase()) {
            case "NUMBER" -> {
                StringInput numberInput = new StringInput(scanner,"Enter the number:");
                Output numberOutput = new Output(printStream, numberInput.getLabel());
                numberOutput.println();
                String number = numberInput.getValue();

                if (!validator.validate(number, "phoneNumber")) {
                    new Output(printStream, "Wrong number format!").println();
                    number = Person.PHONE_NUMBER_PLACEHOLDER;
                }
                contact.setPhoneNumber(number);
            }
        }
        return true;
    }

    private boolean editPersonProperty(String property, Person person) {
        switch (property.toUpperCase()){
            case "NAME" -> {
                StringInput firstNameInput = new StringInput(scanner, "Enter the name:");
                Output firstNameOutput = new Output(printStream, firstNameInput.getLabel());
                firstNameOutput.println();
                String firstName = firstNameInput.getValue();
                person.setFirstName(firstName);
            }
            case "SURNAME" -> {
                StringInput lastNameInput = new StringInput(scanner, "Enter the surname:");
                Output lastNameOutput = new Output(printStream, lastNameInput.getLabel());
                lastNameOutput.println();
                String lastName = lastNameInput.getValue();
                person.setLastName(lastName);
            }
            case "GENDER" -> {
                StringInput genderInput = new StringInput(scanner, "Enter the gender:");
                Output genderOutput = new Output(printStream, genderInput.getLabel());
                genderOutput.println();
                String gender = genderInput.getValue();

                if (!validator.validate(gender, "gender")) {
                    new Output(printStream, "Bad gender!").println();
                    gender = Person.MISSING_DATA_PLACEHOLDER;
                }
                person.setGender(gender);
            }
            case "DATE OF BIRTH" -> {
                StringInput dateOfBirthInput = new StringInput(scanner, "Enter the date of birth:");
                Output dateOfBirthOutput = new Output(printStream, dateOfBirthInput.getLabel());
                dateOfBirthOutput.println();
                String dateOfBirth = dateOfBirthInput.getValue();

                if (!validator.validate(dateOfBirth, "dateOfBirth")) {
                    new Output(printStream, "Bad date of birth!").println();
                    dateOfBirth = Person.MISSING_DATA_PLACEHOLDER;
                }
                person.setDateOfBirth(dateOfBirth);
            }
        }
        return true;
    }

    private boolean editOrganisationProperty(String property, Organisation organisation) throws IllegalArgumentException{
        switch (property.toUpperCase()){
            case "NAME" -> {
                StringInput input = new StringInput(scanner, "Enter the name:");
                Output output = new Output(printStream, input.getLabel());
                output.println();
                String name = input.getValue();
                organisation.setName(name);
            }
            case "ADDRESS" -> {
                StringInput input = new StringInput(scanner,"Enter the address:");
                Output output = new Output(printStream, input.getLabel());
                output.println();
                String address = input.getValue();
                organisation.setAddress(address);
            }
        }
        return true;
    }
}

class Validator {
    private static final String DATE_OF_BIRTH_REGEX = "(19|20)[0-9]{2}[/-](0[1-9]|1[0-2])[/-]([0-2][0-9]|3[0-1])";
    private static final String GENDER_REGEX = "[MF]";
    private static final String PHONE_NUMBER_REGEX = "\\+?(?:\\([0-9a-zA-Z]+\\)(?:[-\\s][0-9a-zA-Z]{2,})?|[0-9a-zA-Z]+(?:[-\\s]\\([0-9a-zA-Z]{2,}\\))?)(?:[-\\s][0-9a-zA-Z]{2,})*";

    public boolean validate(String value, String dataType) throws IllegalStateException {
        Pattern pattern = switch (dataType.toUpperCase()) {
            case "GENDER" -> Pattern.compile(GENDER_REGEX, Pattern.CASE_INSENSITIVE);
            case "DATEOFBIRTH" -> Pattern.compile(DATE_OF_BIRTH_REGEX);
            case "PHONENUMBER" -> Pattern.compile(PHONE_NUMBER_REGEX);
            default -> throw new IllegalStateException("Unexpected value: " + dataType.toUpperCase());
        };

        Matcher matcher = pattern.matcher(value);
        return matcher.matches();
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

abstract class Contact {
    private String phoneNumber;
    protected boolean isPerson = false;
    private Date createdAt;
    private Date modifiedAt;

    private static final String PHONE_NUMBER_REGEX = "\\+?(?:\\([0-9a-zA-Z]+\\)(?:[-\\s][0-9a-zA-Z]{2,})?|[0-9a-zA-Z]+(?:[-\\s]\\([0-9a-zA-Z]{2,}\\))?)(?:[-\\s][0-9a-zA-Z]{2,})*";
    public static final String PHONE_NUMBER_PLACEHOLDER = "[no number]";

    public Contact(String phoneNumber) {
        this.phoneNumber = phoneNumber;
        this.createdAt = new Date();
        this.modifiedAt = new Date();
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }

    public boolean isPerson() {
        return isPerson;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public Date getModifiedAt() {
        return modifiedAt;
    }
}

class Person extends Contact {
    private String firstName;
    private String lastName;
    private String dateOfBirth;
    private String gender;

    public static final String MISSING_DATA_PLACEHOLDER = "[no data]";


    public Person(String firstName, String lastName, String gender, String dateOfBirth, String phoneNumber) {
        super(phoneNumber);
        this.isPerson = true;
        this.firstName = firstName;
        this.lastName = lastName;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
    }

    public String getFirstName() {
        return firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getDateOfBirth() {
        return dateOfBirth;
    }

    public void setDateOfBirth(String dateOfBirth) {
        this.dateOfBirth = dateOfBirth;
    }

    public String getGender() {
        return gender;
    }

    public void setGender(String gender) {
        this.gender = gender;
    }
}

class Organisation extends Contact {
    private String orgName;
    private  String address;

    public Organisation(String orgName, String address, String phoneNumber) {
        super(phoneNumber);
        this.orgName = orgName;
        this.address = address;
    }

    public String getName() {
        return orgName;
    }

    public void setName(String orgName) {
        this.orgName = orgName;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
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

class PersonFactory{
    public Person create(String firstName, String lastName, String dateOfBirth, String gender, String phoneNumber) {
        return new Person(firstName, lastName, gender, dateOfBirth, phoneNumber);
    }
}

class OrganisationFactory{
    public Contact create(String name, String address, String phoneNumber) {
        return new Organisation(name, address, phoneNumber);
    }
}


public class Main {
    public static void main(String[] args) throws ParseException {
        ContactsApp app = new ContactsApp(
                System.in,
                System.out,
                new PhonebookFactory(),
                new PersonFactory(),
                new OrganisationFactory(),
                new Validator()
        );

        app.start();
    }
}
