package com.redcy;

import java.util.ArrayList;
import java.util.List;

public class Roster {
    private final List<Student> students = new ArrayList<>();

    public void addStudent(Student student) {
        students.add(student);
    }

    public List<Student> getStudents() {
        return students;
    }

    public void printAdultReport() {
        List<String> names = students.stream()
                .filter(s -> s.getAge() >= 18)
                .map(Student::getName)
                .toList();
        System.out.println("\n==================================================");
        System.out.println("  TASK 5: Stream-Based Roster Report (Age >= 18)");
        System.out.println("==================================================");
        System.out.println("[QUALIFYING NAMES]  " + String.join(", ", names));
        System.out.println("[TOTAL COUNT]       " + names.size());
    }
}
