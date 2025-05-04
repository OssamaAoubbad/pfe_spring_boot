package net.ossama.smartplatformeteacher.Model;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDate;
@Data
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
public class Experience {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title;
    private String organization;
    private String location;
    private LocalDate startDate;
    private LocalDate endDate;
    private boolean currentPosition;
    private String description;


}
