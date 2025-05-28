package net.ossama.smartplatformeteacher.Model.Cv;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Language {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Niveau de maîtrise (A1, A2, B1, B2, C1, C2)
    private String level;

    private Integer displayOrder;
}

