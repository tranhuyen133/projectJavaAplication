package re.smarthealthycare.controller;

import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import re.smarthealthycare.model.dto.AppointmentRequest;
import re.smarthealthycare.model.entity.User;
import re.smarthealthycare.service.AppointmentService;
import re.smarthealthycare.service.SessionUserService;

@Controller
@RequestMapping("/patient/appointments")
@RequiredArgsConstructor
public class AppointmentViewController {

    private final AppointmentService appointmentService;
    private final SessionUserService sessionUserService;

    @GetMapping
    public String myAppointments(HttpSession session, Model model) {

        User patient = sessionUserService.getCurrentUser(session);

        model.addAttribute(
                "appointments",
                appointmentService.getMyAppointments(patient)
        );

        return "patient/appointments/list";
    }

    @GetMapping("/create")
    public String createAppointmentPage(
            @RequestParam(required = false) Long specialtyId,
            Model model
    ) {

        AppointmentRequest request = new AppointmentRequest();
        request.setSpecialtyId(specialtyId);

        model.addAttribute("appointmentRequest", request);
        model.addAttribute("specialties", appointmentService.getAllSpecialties());
        model.addAttribute(
                "doctors",
                appointmentService.getDoctorsBySpecialty(specialtyId)
        );

        model.addAttribute("selectedSpecialtyId", specialtyId);

        return "patient/appointments/form";
    }

    @PostMapping("/create")
    public String createAppointment(
            HttpSession session,
            @Valid @ModelAttribute("appointmentRequest")
            AppointmentRequest appointmentRequest,
            BindingResult bindingResult,
            Model model
    ) {

        User patient = sessionUserService.getCurrentUser(session);

        model.addAttribute("specialties", appointmentService.getAllSpecialties());

        model.addAttribute(
                "doctors",
                appointmentService.getDoctorsBySpecialty(
                        appointmentRequest.getSpecialtyId()
                )
        );

        model.addAttribute(
                "selectedSpecialtyId",
                appointmentRequest.getSpecialtyId()
        );

        if (bindingResult.hasErrors()) {
            return "patient/appointments/form";
        }

        try {

            appointmentService.createAppointment(
                    patient,
                    appointmentRequest
            );

            return "redirect:/patient/appointments?created=true";

        } catch (Exception e) {

            model.addAttribute("error", e.getMessage());

            return "patient/appointments/form";
        }
    }

    @PostMapping("/{id}/cancel")
    public String cancelAppointment(
            @PathVariable Long id,
            HttpSession session,
            RedirectAttributes redirectAttributes
    ) {

        User patient = sessionUserService.getCurrentUser(session);

        try {

            appointmentService.cancelAppointment(patient, id);

            redirectAttributes.addFlashAttribute(
                    "success",
                    "Hủy lịch khám thành công."
            );

        } catch (Exception e) {

            redirectAttributes.addFlashAttribute(
                    "error",
                    e.getMessage()
            );
        }

        return "redirect:/patient/appointments";
    }
}