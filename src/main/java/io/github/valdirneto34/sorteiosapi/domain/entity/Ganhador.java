package io.github.valdirneto34.sorteiosapi.domain.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "ganhadores")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Ganhador {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "cupom_id", nullable = false, unique = true)
    private Cupom cupom;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "campanha_id", nullable = false)
    private Campanha campanha;

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime dataSorteio;
}
