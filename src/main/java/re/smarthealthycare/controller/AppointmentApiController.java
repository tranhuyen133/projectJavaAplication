package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.AppointmentRequest;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.DoctorProfile;
import re.smarthealthycare.model.entity.Specialty;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.AppointmentService;
import re.smarthealthycare.service.SessionUserService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/patient/appointments")
@RequiredArgsConstructor
public class AppointmentApiController {

    private final AppointmentService appointmentService;
    private final SessionUserService sessionUserService;

    @GetMapping("/specialties")
    public List<Specialty> getSpecialties() {
        return appointmentService.getAllSpecialties();
    }

    @GetMapping("/doctors")
    public List<DoctorProfile> getDoctorsBySpecialty(@RequestParam Long specialtyId) {
        return appointmentService.getDoctorsBySpecialty(specialtyId);
    }

    @GetMapping("/booked-slots")
    public List<String> bookedSlots(
            @RequestParam Long doctorId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate appointmentDate
    ) {
        return appointmentService.getBookedSlots(doctorId, appointmentDate);
    }

    @GetMapping
    public List<Appointment> myAppointments(HttpSession session) {
        User patient = sessionUserService.getCurrentUser(session);
        return appointmentService.getMyAppointments(patient);
    }

    @PostMapping
    public Appointment createAppointment(
            HttpSession session,
            @Valid @RequestBody AppointmentRequest request
    ) {
        User patient = sessionUserService.getCurrentUser(session);
        return appointmentService.createAppointment(patient, request);
    }
}