package net.ossama.smartplatformeteacher.Model.Cv;
import jakarta.persistence.*;
import lombok.*;
@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    // Niveau de compétence (sur une échelle de 1 à 5)
    private Integer level;

    private String category;

    private Integer displayOrder;
}

