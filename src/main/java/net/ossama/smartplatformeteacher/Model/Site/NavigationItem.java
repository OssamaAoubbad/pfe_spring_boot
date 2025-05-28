package net.ossama.smartplatformeteacher.Model.Site;


import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

@Entity
@Table(name = "navigation_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class NavigationItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String label;

    @Column(nullable = false)
    private String link;

    @Column(nullable = false)
    private Boolean visible = true;

    @Column(name = "display_order")
    private Integer order;
}