package org.example.splitshare.web;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class ExpenseForm {

    @NotBlank(message = "Opis troška je obavezan.")
    @Size(max = 120, message = "Opis može imati najviše 120 znakova.")
    private String description;

    @NotNull(message = "Iznos je obavezan.")
    @DecimalMin(value = "0.01", message = "Iznos mora biti veći od 0.")
    private BigDecimal amount;

    @NotNull(message = "Odaberite tko je platio trošak.")
    private Long paidById;

    @NotEmpty(message = "Odaberite barem jednog sudionika troška.")
    private List<Long> participantIds = new ArrayList<>();

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public Long getPaidById() {
        return paidById;
    }

    public void setPaidById(Long paidById) {
        this.paidById = paidById;
    }

    public List<Long> getParticipantIds() {
        return participantIds;
    }

    public void setParticipantIds(List<Long> participantIds) {
        this.participantIds = participantIds;
    }
}
