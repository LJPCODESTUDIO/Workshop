package org.example.workshop.workshop;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import org.example.workshop.booking.BookingService;
import org.example.workshop.error.WorkshopNotFoundException;

import java.util.List;
import java.util.Optional;
import java.security.Principal;

@Controller
@RequestMapping("/workshops")
public class WorkshopController {
    private static final Logger log = LoggerFactory.getLogger(WorkshopController.class);
    private WorkshopService service;
    private BookingService bookingService;

    public WorkshopController(WorkshopService service, BookingService bookingService) {
        this.service = service;
        this.bookingService = bookingService;
    }

    // GET requests

    // Get all workshops or filter by category
    @GetMapping(produces = "text/html")
    public String getWorkshops(
            @RequestParam(required = false, value = "category", defaultValue = "") String category,
            @RequestParam(required = false, value = "presenter", defaultValue = "") String presenter,
            @RequestParam(required = false, value = "title", defaultValue = "") String title,
            Model model,
            Principal principal) {

        Long studentId = bookingService.getStudentId(principal.getName());
        List<WorkshopView> workshops = service.findUpcoming(studentId);
        if (!category.isEmpty()) {
            if (!presenter.isEmpty()) {
                if (!title.isEmpty()) {
                    workshops = service.findByAll(studentId, category, presenter, title);
                } else {
                    workshops = service.findByCategoryAndPresenter(studentId, category, presenter);
                }
            } else if (!title.isEmpty()) {
                workshops = service.findByCategoryAndTitle(studentId, category, title);
            } else {
                workshops = service.findByCategory(studentId, category);
            }
        } else if (!presenter.isEmpty()) {
            if (!title.isEmpty()) {
                workshops = service.findByPresenterAndTitle(studentId, presenter, title);
            } else {
                workshops = service.findByPresenter(studentId, presenter);
            }
        } else if (!title.isEmpty()) {
            workshops = service.searchByTitle(studentId, title);
        }


        model.addAttribute("workshops", workshops);
        return "workshops/list";
    }

    @ResponseBody
    @GetMapping(value = "/{id}", produces = "application/json")
    public WorkshopResponse getById(@PathVariable long id) {
        return service.findById(id);
    }

//    @ResponseBody
//    @GetMapping("/search")
//    public List<WorkshopResponse> searchOrFilter(
//            @RequestParam(required = false) String category,
//            @RequestParam(required = false) String presenter,
//            @RequestParam(required = false) String title)
//    {
//        if (category != null)
//        {
//            if(presenter != null)
//            {
//                if(title != null)
//                {
//                    return service.findByAll(category, presenter, title);
//                }
//                else
//                {
//                    return service.findByCategoryAndPresenter(category, presenter);
//                }
//            }
//            else if(title != null)
//            {
//                return service.findByCategoryAndTitle(category, title);
//            }
//            else
//            {
//                return service.findByCategory(category);
//            }
//        }
//        else if(presenter != null)
//        {
//            if(title != null)
//            {
//                return service.findByPresenterAndTitle(presenter, title);
//            }
//            else
//            {
//                return service.findByPresenter(presenter);
//            }
//        }
//        else if(title != null)
//        {
//            return service.searchByTitle(title);
//        }
//        return service.findAll();
//    }

    // POST requests
    @ResponseBody
    @PostMapping
    public ResponseEntity<WorkshopResponse> createBook(@RequestBody WorkshopRequest request) {
        WorkshopResponse saved = service.add(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(saved);
    }

    // Update an existing workshop
    @ResponseBody
    @PutMapping("/{id}")
    public ResponseEntity<WorkshopResponse> updateWorkshop(
            @PathVariable long id,
            @RequestBody WorkshopRequest request) {
        try {
            Optional<WorkshopResponse> updated = service.update(id, request);
            if (updated.isEmpty()) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.ok(updated.get());
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // Delete an existing workshop
    @ResponseBody
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteWorkshop(@PathVariable Long id) {
        try {
            boolean deleted = service.delete(id);
            if (!deleted) {
                return ResponseEntity.notFound().build();
            }
            return ResponseEntity.noContent().build();
        } catch (IllegalStateException e) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    // Display all upcoming workshops
//    @GetMapping(produces = "text/html")
//    public String showWorkshops(Model model, Principal principal) {
//        Long studentId = bookingService.getStudentId(principal.getName());
//        model.addAttribute("workshops", service.findUpcoming(studentId));
//        return "workshops/list";
//    }

    // Display workshop details
    @GetMapping(value = "/{id}", produces = "text/html")
    public String showWorkshopDetails(@PathVariable long id, Model model, Principal principal) {
        Long studentId = bookingService.getStudentId(principal.getName());
        model.addAttribute("workshop", service.findDetails(id, studentId));
        return "workshops/detail";
    }

    // Book a seat
    @PostMapping("/{id}/book")
    public String bookWorkshop(@PathVariable long id, Principal principal,
                               RedirectAttributes redirectAttributes) {
        try {
            bookingService.bookWorkshop(id, principal.getName());
            redirectAttributes.addFlashAttribute("success", "Workshop booked successfully");
            return "redirect:/bookings";
        } catch (IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/workshops/" + id;
        }
    }

    // Display the 404 error page
    @ExceptionHandler(value = WorkshopNotFoundException.class, produces = "text/html")
    @ResponseStatus(HttpStatus.NOT_FOUND)
    public String workshopNotFound() {
        return "error/404";
    }
}