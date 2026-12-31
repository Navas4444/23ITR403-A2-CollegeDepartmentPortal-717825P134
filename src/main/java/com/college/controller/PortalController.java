package com.college.controller;

import com.college.model.*;
import com.college.service.PortalService;
import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.bind.WebDataBinder;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class PortalController {
    private final PortalService service;
    public PortalController(PortalService service) { this.service=service; }

    @InitBinder("course")
    void courseFields(WebDataBinder b) {
        b.setAllowedFields("id","code","title","credits","semester","room","capacity","department");
    }
    @InitBinder("department")
    void departmentFields(WebDataBinder b) { b.setAllowedFields("id","name","hod","block"); }

    @GetMapping({"/","/courses"})
    String list(@RequestParam(defaultValue="") String q,@RequestParam(defaultValue="0") int page,
                @RequestParam(defaultValue="false") boolean baseline,Model m) {
        m.addAttribute("q",q);
        m.addAttribute("result",service.search(q,page,baseline));
        return "courses";
    }

    @GetMapping("/departments")
    String departments(Model m) {
        m.addAttribute("departments",service.departments());
        return "departments";
    }

    @GetMapping("/departments/{id}")
    String detail(@PathVariable int id,Model m) {
        m.addAttribute("dept",service.department(id));
        m.addAttribute("children",service.children(id));
        return "detail";
    }

    @GetMapping("/course")
    String course(@RequestParam(required=false) Integer id,Model m) {
        m.addAttribute("course",id==null ? new Course() : service.course(id));
        m.addAttribute("departments",service.departments());
        return "course";
    }

    @GetMapping("/department")
    String department(@RequestParam(required=false) Integer id,Model m) {
        m.addAttribute("department",id==null ? new Department() : service.department(id));
        return "department";
    }

    @PostMapping("/course")
    String saveCourse(@Valid @ModelAttribute Course course,BindingResult errors,Model m) {
        if (!errors.hasErrors()) {
            try { service.save(course); return "redirect:/courses"; }
            catch (IllegalArgumentException e) { errors.rejectValue("credits","invalid.credits",e.getMessage()); }
            catch (DataIntegrityViolationException e) { errors.rejectValue("code","invalid.code","Choose a unique course code."); }
        }
        m.addAttribute("departments",service.departments());
        return "course";
    }

    @PostMapping("/department")
    String saveDepartment(@Valid @ModelAttribute Department department,BindingResult errors) {
        if (!errors.hasErrors()) {
            try { service.save(department); return "redirect:/departments"; }
            catch (DataIntegrityViolationException e) { errors.rejectValue("name","invalid.name","Choose a unique department name."); }
        }
        return "department";
    }

    @PostMapping("/course/delete")
    String removeCourse(@RequestParam int id) {
        service.deleteCourse(id);
        return "redirect:/courses";
    }

    @PostMapping("/department/delete")
    String removeDepartment(@RequestParam int id,RedirectAttributes flash) {
        try { service.deleteDepartment(id); }
        catch (IllegalArgumentException e) { flash.addFlashAttribute("error",e.getMessage()); }
        return "redirect:/departments";
    }

    @ExceptionHandler(java.util.NoSuchElementException.class)
    String missing(RedirectAttributes flash) {
        flash.addFlashAttribute("error","This record is no longer available.");
        return "redirect:/courses";
    }
}
