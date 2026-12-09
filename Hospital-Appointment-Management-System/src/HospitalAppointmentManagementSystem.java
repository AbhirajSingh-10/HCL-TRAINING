import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.concurrent.Callable;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;
import java.util.stream.Collectors;

public class HospitalAppointmentManagementSystem {
    private static final List<Doctor> DOCTORS = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );

    private static final Map<Integer, Patient> PATIENTS = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Priya"),
            203, new Patient(203, "Amit"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Vikram")
    );

    private final List<Appointment> appointments = new ArrayList<>();
    private final Scanner scanner = new Scanner(System.in);
    private int nextAppointmentId = 5001;

    public static void main(String[] args) {
        new HospitalAppointmentManagementSystem().run();
    }

    public void run() {
        boolean running = true;
        while (running) {
            printMenu();
            String choiceText = scanner.nextLine().strip();
            int choice;
            try {
                choice = Integer.parseInt(choiceText);
            } catch (NumberFormatException exception) {
                System.out.println("Invalid choice. Please enter a number.");
                continue;
            }

            running = switch (choice) {
                case 1 -> { displayAllDoctors(); yield true; }
                case 2 -> { searchDoctorsBySpecialization(); yield true; }
                case 3 -> { searchPatientById(); yield true; }
                case 4 -> { bookAppointment(); yield true; }
                case 5 -> { displayAllAppointments(); yield true; }
                case 6 -> { searchAppointmentById(); yield true; }
                case 7 -> { cancelAppointment(); yield true; }
                case 8 -> { displayTodaysAppointments(); yield true; }
                case 9 -> { System.out.println(generateHospitalReport()); yield true; }
                case 10 -> { generateAsyncReport(); yield true; }
                case 11 -> { System.out.println("Thank you for using the system."); yield false; }
                case 12 -> { displayDoctorsAboveFee(600); yield true; }
                case 13 -> { sortDoctorsByFee(); yield true; }
                default -> { System.out.println("Invalid choice."); yield true; }
            };
        }
    }

    private void printMenu() {
        System.out.print("""

                =====================================
                HOSPITAL APPOINTMENT MANAGEMENT
                =====================================
                1. Display All Doctors
                2. Search Doctor By Specialization
                3. Search Patient By ID
                4. Book Appointment
                5. Display All Appointments
                6. Search Appointment By ID
                7. Cancel Appointment
                8. Display Today's Appointments
                9. Generate Hospital Report
                10. Generate Async Report
                11. Exit
                12. Filter Doctors With Fee Above Rs.600
                13. Sort Doctors By Fee

                Enter Your Choice:
                """);
    }

    public void displayAllDoctors() {
        DOCTORS.forEach(this::printDoctor);
    }

    public void searchDoctorsBySpecialization() {
        System.out.print("Enter Specialization: ");
        String specialization = scanner.nextLine().strip();
        Predicate<Doctor> matches = doctor -> doctor.specialization()
                .equalsIgnoreCase(specialization);
        List<Doctor> result = DOCTORS.stream().filter(matches).toList();
        if (result.isEmpty()) {
            System.out.println("No doctors found.");
        } else {
            result.forEach(this::printDoctor);
        }
    }

    public Optional<Patient> findPatient(int patientId) {
        return Optional.ofNullable(PATIENTS.get(patientId));
    }

    public void searchPatientById() {
        System.out.print("Enter Patient ID: ");
        readInt().ifPresentOrElse(
                id -> findPatient(id).ifPresentOrElse(
                        patient -> System.out.println(
                                "Patient ID: " + patient.id() + ", Patient Name: " + patient.name()),
                        () -> System.out.println("Patient not found.")
                ),
                () -> System.out.println("Invalid Patient ID.")
        );
    }

    public void displayDoctorsAboveFee(int minimumFee) {
        Predicate<Doctor> highFee = doctor -> doctor.fee() > minimumFee;
        DOCTORS.stream().filter(highFee).forEach(this::printDoctor);
    }

    public void sortDoctorsByFee() {
        DOCTORS.stream()
                .sorted(Comparator.comparingInt(Doctor::fee))
                .forEach(this::printDoctor);
    }

    public void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        System.out.print("Enter Patient ID: ");
        Optional<Integer> patientId = readInt();
        System.out.print("Enter Doctor ID: ");
        Optional<Integer> doctorId = readInt();

        Optional<Patient> patient = patientId.flatMap(this::findPatient);
        Optional<Doctor> doctor = doctorId.flatMap(this::findDoctor);
        if (patient.isEmpty()) {
            System.out.println("Invalid patient ID.");
            return;
        }
        if (doctor.isEmpty()) {
            System.out.println("Invalid doctor ID.");
            return;
        }

        System.out.print("Enter Date (yyyy-MM-dd): ");
        LocalDate date = readDate();
        if (date == null) {
            return;
        }
        System.out.print("Enter Time (HH:mm): ");
        LocalTime time = readTime();
        if (time == null) {
            return;
        }

        boolean duplicate = appointments.stream().anyMatch(existing ->
                existing.status().equals("BOOKED")
                        && existing.doctorName().equals(doctor.get().name())
                        && existing.appointmentDate().equals(date)
                        && existing.appointmentTime().equals(time));
        if (duplicate) {
            System.out.println("This doctor already has a booking at that date and time.");
            return;
        }

        Appointment appointment = new Appointment(
                nextAppointmentId++, patient.get().name(), doctor.get().name(),
                date, time, doctor.get().fee(), "BOOKED");
        appointments.add(appointment);
        printConfirmation(appointment);
        System.out.println("Appointment booked successfully!");
    }

    public Optional<Doctor> findDoctor(int doctorId) {
        return DOCTORS.stream()
                .filter(doctor -> doctor.id() == doctorId)
                .findFirst();
    }

    public void displayAllAppointments() {
        if (appointments.isEmpty()) {
            System.out.println("No appointments found.");
            return;
        }
        appointments.forEach(this::printAppointment);
    }

    public void searchAppointmentById() {
        System.out.print("Enter Appointment ID: ");
        readInt().ifPresentOrElse(
                id -> appointments.stream()
                        .filter(appointment -> appointment.id() == id)
                        .findFirst()
                        .ifPresentOrElse(this::printAppointment,
                                () -> System.out.println("Appointment not found.")),
                () -> System.out.println("Invalid Appointment ID.")
        );
    }

    public void cancelAppointment() {
        System.out.print("Enter Appointment ID: ");
        readInt().ifPresentOrElse(id -> {
            for (int i = 0; i < appointments.size(); i++) {
                Appointment appointment = appointments.get(i);
                if (appointment.id() == id) {
                    if ("CANCELLED".equals(appointment.status())) {
                        System.out.println("Appointment is already cancelled.");
                        return;
                    }
                    appointments.set(i, appointment.cancel());
                    System.out.println("Appointment cancelled successfully.");
                    return;
                }
            }
            System.out.println("Appointment not found.");
        }, () -> System.out.println("Invalid Appointment ID."));
    }

    public void displayTodaysAppointments() {
        LocalDate today = LocalDate.now();
        List<Appointment> todayAppointments = appointments.stream()
                .filter(appointment -> appointment.appointmentDate().equals(today)
                        && "BOOKED".equals(appointment.status()))
                .toList();
        if (todayAppointments.isEmpty()) {
            System.out.println("No appointments scheduled for today.");
        } else {
            todayAppointments.forEach(this::printAppointment);
        }
    }

    public String generateHospitalReport() {
        long total = appointments.size();
        long booked = appointments.stream()
                .filter(appointment -> "BOOKED".equals(appointment.status())).count();
        long cancelled = appointments.stream()
                .filter(appointment -> "CANCELLED".equals(appointment.status())).count();
        int revenue = appointments.stream()
                .filter(appointment -> "BOOKED".equals(appointment.status()))
                .mapToInt(Appointment::fee).sum();

        Map<String, Long> doctorAppointments = appointments.stream()
                .collect(Collectors.groupingBy(
                        Appointment::doctorName, LinkedHashMap::new, Collectors.counting()));

        String doctorRows = doctorAppointments.entrySet().stream()
                .sorted(Map.Entry.<String, Long>comparingByValue().reversed())
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .collect(Collectors.joining("\n"));
        String highestAppointments = doctorAppointments.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(entry -> entry.getKey() + " : " + entry.getValue())
                .orElse("No appointments");

        return """
                \n========== HOSPITAL REPORT ==========
                Total Appointments : %d
                Booked Appointments : %d
                Cancelled : %d

                Total Revenue : Rs.%d

                Doctor Wise Appointments:
                %s
                Doctor with Highest Appointments : %s
                Report Generated Successfully!
                """.formatted(total, booked, cancelled, revenue,
                doctorRows.isBlank() ? "No appointments" : doctorRows,
                highestAppointments);
    }

    public void generateAsyncReport() {
        ExecutorService executor = Executors.newFixedThreadPool(2);
        try {
            Callable<AppointmentStatistics> statisticsTask =
                    () -> new AppointmentStatistics(appointments.size());
            Callable<Revenue> revenueTask = () -> new Revenue(appointments.stream()
                    .filter(appointment -> "BOOKED".equals(appointment.status()))
                    .mapToInt(Appointment::fee).sum());

            Future<AppointmentStatistics> statisticsFuture =
                    executor.submit(statisticsTask);
            Future<Revenue> revenueFuture = executor.submit(revenueTask);

            CompletableFuture<ReportData> statistics =
                    CompletableFuture.supplyAsync(
                            () -> {
                                try {
                                    return statisticsFuture.get();
                                } catch (InterruptedException exception) {
                                    Thread.currentThread().interrupt();
                                    throw new RuntimeException(exception);
                                } catch (ExecutionException exception) {
                                    throw new RuntimeException(exception);
                                }
                            });
            CompletableFuture<ReportData> revenue =
                    CompletableFuture.supplyAsync(() -> {
                        try {
                            return revenueFuture.get();
                        } catch (InterruptedException exception) {
                            Thread.currentThread().interrupt();
                            throw new RuntimeException(exception);
                        } catch (ExecutionException exception) {
                            throw new RuntimeException(exception);
                        }
                    });

            CompletableFuture.allOf(statistics, revenue).thenAccept(ignored ->
                    System.out.println("""
                            \n========== ASYNC REPORT ==========
                            """ +
                            "Total Appointments : " + statistics.join().value() + "\n" +
                            "Total Revenue : Rs." + revenue.join().value() + "\n" +
                            "Report generated asynchronously!")).join();
        } finally {
            executor.shutdown();
        }
    }

    private Optional<Integer> readInt() {
        String input = scanner.nextLine().strip();
        if (input.isBlank()) {
            return Optional.empty();
        }
        try {
            return Optional.of(Integer.parseInt(input));
        } catch (NumberFormatException exception) {
            return Optional.empty();
        }
    }

    private LocalDate readDate() {
        try {
            return LocalDate.parse(scanner.nextLine().strip());
        } catch (Exception exception) {
            System.out.println("Invalid date format. Use yyyy-MM-dd.");
            return null;
        }
    }

    private LocalTime readTime() {
        try {
            return LocalTime.parse(scanner.nextLine().strip());
        } catch (Exception exception) {
            System.out.println("Invalid time format. Use HH:mm.");
            return null;
        }
    }

    private void printDoctor(Doctor doctor) {
        System.out.println(doctor.id() + " " + doctor.name()
                + " " + doctor.specialization() + " Rs." + doctor.fee());
    }

    private void printConfirmation(Appointment appointment) {
        DateTimeFormatter dateFormat = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        DateTimeFormatter timeFormat = DateTimeFormatter.ofPattern("hh:mm a");
        System.out.println("""
                
                ==========
                CONFIRMATION
                ==========
                """);
        System.out.println("Appointment ID : " + appointment.id());
        System.out.println("Patient Name : " + appointment.patientName());
        System.out.println("Doctor Name : " + appointment.doctorName());
        System.out.println("Appointment : " + appointment.appointmentDate().format(dateFormat));
        System.out.println("Time : " + appointment.appointmentTime().format(timeFormat));
        System.out.println("Consultation Fee: Rs." + appointment.fee());
        System.out.println("Status : " + appointment.status());
    }

    private void printAppointment(Appointment appointment) {
        System.out.println("Appointment ID: " + appointment.id()
                + ", Patient: " + appointment.patientName()
                + ", Doctor: " + appointment.doctorName()
                + ", Date: " + appointment.appointmentDate()
                + ", Time: " + appointment.appointmentTime()
                + ", Fee: Rs." + appointment.fee()
                + ", Status: " + appointment.status());
    }
}
