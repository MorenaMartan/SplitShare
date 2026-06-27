package org.example.splitshare.web;

import jakarta.validation.Valid;
import org.example.splitshare.model.AppUser;
import org.example.splitshare.model.Expense;
import org.example.splitshare.model.ExpenseParticipant;
import org.example.splitshare.model.GroupMember;
import org.example.splitshare.model.SharedGroup;
import org.example.splitshare.repository.AppUserRepository;
import org.example.splitshare.repository.ExpenseRepository;
import org.example.splitshare.repository.GroupMemberRepository;
import org.example.splitshare.repository.SharedGroupRepository;
import org.example.splitshare.service.BalanceService;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/groups")
public class GroupController {

    private final SharedGroupRepository groupRepository;
    private final AppUserRepository userRepository;
    private final GroupMemberRepository memberRepository;
    private final ExpenseRepository expenseRepository;
    private final BalanceService balanceService;

    public GroupController(
            SharedGroupRepository groupRepository,
            AppUserRepository userRepository,
            GroupMemberRepository memberRepository,
            ExpenseRepository expenseRepository,
            BalanceService balanceService
    ) {
        this.groupRepository = groupRepository;
        this.userRepository = userRepository;
        this.memberRepository = memberRepository;
        this.expenseRepository = expenseRepository;
        this.balanceService = balanceService;
    }

    @GetMapping
    public String list(
            @RequestParam(defaultValue = "") String q,
            @RequestParam(defaultValue = "createdAt") String sort,
            @RequestParam(defaultValue = "desc") String direction,
            Model model
    ) {
        String sortProperty = sort.equals("name") ? "name" : "createdAt";
        Sort.Direction sortDirection = direction.equalsIgnoreCase("asc") ? Sort.Direction.ASC : Sort.Direction.DESC;
        Sort order = Sort.by(sortDirection, sortProperty);
        List<SharedGroup> groups = q.isBlank() ? groupRepository.findAll(order) : groupRepository.search(q, order);

        model.addAttribute("groups", groups);
        model.addAttribute("q", q);
        model.addAttribute("sort", sortProperty);
        model.addAttribute("direction", sortDirection.name().toLowerCase());
        return "groups/list";
    }

    @GetMapping("/new")
    public String createForm(Model model) {
        model.addAttribute("group", new SharedGroup());
        return "groups/form";
    }

    @PostMapping
    public String create(@Valid @ModelAttribute("group") SharedGroup group, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "groups/form";
        }
        groupRepository.save(group);
        return "redirect:/groups";
    }

    @GetMapping("/{id}")
    public String details(@PathVariable Long id, Model model) {
        addDetailsModel(id, model, new ExpenseForm());
        return "groups/detail";
    }

    @GetMapping("/{id}/edit")
    public String editForm(@PathVariable Long id, Model model) {
        model.addAttribute("group", groupRepository.findById(id).orElseThrow());
        return "groups/form";
    }

    @PostMapping("/{id}")
    public String update(@PathVariable Long id, @Valid @ModelAttribute("group") SharedGroup form, BindingResult bindingResult) {
        if (bindingResult.hasErrors()) {
            return "groups/form";
        }
        SharedGroup group = groupRepository.findById(id).orElseThrow();
        group.setName(form.getName());
        group.setDescription(form.getDescription());
        groupRepository.save(group);
        return "redirect:/groups/{id}";
    }

    @PostMapping("/{id}/delete")
    public String delete(@PathVariable Long id) {
        groupRepository.deleteById(id);
        return "redirect:/groups";
    }

    @PostMapping("/{id}/members")
    public String addMember(@PathVariable Long id, @RequestParam Long userId, RedirectAttributes redirectAttributes) {
        if (!memberRepository.existsByGroupIdAndUserId(id, userId)) {
            GroupMember member = new GroupMember();
            member.setGroup(groupRepository.findById(id).orElseThrow());
            member.setUser(userRepository.findById(userId).orElseThrow());
            memberRepository.save(member);
        } else {
            redirectAttributes.addFlashAttribute("message", "Korisnik je već član grupe.");
        }
        return "redirect:/groups/{id}";
    }

    @PostMapping("/{groupId}/members/{memberId}/delete")
    public String removeMember(@PathVariable Long groupId, @PathVariable Long memberId) {
        memberRepository.deleteById(memberId);
        return "redirect:/groups/{groupId}";
    }

    @PostMapping("/{id}/expenses")
    public String addExpense(
            @PathVariable Long id,
            @Valid @ModelAttribute("expenseForm") ExpenseForm expenseForm,
            BindingResult bindingResult,
            Model model
    ) {
        if (bindingResult.hasErrors()) {
            addDetailsModel(id, model, expenseForm);
            return "groups/detail";
        }

        SharedGroup group = groupRepository.findById(id).orElseThrow();
        AppUser payer = userRepository.findById(expenseForm.getPaidById()).orElseThrow();

        Expense expense = new Expense();
        expense.setGroup(group);
        expense.setPaidBy(payer);
        expense.setDescription(expenseForm.getDescription());
        expense.setAmount(expenseForm.getAmount());

        for (Long participantId : expenseForm.getParticipantIds()) {
            ExpenseParticipant participant = new ExpenseParticipant();
            participant.setExpense(expense);
            participant.setUser(userRepository.findById(participantId).orElseThrow());
            expense.getParticipants().add(participant);
        }

        expenseRepository.save(expense);
        return "redirect:/groups/{id}";
    }

    @PostMapping("/{groupId}/expenses/{expenseId}/delete")
    public String deleteExpense(@PathVariable Long groupId, @PathVariable Long expenseId) {
        expenseRepository.deleteById(expenseId);
        return "redirect:/groups/{groupId}";
    }

    private void addDetailsModel(Long id, Model model, ExpenseForm expenseForm) {
        SharedGroup group = groupRepository.findById(id).orElseThrow();
        model.addAttribute("group", group);
        model.addAttribute("members", memberRepository.findByGroupIdOrderByUserLastNameAscUserFirstNameAsc(id));
        model.addAttribute("users", userRepository.findAllByOrderByLastNameAscFirstNameAsc());
        model.addAttribute("expenses", expenseRepository.findByGroupIdOrderByExpenseDateDescIdDesc(id));
        model.addAttribute("summary", balanceService.calculateForGroup(id));
        model.addAttribute("expenseForm", expenseForm);
    }
}
