package org.example.workshop.workshop;

import jakarta.validation.Valid;
import org.example.workshop.error.WorkshopNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/workshops")
public class AdminWorkshopController {

    private final WorkshopService service;

    public AdminWorkshopController(WorkshopService service) {
        this.service = service;
    }

    @GetMapping
    public String showWorkshops(Model model) {

        model.addAttribute("workshops", service.findAllForAdmin());

        return "admin/workshops/list";
    }

    @GetMapping("/new")
    public String showCreateForm(Model model) {

        model.addAttribute("workshopForm",
                new WorkshopForm("", "", "", null, null, null));

        setCreateFormAttributes(model);

        return "admin/workshops/form";
    }

    @GetMapping("/{id}/edit")
    public String showEditForm(@PathVariable long id, Model model) {

        model.addAttribute("workshopForm",
                service.findWorkshopForm(id));

        setEditFormAttributes(model, id);

        return "admin/workshops/form";
    }

    @GetMapping("/{id}/registrations")
    public String showRegistrations(@PathVariable long id,
                                    Model model) {

        model.addAttribute("workshop",
                service.findAdminDetails(id));

        model.addAttribute("registrations",
                service.findRegistrations(id));

        return "admin/workshops/registrations";
    }

    @PostMapping
    public String createWorkshop(
            @Valid @ModelAttribute("workshopForm") WorkshopForm form,
            BindingResult errors,
            Model model,
            RedirectAttributes redirectAttributes) {

        setCreateFormAttributes(model);

        if (errors.hasErrors()) {
            return "admin/workshops/form";
        }

        try {

            service.createWorkshop(form);

        } catch (IllegalStateException e) {

            errors.rejectValue(
                    "startTime",
                    "startTime.invalid",
                    e.getMessage());

            return "admin/workshops/form";
        }

        redirectAttributes.addFlashAttribute(
                "success", "Workshop created successfully");

        return "redirect:/admin/workshops";
    }

    @PostMapping("/{id}")
    public String updateWorkshop(
            @PathVariable long id,
            @Valid @ModelAttribute("workshopForm") WorkshopForm form,
            BindingResult errors,
            Model model,
            RedirectAttributes redirectAttributes) {

        setEditFormAttributes(model, id);

        service.findAdminDetails(id);

        if (errors.hasErrors()) {
            return "admin/workshops/form";
        }

        try {

            service.updateWorkshop(id, form);

        } catch (IllegalStateException e) {

            errors.rejectValue(
                    "capacity",
                    "capacity.invalid",
                    e.getMessage());

            return "admin/workshops/form";
        }

        redirectAttributes.addFlashAttribute(
                "success", "Workshop updated successfully");

        return "redirect:/admin/workshops";
    }

    @PostMapping("/{id}/delete")
    public String deleteWorkshop(
            @PathVariable long id,
            RedirectAttributes redirectAttributes) {

        try {

            service.deleteWorkshop(id);

            redirectAttributes.addFlashAttribute(
                    "success", "Workshop deleted successfully");

        } catch (IllegalStateException e) {

            redirectAttributes.addFlashAttribute(
                    "error", e.getMessage());
        }

        return "redirect:/admin/workshops";
    }

    @PostMapping("{id}/registrations/{bookingId}/delete")
    public String deletePastBooking(@PathVariable Long id, @PathVariable Long bookingId, RedirectAttributes redirectAttributes) {
        try {
            service.deletePastBooking(bookingId);

            redirectAttributes.addFlashAttribute("success", "Booking deleted succefully");
        }
        catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/admin/workshops/" + id + "/registrations";
    }

    private void setCreateFormAttributes(Model model) {

        model.addAttribute("heading", "New Workshop");

        model.addAttribute("buttonText", "Create Workshop");

        model.addAttribute("formAction", "/admin/workshops");
    }

    private void setEditFormAttributes(Model model, long id) {

        model.addAttribute("heading", "Edit Workshop");

        model.addAttribute("buttonText", "Save Changes");

        model.addAttribute("formAction", "/admin/workshops/" + id);
    }

    @ExceptionHandler(WorkshopNotFoundException.class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String workshopNotFound() {

        return "error/404";
    }
}
