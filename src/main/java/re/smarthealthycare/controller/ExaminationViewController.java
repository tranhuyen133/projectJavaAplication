package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import re.smarthealthycare.model.dto.ExaminationRequest;
import re.smarthealthycare.model.entity.Appointment;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.ExaminationService;
import re.smarthealthycare.service.SessionUserService;

@Controller
@RequestMapping("/doctor/examinations")
@RequiredArgsConstructor
public class ExaminationViewController {

    private final ExaminationService examinationService;
    private final SessionUserService sessionUserService;

    @GetMapping
    public String pendingAppointments(HttpSession session, Model model) {
        User doctor = sessionUserService.getCurrentUser(session);

        model.addAttribute("appointments", examinationService.getPendingAppointmentsForDoctor(doctor));

        return "doctor/examinations/list";
    }

    @GetMapping("/{appointmentId}")
    public String examinationForm(
            @PathVariable Long appointmentId,
            HttpSession session,
            Model model
    ) {
        User doctor = sessionUserService.getCurrentUser(session);
        Appointment appointment = examinationService.getAppointmentForDoctor(appointmentId, doctor);

        model.addAttribute("appointment", appointment);
        model.addAttribute("medicines", examinationService.getActiveMedicines());
        model.addAttribute("examinationRequest", new ExaminationRequest());

        return "doctor/examinations/form";
    }

    @PostMapping("/{appointmentId}")
    public String completeExamination(
            @PathVariable Long appointmentId,
            HttpSession session,
            @Valid @ModelAttribute("examinationRequest") ExaminationRequest examinationRequest,
            BindingResult bindingResult,
            Model model
    ) {
        User doctor = sessionUserService.getCurrentUser(session);
        Appointment appointment = examinationService.getAppointmentForDoctor(appointmentId, doctor);

        model.addAttribute("appointment", appointment);
        model.addAttribute("medicines", examinationService.getActiveMedicines());

        if (bindingResult.hasErrors()) {
            return "doctor/examinations/form";
        }

        try {
            examinationService.completeExamination(appointmentId, doctor, examinationRequest);
            return "redirect:/doctor/examinations?completed=true";
        } catch (Exception e) {
            model.addAttribute("error", e.getMessage());
            return "doctor/examinations/form";
        }
    }
}