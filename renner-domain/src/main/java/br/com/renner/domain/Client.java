package br.com.renner.domain;

import java.time.LocalDateTime;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.Version;
import lombok.Getter;

@Getter
@Entity
@Table(name = "CLIENT")
public class Client {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "ID", nullable = false)
    private Long id;

    @Column(name = "NAME", nullable = false)
    private String name;

    @Column(name = "CREATED_DATE", nullable = false)
    private LocalDateTime createdAt;

    @Version
    private Integer version;

    Client() {
        this.createdAt = LocalDateTime.now();
    }

    public Client(final String name) {
        setName(name);
        this.createdAt = LocalDateTime.now();
    }

    public void setName(final String name) {
        if (Objects.isNull(name)) {
            throw new IllegalArgumentException("Name cannot be null");
        }
        this.name = name;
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
        } else if (obj instanceof Client other) {
            return Objects.equals(id, other.id);
        } else {
            return false;
        }
    }

    @Override
    public String toString() {
        final var sbToString = new StringBuilder(76);
        sbToString.append("Client [id=").append(id)
                .append(", name=").append(name)
                .append(']');

        return sbToString.toString();
    }

}
