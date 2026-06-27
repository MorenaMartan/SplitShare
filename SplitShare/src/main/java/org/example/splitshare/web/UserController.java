package org.example.splitshare.web;

import jakarta.validation.Valid;
import org.example.splitshare.model.AppUser;
import org.example.splitshare.repository.AppUserRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/users")
public class UserController {

    private final AppUserRepository userRepository;

    public UserController(AppUserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("users", userRepository.findAllByOrderByLastNameAscFirstNameAsc());
        return "users/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("user", new AppUser());
        return "users/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("user") AppUser user, BindingResult bindingResult) {
        if (userRepository.existsByEmailIgnoreCase(user.getEmail())) {
            bindingResult.rejectValue("email", "duplicate", "Korisnik s tom email adresom već postoji.");
        }
        if (bindingResult.hasErrors()) {
            return "users/form";
        }
        userRepository.save(user);
        return "redirect:/users";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("user", userRepository.findById(id).orElseThrow());
        return "users/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("user") AppUser form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "users/form";
        }
        AppUser user = userRepository.findById(id).orElseThrow();
        user.setFirstName(form.getFirstName());
        user.setLastName(form.getLastName());
        user.setEmail(form.getEmail());
        userRepository.save(user);
        return "redirect:/users";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        userRepository.deleteById(id);
        return "redirect:/users";
    }
}
