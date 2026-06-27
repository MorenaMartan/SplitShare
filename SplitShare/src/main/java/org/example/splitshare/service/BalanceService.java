package org.example.splitshare.service;

import org.example.splitshare.model.AppUser;
import org.example.splitshare.model.Expense;
import org.example.splitshare.model.ExpenseParticipant;
import org.example.splitshare.repository.ExpenseRepository;
import org.example.splitshare.repository.GroupMemberRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class BalanceService {

    private final ExpenseRepository expenseRepository;
    private final GroupMemberRepository groupMemberRepository;

    public BalanceService(ExpenseRepository expenseRepository, GroupMemberRepository groupMemberRepository) {
        this.expenseRepository = expenseRepository;
        this.groupMemberRepository = groupMemberRepository;
    }

    @Transactional(readOnly = true)
    public BalanceSummary calculateForGroup(Long groupId) {
        Map<AppUser, BigDecimal> balances = new LinkedHashMap<>();
        groupMemberRepository.findByGroupIdOrderByUserLastNameAscUserFirstNameAsc(groupId)
                .forEach(member -> balances.put(member.getUser(), BigDecimal.ZERO));

        for (Expense expense : expenseRepository.findByGroupIdOrderByExpenseDateDescIdDesc(groupId)) {
            if (expense.getParticipants().isEmpty()) {
                continue;
            }
            BigDecimal share = expense.getAmount().divide(
                    BigDecimal.valueOf(expense.getParticipants().size()), 2, RoundingMode.HALF_UP
            );
            balances.merge(expense.getPaidBy(), expense.getAmount(), BigDecimal::add);
            for (ExpenseParticipant participant : expense.getParticipants()) {
                balances.merge(participant.getUser(), share.negate(), BigDecimal::add);
            }
        }

        return new BalanceSummary(balances, settlementsFrom(balances));
    }

    private List<Settlement> settlementsFrom(Map<AppUser, BigDecimal> balances) {
        List<Map.Entry<AppUser, BigDecimal>> debtors = new ArrayList<>();
        List<Map.Entry<AppUser, BigDecimal>> creditors = new ArrayList<>();

        for (Map.Entry<AppUser, BigDecimal> entry : balances.entrySet()) {
            if (entry.getValue().compareTo(BigDecimal.ZERO) < 0) {
                debtors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue().abs()));
            }
            if (entry.getValue().compareTo(BigDecimal.ZERO) > 0) {
                creditors.add(new AbstractMap.SimpleEntry<>(entry.getKey(), entry.getValue()));
            }
        }

        debtors.sort((left, right) -> right.getValue().compareTo(left.getValue()));
        creditors.sort((left, right) -> right.getValue().compareTo(left.getValue()));

        List<Settlement> settlements = new ArrayList<>();
        int debtorIndex = 0;
        int creditorIndex = 0;
        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            AppUser debtor = debtors.get(debtorIndex).getKey();
            AppUser creditor = creditors.get(creditorIndex).getKey();
            BigDecimal debt = debtors.get(debtorIndex).getValue();
            BigDecimal credit = creditors.get(creditorIndex).getValue();
            BigDecimal amount = debt.min(credit).setScale(2, RoundingMode.HALF_UP);

            if (amount.compareTo(BigDecimal.ZERO) > 0) {
                settlements.add(new Settlement(debtor, creditor, amount));
            }

            debtors.get(debtorIndex).setValue(debt.subtract(amount));
            creditors.get(creditorIndex).setValue(credit.subtract(amount));

            if (debt.subtract(amount).compareTo(BigDecimal.ZERO) == 0) {
                debtorIndex++;
            }
            if (credit.subtract(amount).compareTo(BigDecimal.ZERO) == 0) {
                creditorIndex++;
            }
        }

        return settlements;
    }

    public record BalanceSummary(Map<AppUser, BigDecimal> balances, List<Settlement> settlements) {
    }

    public record Settlement(AppUser from, AppUser to, BigDecimal amount) {
    }
}
