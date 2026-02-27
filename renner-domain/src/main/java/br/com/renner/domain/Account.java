package br.com.renner.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;

import br.com.renner.infra.exception.InsufficientBalanceException;
import br.com.renner.infra.exception.InvalidValueException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

@Getter
@Entity
@Table(name = "ACCOUNT")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "BALANCE", nullable = false)
    private BigDecimal balance;

    @ManyToOne
    @JoinColumn(name = "CLIENT_ID", nullable = false)
    private Client client;

    @Version
    @Column(name = "VERSION")
    private Integer version;

    @Column(name = "UPDATED_DATE", nullable = true)
    private LocalDateTime updatedAt;

    @Column(name = "CREATED_DATE", nullable = false)
    private LocalDateTime createdAt;

    public Account(Client client) {
        setClient(client);
        this.balance = BigDecimal.ZERO;
        this.createdAt = LocalDateTime.now();
    }

    Account() {
        this.createdAt = LocalDateTime.now();
        this.balance = BigDecimal.ZERO;
    }

    void addBalance(final BigDecimal value) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        if (value.compareTo(BigDecimal.ZERO) < 1) {
            throw new InvalidValueException();
        }

        this.balance = this.balance.add(value);
    }

    void subtractBalance(final BigDecimal value) {
        if (Objects.isNull(value)) {
            throw new IllegalArgumentException("Value cannot be null");
        }

        if (value.compareTo(BigDecimal.ZERO) < 1) {
            throw new InvalidValueException();
        }

        if (this.balance.compareTo(value) < 0) {
            throw new InsufficientBalanceException();
        }

        this.balance = this.balance.subtract(value);
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public void setClient(Client client) {
        if (Objects.isNull(client)) {
            throw new IllegalArgumentException("Client cannot be null");
        }
        this.client = client;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(id);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj == null) {
            return false;
        }

        if (this == obj) {
            return true;
        } else if (obj instanceof Account other) {
            return Objects.equals(id, other.id);
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        final var sbToString = new StringBuilder(76);
        sbToString.append("Account [id=").append(id)
                .append(", balance=").append(balance)
                .append(", client=").append(client)
                .append(", createdAt=").append(createdAt)
                .append(", updatedAt=").append(updatedAt)
                .append(']');

        return sbToString.toString();
    }
}
