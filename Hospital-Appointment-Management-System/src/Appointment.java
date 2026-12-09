import java.time.LocalDate;
import java.time.LocalTime;

public record Appointment(
        int id,
        String patientName,
        String doctorName,
        LocalDate appointmentDate,
        LocalTime appointmentTime,
        int fee,
        String status
) {
    public Appointment cancel() {
        return new Appointment(id, patientName, doctorName, appointmentDate,
                appointmentTime, fee, "CANCELLED");
    }
}
