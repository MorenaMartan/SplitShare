package org.example.splitshare.repository;

import org.example.splitshare.model.Expense;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    @EntityGraph(attributePaths = {"paidBy", "participants", "participants.user"})
    List<Expense> findByGroupIdOrderByExpenseDateDescIdDesc(Long groupId);
}
