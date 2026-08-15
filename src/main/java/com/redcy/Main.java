package com.redcy;

public class Main {
    public static void main(String[] args) {
        Roster roster = new Roster();

        System.out.println("=== TASK 4: Exception Handling Demonstration ===");
        try {
            roster.addStudent(new Student("Invalid Student", -5, "BSIT"));
        } catch (InvalidAgeException e) {
            System.out.println("[ERROR CAUGHT!]" + e.getMessage());
        }
        System.out.println("[STATUS] Program execution continued safely after handling exception.");

        System.out.println("\n=== TASK 3: Populating Roster with 6 Students ===");
        roster.addStudent(new Student("Liam", 19, "BSCS"));
        roster.addStudent(new Student("Owen", 17, "BSCS"));
        roster.addStudent(new Student("Steph", 20, "BSIT"));
        roster.addStudent(new Student("Wendy", 16, "BSIT"));
        roster.addStudent(new Student("Janiyah", 22, "BSIT"));
        roster.addStudent(new Student("Mia", 18, "BSCS"));

        System.out.println("\n--- Full Student Roster ---");
        for (Student s : roster.getStudents()) {
            System.out.println("----------------------------------------");
            System.out.println("Name     : " + s.getName());
            System.out.println("Age      : " + s.getAge());
            System.out.println("Course   : " + s.getCourse());
            System.out.println("Standing : " + s.computeStanding());
        }
        System.out.println("----------------------------------------");

        roster.printAdultReport();
    }
}
