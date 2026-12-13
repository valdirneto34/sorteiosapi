package io.github.valdirneto34.sorteiosapi.domain.entity;

import io.github.valdirneto34.sorteiosapi.domain.enums.Papel;
import jakarta.persistence.*;
import lombok.*;

import java.util.UUID;

@Table(name = "usuarios")
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Getter
@Setter
public class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String senha;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Papel papel;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "loja_id", unique = true)
    private Loja loja;

    @Builder.Default
    @Column(nullable = false)
    private boolean ativo = true;
}
