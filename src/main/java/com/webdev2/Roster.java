package com.webdev2;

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
        System.out.println("Students aged 18+: " + names);
        System.out.println("Count: " + names.size());
    }
}
