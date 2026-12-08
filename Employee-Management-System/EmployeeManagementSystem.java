package EmployeeManagementSystem;

import java.util.*;
import java.util.function.*;

public class EmployeeManagementSystem {

    public static void main(String[] args) {

        List<Employee> employees = new ArrayList<>();

        employees.add(new Employee(1, "Abhiraj", 55000));
        employees.add(new Employee(2, "Rahul", 35000));
        employees.add(new Employee(3, "Aman", 45000));
        employees.add(new Employee(4, "Priya", 60000));
        employees.add(new Employee(5, "Rohit", 30000));

        Predicate<Employee> highSalary =
                emp -> emp.getSalary() > 40000;

        System.out.println("Employees with salary greater than 40000:");

        employees.stream()
                .filter(highSalary)
                .forEach(emp -> emp.display());


        Function<Employee, String> uppercaseName =
                emp -> emp.getName().toUpperCase();

        System.out.println("\nEmployee names in uppercase:");

        employees.stream()
                .map(uppercaseName)
                .forEach(System.out::println);


        Consumer<Employee> displayEmployee =
                emp -> emp.display();

        System.out.println("\nAll Employee Details:");

        employees.forEach(displayEmployee);



        Supplier<String> defaultName =
                () -> "Unknown Employee";

        System.out.println("\nDefault Employee Name: "
                + defaultName.get());


        System.out.println("\nAll Employee Names:");

        employees.stream()
                .map(Employee::getName)
                .forEach(System.out::println);
    }
}