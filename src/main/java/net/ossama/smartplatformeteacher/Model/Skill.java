package net.ossama.smartplatformeteacher.Model;
import jakarta.persistence.*;
import lombok.*;
@Entity
@AllArgsConstructor
@NoArgsConstructor
@Data
@Getter
@Setter
public class Skill {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;
    private String category; // e.g., Technical, Soft Skills, Research, etc.
    private Integer proficiencyLevel; // 1-5 or another scale

}

