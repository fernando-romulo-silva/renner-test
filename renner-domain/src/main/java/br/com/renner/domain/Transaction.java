package br.com.renner.domain;

import static br.com.renner.domain.TransactionType.DEPOSIT;
import static br.com.renner.domain.TransactionType.TRANSFER;
import static br.com.renner.domain.TransactionType.WITHDRAWAL;
import static jakarta.persistence.GenerationType.IDENTITY;
import static java.math.BigDecimal.ZERO;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.function.Consumer;

import org.apache.commons.lang3.ObjectUtils;

import br.com.renner.infra.exception.InvalidValueException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;

@Getter
@Entity
@Table(name = "TRANSACTION")
public class Transaction {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    @Column(name = "ID_TRANSACTION", nullable = false)
    private Long id;

    @Column(name = "TRANSACTION_VALUE", nullable = false)
    private BigDecimal value;

    @Column(name = "CREATED_DATE", nullable = false)
    private LocalDateTime createdAt;

    @ManyToOne
    @JoinColumn(name = "CLIENT_ID", nullable = false)
    private Client client;

    @Enumerated(EnumType.STRING)
    @Column(name = "TRANSACTION_TYPE", nullable = false)
    private TransactionType type;

    @ManyToOne
    @JoinColumn(name = "ACCOUNT_SOURCE_ID")
    private Account accountSource;

    @ManyToOne
    @JoinColumn(name = "ACCOUNT_DESTINATION_ID")
    private Account accountDestination;

    Transaction() {
        super();
    }

    private Transaction(final Builder builder) {
        this.type = builder.type;
        this.value = builder.value;
        this.client = builder.client;
        this.createdAt = LocalDateTime.now();
        this.accountSource = builder.accountSource;
        this.accountDestination = builder.accountDestination;
    }

    public static class Builder {
        public TransactionType type;
        public BigDecimal value;
        public Client client;
        public Account accountSource;
        public Account accountDestination;

        public Builder with(final Consumer<Builder> function) {
            function.accept(this);
            return this;
        }

        public Transaction build() {
            if (Objects.isNull(type)) {
                throw new IllegalArgumentException("Transaction type cannot be null");
            }

            if (Objects.isNull(value)) {
                throw new IllegalArgumentException("Transaction value cannot be null");
            }

            if (ObjectUtils.compare(value, ZERO) <= 0) {
                throw new InvalidValueException();
            }

            if (Objects.isNull(client)) {
                throw new IllegalArgumentException("Transaction client cannot be null");
            }

            if (Objects.equals(type, TRANSFER)) {

                if (Objects.isNull(accountDestination)) {
                    throw new IllegalArgumentException(
                            "Transaction destination account cannot be null when type is TRANSFER");
                }

                if (Objects.isNull(accountSource)) {
                    throw new IllegalArgumentException(
                            "Transaction source account cannot be null when type is TRANSFER");
                }

                if (Objects.equals(accountSource, accountDestination)) {
                    throw new IllegalArgumentException(
                            "Transaction source and destination accounts cannot be the same when type is TRANSFER");
                }

                accountSource.subtractBalance(value);
                accountDestination.addBalance(value);

            } else if (Objects.equals(type, DEPOSIT)) {
                if (Objects.isNull(accountDestination)) {
                    throw new IllegalArgumentException(
                            "Transaction destination account cannot be null when type is DEPOSIT");
                } else {
                    accountSource = null;
                }

                accountDestination.addBalance(value);
            } else if (Objects.equals(type, WITHDRAWAL)) {
                if (Objects.isNull(accountSource)) {
                    throw new IllegalArgumentException(
                            "Transaction source account cannot be null when type is WITHDRAWAL");
                } else {
                    accountDestination = null;
                }

                accountSource.subtractBalance(value);
            }

            return new Transaction(this);
        }
    }

}
