package com.iiitb.studenttimetable.entity;

import jakarta.persistence.*;

/**
 * Associative entity linking Courses to eligible academic Domains.
 */
@Entity
@Table(name = "course_domain", uniqueConstraints = {
        @UniqueConstraint(name = "uq_course_domain", columnNames = {"course_id", "domain_id"})
})
public class CourseDomain {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Integer id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "domain_id", nullable = false)
    private Domain domain;

    public CourseDomain() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Course getCourse() {
        return course;
    }

    public void setCourse(Course course) {
        this.course = course;
    }

    public Domain getDomain() {
        return domain;
    }

    public void setDomain(Domain domain) {
        this.domain = domain;
    }
}
