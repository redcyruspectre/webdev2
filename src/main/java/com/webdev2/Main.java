package com.webdev2;

public class Main {
    public static void main(String[] args) {
        Roster roster = new Roster();
        roster.addStudent(new Student("Alice", 20, "BSIT"));
        roster.addStudent(new Student("Bob", 17, "BSCS"));
        roster.addStudent(new Student("Carla", 19, "BSIT"));
        roster.addStudent(new Student("Dan", 16, "BSIS"));
        roster.addStudent(new Student("Ella", 22, "BSCS"));
        roster.addStudent(new Student("Finn", 18, "BSIT"));

        try {
            roster.addStudent(new Student("Invalid", -5, "BSIT"));
        } catch (InvalidAgeException e) {
            System.err.println("ERROR: could not create student - " + e.getMessage());
        }
        System.out.println("Program continues after the exception.");

        System.out.println("\n--- Roster ---");
        roster.getStudents().forEach(System.out::println);

        System.out.println("\n--- Report ---");
        roster.printAdultReport();
    }
}
