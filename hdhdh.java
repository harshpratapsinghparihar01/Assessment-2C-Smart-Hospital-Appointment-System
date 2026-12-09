
import java.time.*;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.*;
import java.util.function.*;
import java.util.stream.Collectors;

public class hdhdh {
    record Doctor(int id, String name, String specialization, int fee) {}
    record Patient(int id, String name) {}
    enum Status {BOOKED, CANCELLED}
    record Appointment(int id,Patient patient,Doctor doctor,LocalDate date,LocalTime time,int fee,Status status){

    }
    sealed interface ReportPart permits StatisticsPart, RevenuePart {}
    record StatisticsPart(long total, long booked, long cancelled) implements ReportPart {}
    record RevenuePart(long revenue)implements ReportPart {}
    static final List<Doctor> doctors = List.of(
            new Doctor(101, "Dr. Amit", "Cardiologist", 800),
            new Doctor(102, "Dr. Priya", "Dermatologist", 600),
            new Doctor(103, "Dr. Rahul", "Neurologist", 1000),
            new Doctor(104, "Dr. Neha", "Dentist", 500),
            new Doctor(105, "Dr. Karan", "Orthopedic", 700)
    );
    static final Map<Integer, Patient> patients = Map.of(
            201, new Patient(201, "Rahul"),
            202, new Patient(202, "Priya"),
            203, new Patient(203, "Amit"),
            204, new Patient(204, "Sneha"),
            205, new Patient(205, "Karan")
    );
    static final List<Appointment> appointments =new ArrayList<>();
    static int nextAppointmentId = 5001;
    static final Scanner sc = new Scanner(System.in);
    static final DateTimeFormatter DATE_FORMAT =DateTimeFormatter.ofPattern("dd-MM-yyyy");
    static final DateTimeFormatter TIME_FORMAT =DateTimeFormatter.ofPattern("hh:mm a");
    public static void main(String[] args) {
        Supplier<String> heading =() -> "HOSPITAL APPOINTMENT MANAGEMENT SYSTEM";
        System.out.println("\n==================================");
        System.out.println(heading.get());
        System.out.println("==================================");
        boolean running = true;
        while (running) {
            System.out.println("""
                    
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
                    """);
            System.out.print("Enter Your Choice: ");
            try {
                int choice = Integer.parseInt(sc.nextLine().strip());
                switch (choice) {
                    case 1 -> displayDoctors();
                    case 2 -> searchDoctor();
                    case 3 -> searchPatient();
                    case 4 -> bookAppointment();
                    case 5 -> displayAppointments();
                    case 6 -> searchAppointment();
                    case 7 -> cancelAppointment();
                    case 8 -> todaysAppointments();
                    case 9 -> generateReport();
                    case 10 -> generateAsyncReport();
                    case 11 -> {
                        running = false;
                        System.out.println("Thank you!");
                    }
                    default -> System.out.println("Invalid choice!");
                }
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (DateTimeException e) {
                System.out.println("Invalid date or time.");
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        sc.close();
    }
    static void displayDoctors() {
        System.out.println("\n========== DOCTOR LIST ==========");
        Consumer<Doctor> printDoctor = d -> System.out.printf("%d | %-12s | %-15s | Rs.%d%n",d.id(), d.name(), d.specialization(), d.fee());
        doctors.forEach(printDoctor);
        System.out.println("\nDoctors sorted by consultation fee:");
        doctors.stream().sorted(Comparator.comparingInt(Doctor::fee)).forEach(printDoctor);
        System.out.println("\nDoctors with fees above Rs.600:");
        doctors.stream().filter(d -> d.fee() > 600).forEach(System.out::println);
    }
    static void searchDoctor() {
        System.out.print("Enter specialization: ");
        String specialization = sc.nextLine().strip();
        Predicate<Doctor> filter = d ->d.specialization().equalsIgnoreCase(specialization);
        var result = doctors.stream().filter(filter).toList();
        result.forEach(System.out::println);
        if (result.isEmpty())
            System.out.println("No doctor found.");
    }
    static void searchPatient() {
        System.out.print("Enter Patient ID: ");
        int id = Integer.parseInt(sc.nextLine().strip());
        Optional<Patient> patient =Optional.ofNullable(patients.get(id));
        patient.ifPresentOrElse(System.out::println,() -> System.out.println("Patient not found."));
    }
    static void filterDoctorsByFee() {
        doctors.stream().filter(d -> d.fee() > 600).forEach(System.out::println);
    }
    static void bookAppointment() {
        System.out.println("\n========== BOOK APPOINTMENT ==========");
        System.out.print("Enter Patient ID: ");
        int patientId = Integer.parseInt(sc.nextLine().strip());
        System.out.print("Enter Doctor ID: ");
        int doctorId = Integer.parseInt(sc.nextLine().strip());
        Optional<Patient> patient =Optional.ofNullable(patients.get(patientId));
        Optional<Doctor> doctor = doctors.stream().filter(d -> d.id() == doctorId).findFirst();
        if (patient.isEmpty() || doctor.isEmpty()) {
            System.out.println("Invalid Patient ID or Doctor ID.");
            return;
        }
        System.out.print("Enter Date (yyyy-MM-dd): ");
        LocalDate date = LocalDate.parse(sc.nextLine().strip());
        System.out.print("Enter Time (HH:mm): ");
        LocalTime time = LocalTime.parse(sc.nextLine().strip());
        if (date.isBefore(LocalDate.now())) {
            System.out.println("Cannot book an appointment in the past.");
            return;
        }
        boolean duplicate = appointments.stream().anyMatch(a ->a.doctor().id() == doctorId && a.date().equals(date) && a.time().equals(time) && a.status() == Status.BOOKED);
        if (duplicate) {
            System.out.println("This time slot is already booked!");
            return;
        }
        Function<Doctor, Integer> calculateFee = Doctor::fee;
        int fee = calculateFee.apply(doctor.get());
        Appointment appointment = new Appointment(nextAppointmentId++,patient.get(),doctor.get(),date,time,fee,Status.BOOKED );
        appointments.add(appointment);
        System.out.println("\n========== CONFIRMATION ==========");
        printAppointment(appointment);
        System.out.println("Appointment booked successfully!");
    }
    static String getStatusLabel(Status status) {
        return switch (status) {
            case BOOKED -> "BOOKED";
            case CANCELLED -> "CANCELLED";
        };
    }
    static void printAppointment(Appointment a) {
        System.out.println("Appointment ID:" + a.id());
        System.out.println("Patient Name:" + a.patient().name());
        System.out.println("Doctor Name:" + a.doctor().name());
        System.out.println("Appointment:" + a.date().format(DATE_FORMAT));
        System.out.println("Time:" + a.time().format(TIME_FORMAT));
        System.out.println("Consultation Fee:Rs." + a.fee());
        Object status = a.status();
        if (status instanceof Status s) {
            System.out.println("Status         : " + s);
        }
        getStatusLabel(a.status());
    }
    static void displayAppointments() {
        System.out.println("\n========== ALL APPOINTMENTS ==========");
        if (appointments.isEmpty()) {
            System.out.println("No appointments available.");
            return;
        }
        appointments.forEach(hdhdh::printAppointment);
    }
    static void searchAppointment() {
        System.out.print("Enter Appointment ID: ");
        int id = Integer.parseInt(sc.nextLine().strip());
        Optional<Appointment> result = appointments.stream().filter(a -> a.id() == id).findFirst();
        result.ifPresentOrElse(hdhdh::printAppointment,1 () -> System.out.println("Appointment not found."));
    }
    static void cancelAppointment() {
        System.out.print("Enter Appointment ID: ");
        int id = Integer.parseInt(sc.nextLine().strip());
        for (int i = 0; i < appointments.size(); i++) {
            Appointment a = appointments.get(i);
            if (a.id() == id) {
                if (a.status() == Status.CANCELLED) {
                    System.out.println("Already cancelled.");
                    return;
                }
                Appointment cancelled = new Appointment(a.id(),a.patient(),a.doctor(),a.date(),a.time(),a.fee(),Status.CANCELLED);
                appointments.set(i, cancelled);
                System.out.println("Appointment cancelled successfully!");
                return;
            }
        }
        System.out.println("Appointment not found.");
    }
    static void todaysAppointments() {
        LocalDate today = LocalDate.now();
        var result = appointments.stream().filter(a -> a.date().equals(today)).toList();
        System.out.println("\nToday's Appointments:");
        if (result.isEmpty()) {
            System.out.println("No appointments scheduled today.");
            return;
        }
        result.forEach(hdhdh::printAppointment);
    }
    static StatisticsPart calculateStatistics() {
        long total = appointments.size();
        long booked = appointments.stream().filter(a -> a.status() == Status.BOOKED).count();
        long cancelled = appointments.stream().filter(a -> a.status() == Status.CANCELLED).count();
        return new StatisticsPart(total, booked, cancelled);
    }
    static long calculateRevenue() {
        return appointments.stream().filter(a -> a.status() == Status.BOOKED).mapToLong(Appointment::fee).sum();
    }
    static void generateReport() {
        System.out.println("\n========== HOSPITAL REPORT ==========");
        StatisticsPart stats = calculateStatistics();
        System.out.println("Total Appointments  : " + stats.total());
        System.out.println("Booked Appointments : " + stats.booked());
        System.out.println("Cancelled           : " + stats.cancelled());
        System.out.println("Total Revenue       : Rs." + calculateRevenue());
        System.out.println("\nDoctor Wise Appointments:");
        Map<String, Long> doctorWise = appointments.stream().filter(a -> a.status() == Status.BOOKED).collect(Collectors.groupingBy(a -> a.doctor().name(),Collectors.counting()));
        doctorWise.forEach((name, count) ->System.out.println(name + " : " + count));
        Optional<Map.Entry<String, Long>> highest = doctorWise.entrySet().stream().max(Map.Entry.comparingByValue());
        highest.ifPresentOrElse(entry -> System.out.println("\nMost Appointments: " + entry.getKey() + " (" + entry.getValue() + ")"),() -> System.out.println("\nNo booked appointments yet."));
        System.out.println("\nReport Generated Successfully!");
    }
    static void generateAsyncReport() throws Exception {
        System.out.println("\nGenerating asynchronous report...");
        ExecutorService executor =Executors.newFixedThreadPool(2);
        try {
            CompletableFuture<ReportPart> statisticsTask =CompletableFuture.supplyAsync(() -> calculateStatistics(), executor);
            CompletableFuture<ReportPart> revenueTask =CompletableFuture.supplyAsync(() -> new RevenuePart(calculateRevenue()), executor);
            CompletableFuture<Void> report =statisticsTask.thenCombine(revenueTask,(stats, revenue) -> {System.out.println("\n========== ASYNC REPORT ==========");
                                        if (stats instanceof StatisticsPart s) {
                                            System.out.println("Total Appointments : " + s.total());
                                            System.out.println("Booked             : " + s.booked());
                                            System.out.println("Cancelled          : " + s.cancelled());
                                        }
                                        if (revenue instanceof RevenuePart r) {
                                            System.out.println("Total Revenue      : Rs." + r.revenue());
                                        }
                                        return "Report completed!";
                                    }
                            ).thenApply(message -> message.toUpperCase()).thenAccept(System.out::println);
            Callable<Long> countTask =() -> appointments.stream().filter(a -> a.status() == Status.BOOKED).count();
            Future<Long> future = executor.submit(countTask);
            report.join();
            System.out.println("Callable/Future booked count: " + future.get());
        } finally {
            executor.shutdown();
        }
    }
}
