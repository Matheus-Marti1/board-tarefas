package br.com.dio.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@Entity
@Table(name = "card_movements")
public class CardMovement {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "move_timestamp", nullable = false)
    private LocalDateTime moveTimestamp;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private Card card;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_column_id")
    private ColumnEntity fromColumn;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_column_id", nullable = false)
    private ColumnEntity toColumn;
}
