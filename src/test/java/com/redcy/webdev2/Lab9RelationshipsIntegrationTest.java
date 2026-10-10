package com.redcy.webdev2;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.hibernate.LazyInitializationException;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.support.TransactionTemplate;

import com.redcy.webdev2.model.Appointment;
import com.redcy.webdev2.model.Course;
import com.redcy.webdev2.model.Department;
import com.redcy.webdev2.model.Employee;
import com.redcy.webdev2.model.Enrollment;
import com.redcy.webdev2.model.Owner;
import com.redcy.webdev2.model.Pet;
import com.redcy.webdev2.model.Student;
import com.redcy.webdev2.model.Treatment;
import com.redcy.webdev2.model.User;
import com.redcy.webdev2.model.UserProfile;
import com.redcy.webdev2.model.Veterinarian;
import com.redcy.webdev2.repository.AppointmentRepository;
import com.redcy.webdev2.repository.CourseRepository;
import com.redcy.webdev2.repository.DepartmentRepository;
import com.redcy.webdev2.repository.EmployeeRepository;
import com.redcy.webdev2.repository.EnrollmentRepository;
import com.redcy.webdev2.repository.OwnerRepository;
import com.redcy.webdev2.repository.StudentRepository;
import com.redcy.webdev2.repository.TreatmentRepository;
import com.redcy.webdev2.repository.UserRepository;
import com.redcy.webdev2.repository.VeterinarianRepository;
import com.redcy.webdev2.service.EmployeeQueryService;

import jakarta.persistence.EntityManagerFactory;

@SpringBootTest
class Lab9RelationshipsIntegrationTest {

    @Autowired private UserRepository userRepository;
    @Autowired private DepartmentRepository departmentRepository;
    @Autowired private EmployeeRepository employeeRepository;
    @Autowired private StudentRepository studentRepository;
    @Autowired private CourseRepository courseRepository;
    @Autowired private EnrollmentRepository enrollmentRepository;
    @Autowired private EmployeeQueryService employeeQueryService;
    @Autowired private OwnerRepository ownerRepository;
    @Autowired private VeterinarianRepository veterinarianRepository;
    @Autowired private TreatmentRepository treatmentRepository;
    @Autowired private AppointmentRepository appointmentRepository;
    @Autowired private EntityManagerFactory entityManagerFactory;
    @Autowired private TransactionTemplate transactionTemplate;

    @Test
    void task1_oneToOneAndOneToManySaveAndReadBack() {
        User user = new User("profile_owner", "owner@example.com", LocalDateTime.now());
        user.setProfile(new UserProfile("Backend developer", "0917-555-0101"));
        User savedUser = userRepository.save(user);
        assertThat(savedUser.getId()).isNotNull();
        assertThat(savedUser.getProfile().getId()).isNotNull();

        Department engineering = new Department("Engineering");
        engineering.addEmployee(new Employee("Alice Reyes", "Java Developer"));
        engineering.addEmployee(new Employee("Marco Santos", "QA Engineer"));
        Department savedDept = departmentRepository.save(engineering);

        List<Employee> employees = employeeRepository.findAll();
        assertThat(savedDept.getId()).isNotNull();
        assertThat(employees).extracting(Employee::getFullName)
                .contains("Alice Reyes", "Marco Santos");

        System.out.println("[LAB9_TASK1] Saved User id=" + savedUser.getId()
                + " profileId=" + savedUser.getProfile().getId()
                + " | Saved Department id=" + savedDept.getId()
                + " employeesInDb=" + employees.size());
    }

    @Test
    void task2_enrollmentAssociationEntityAndDuplicateRejection() {
        Student student = studentRepository.save(new Student("Liam Cruz"));
        Course course = courseRepository.save(new Course("WEBDEV2", "Java Backend Development"));

        Enrollment first = enrollmentRepository.saveAndFlush(
                new Enrollment(student, course, LocalDate.of(2026, 8, 20), "1.25"));
        assertThat(first.getId()).isNotNull();
        System.out.println("[LAB9_TASK2_OK] Enrolled id=" + first.getId()
                + " student=" + student.getName() + " course=" + course.getCode()
                + " grade=" + first.getGrade() + " date=" + first.getEnrollmentDate());

        Enrollment duplicate = new Enrollment(student, course, LocalDate.of(2026, 8, 21), "1.50");
        assertThatThrownBy(() -> enrollmentRepository.saveAndFlush(duplicate))
                .isInstanceOf(DataIntegrityViolationException.class)
                .satisfies(ex -> System.out.println("[LAB9_TASK2_DUP] Rejected duplicate: "
                        + ((DataIntegrityViolationException) ex).getMostSpecificCause().getMessage()));
    }

    @Test
    void task3_fetchStrategiesLazyExceptionVsTransactionalVsJoinFetch() {
        Department dept = new Department("Platform");
        Employee emp = new Employee("Carla Mendoza", "Systems Architect");
        dept.addEmployee(emp);
        Department saved = departmentRepository.save(dept);
        Long empId = saved.getEmployees().get(0).getId();

        Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();

        // 1. Reproduce LazyInitializationException outside transaction
        stats.clear();
        Employee detached = employeeQueryService.findEmployeeDetached(empId);
        long lazyFailQueries = stats.getPrepareStatementCount();
        assertThatThrownBy(() -> detached.getDepartment().getName())
                .isInstanceOf(LazyInitializationException.class)
                .satisfies(ex -> System.out.println("[LAB9_TASK3_LAZY_EX] queries=" + lazyFailQueries
                        + " exception=" + ex.getClass().getName() + ": " + ex.getMessage()));

        // 2. Fix A: @Transactional read
        stats.clear();
        String deptNameTx = employeeQueryService.getDepartmentNameTransactional(empId);
        long txQueries = stats.getPrepareStatementCount();
        assertThat(deptNameTx).isEqualTo("Platform");
        System.out.println("[LAB9_TASK3_TX] dept=" + deptNameTx + " queries=" + txQueries);

        // 3. Fix B1: JOIN FETCH query
        stats.clear();
        Employee fetchedJoin = employeeQueryService.findEmployeeWithDepartmentJoinFetch(empId);
        long joinFetchQueries = stats.getPrepareStatementCount();
        assertThat(fetchedJoin.getDepartment().getName()).isEqualTo("Platform");
        System.out.println("[LAB9_TASK3_JOIN_FETCH] dept=" + fetchedJoin.getDepartment().getName()
                + " queries=" + joinFetchQueries);

        // 4. Fix B2: @EntityGraph query
        stats.clear();
        Employee fetchedGraph = employeeQueryService.findEmployeeWithDepartmentEntityGraph(empId);
        long graphQueries = stats.getPrepareStatementCount();
        assertThat(fetchedGraph.getDepartment().getName()).isEqualTo("Platform");
        System.out.println("[LAB9_TASK3_ENTITY_GRAPH] dept=" + fetchedGraph.getDepartment().getName()
                + " queries=" + graphQueries);

        assertThat(joinFetchQueries).isEqualTo(1L);
        assertThat(graphQueries).isEqualTo(1L);
        assertThat(txQueries).isEqualTo(2L);
    }

    @Test
    void task4_safeOrphanRemovalAndSharedCourseSurvival() {
        // Part A: Safe composition — Department -> Employees (PERSIST/MERGE + orphanRemoval = true)
        Department ops = new Department("Operations");
        Employee e1 = new Employee("Danilo Lim", "Coordinator");
        Employee e2 = new Employee("Ella Tan", "Analyst");
        ops.addEmployee(e1);
        ops.addEmployee(e2);
        Long deptId = departmentRepository.saveAndFlush(ops).getId();

        long empCountBefore = employeeRepository.findAll().stream()
                .filter(e -> e.getFullName().equals("Danilo Lim") || e.getFullName().equals("Ella Tan"))
                .count();
        assertThat(empCountBefore).isEqualTo(2);

        transactionTemplate.executeWithoutResult(status -> {
            Department managedDept = departmentRepository.findById(deptId).orElseThrow();
            Employee toRemove = managedDept.getEmployees().stream()
                    .filter(e -> e.getFullName().equals("Danilo Lim"))
                    .findFirst().orElseThrow();
            managedDept.removeEmployee(toRemove);
            departmentRepository.saveAndFlush(managedDept);
        });

        long empCountAfter = employeeRepository.findAll().stream()
                .filter(e -> e.getFullName().equals("Danilo Lim") || e.getFullName().equals("Ella Tan"))
                .count();
        assertThat(empCountAfter).isEqualTo(1);
        System.out.println("[LAB9_TASK4_ORPHAN] opsEmployeesBefore=" + empCountBefore
                + " opsEmployeesAfter=" + empCountAfter + " (Danilo Lim deleted via orphanRemoval)");

        // Part B: Shared reference — deleting one Student must NOT delete shared Course
        Course sharedCourse = courseRepository.saveAndFlush(new Course("CS301", "Database Systems"));
        Student s1 = studentRepository.saveAndFlush(new Student("Owen Rivera"));
        Student s2 = studentRepository.saveAndFlush(new Student("Wendy Cruz"));
        enrollmentRepository.saveAndFlush(new Enrollment(s1, sharedCourse, LocalDate.of(2026, 9, 1), "1.50"));
        enrollmentRepository.saveAndFlush(new Enrollment(s2, sharedCourse, LocalDate.of(2026, 9, 1), "1.25"));

        studentRepository.deleteById(s1.getId());
        studentRepository.flush();

        boolean student1Exists = studentRepository.existsById(s1.getId());
        boolean sharedCourseSurvives = courseRepository.existsById(sharedCourse.getId());
        boolean student2Exists = studentRepository.existsById(s2.getId());
        assertThat(student1Exists).isFalse();
        assertThat(sharedCourseSurvives).isTrue();
        assertThat(student2Exists).isTrue();
        System.out.println("[LAB9_TASK4_SHARED] student1Exists=" + student1Exists
                + " sharedCourseSurvives=" + sharedCourseSurvives
                + " student2Exists=" + student2Exists);
    }

    @Test
    void task5_capstoneMilestone2SmokeTest() {
        Owner owner = new Owner("Sofia Navarro", "0918-555-0244", "sofia.navarro@example.com");
        Pet pet = new Pet("MC-2026-CAP-01", "Kobe", "Dog", "Shiba Inu");
        owner.addPet(pet);
        Owner savedOwner = ownerRepository.saveAndFlush(owner);
        Pet savedPet = savedOwner.getPets().get(0);

        Veterinarian vet = veterinarianRepository.saveAndFlush(
                new Veterinarian("Dr. Miguel Bautista", "PRC-VET-88412", "Small Animal Medicine"));

        Treatment rabies = treatmentRepository.saveAndFlush(
                new Treatment("VAC-RAB", "Anti-Rabies Vaccination", new BigDecimal("650.00")));
        Treatment checkup = treatmentRepository.saveAndFlush(
                new Treatment("CHK-GEN", "General Wellness Checkup", new BigDecimal("500.00")));

        Appointment appt = new Appointment(
                LocalDateTime.of(2026, 10, 15, 10, 30),
                "Annual vaccination and physical exam",
                "SCHEDULED",
                savedPet,
                vet
        );
        appt.addTreatment(rabies);
        appt.addTreatment(checkup);
        Appointment savedAppt = appointmentRepository.saveAndFlush(appt);

        Appointment loaded = appointmentRepository.findByIdWithDetails(savedAppt.getId()).orElseThrow();
        assertThat(loaded.getPet().getName()).isEqualTo("Kobe");
        assertThat(loaded.getPet().getOwner().getFullName()).isEqualTo("Sofia Navarro");
        assertThat(loaded.getVeterinarian().getLicenseNumber()).isEqualTo("PRC-VET-88412");
        assertThat(loaded.getTreatments()).extracting(Treatment::getCode)
                .containsExactlyInAnyOrder("VAC-RAB", "CHK-GEN");

        System.out.println("[LAB9_TASK5_CAPSTONE] Appointment id=" + loaded.getId()
                + " owner=" + loaded.getPet().getOwner().getFullName()
                + " pet=" + loaded.getPet().getName()
                + " vet=" + loaded.getVeterinarian().getFullName()
                + " treatments=" + loaded.getTreatments().stream().map(Treatment::getCode).toList());
    }
}
