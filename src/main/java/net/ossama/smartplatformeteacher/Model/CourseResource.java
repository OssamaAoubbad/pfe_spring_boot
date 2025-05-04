package net.ossama.smartplatformeteacher.Model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "course_resources")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class CourseResource {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    private String description;
    private String type;  // "PDF", "Slides", "Video", etc.
    private String url;

    @ManyToOne
    @JoinColumn(name = "course_id")
    private Course course;
}