package net.ossama.smartplatformeteacher.Model.Course;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.ossama.smartplatformeteacher.Model.User.User;


import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;

@Data
@Entity
@Table(name = "courses")
@AllArgsConstructor
@NoArgsConstructor
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(length = 5000)
    private String description;


    private Integer estimatedHours;


    @Column(length = 2000)
    private String aiGeneratedDescription;


    @Enumerated(EnumType.STRING)
    private CourseLevel level;

    private String department;
    private String academicYear;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> learningObjectives;

    @ElementCollection(fetch = FetchType.EAGER)
    private List<String> keywords;

    @JsonManagedReference
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true,fetch = FetchType.EAGER)
    private List<CourseResource> resources = new ArrayList<>();



    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonBackReference
    @JsonIgnore
    private User user;

    private boolean published = false;
    private LocalDate createdAt;
    private LocalDate updatedAt;



    // Méthodes utilitaires
    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDate.now();
        this.updatedAt = LocalDate.now();
    }

    public void addResource(CourseResource resource) {
        resources.add(resource);
        resource.setCourse(this);
    }

    public void publish() {
        this.published = true;
        this.updatedAt = LocalDate.now();
    }
}

