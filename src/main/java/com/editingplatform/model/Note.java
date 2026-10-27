package com.editingplatform.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "notes")
public class Note {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", unique = true, nullable = false)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "video_id", nullable = false)
    private Video video;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "author_id", nullable = false)
    private User author;

    @Column(name = "time_stamp")
    private String timeStamp;

    @Column(name = "note_duration", nullable = false)
    private float noteDuration;

    @Column(name = "is_published", nullable = false)
    private boolean isPublished;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private Status status;

    @Column(name = "color", nullable = false)
    private String color;

    @Column(name = "comment", nullable = false)
    private String comment;

    public UUID getId() {
        return id;
    }

    public Video getVideo() {
        return video;
    }

    public void setVideo(Video video) {
        this.video = video;
    }

    public User getUser() {
        return author;
    }

    public void setUser(User user) {
        this.author = user;
    }

    public String getTimeStamp() {
        return timeStamp;
    }

    public void setTimeStamp(String timeStamp) {
        this.timeStamp = timeStamp;
    }

    public float getNoteDuration() {
        return noteDuration;
    }

    public void setNoteDuration(float noteDuration) {
        this.noteDuration = noteDuration;
    }

    public boolean isPublished() {
        return isPublished;
    }

    public void setPublished(boolean published) {
        isPublished = published;
    }

    public Status getStatus() {
        return status;
    }

    public void setStatus(Status status) {
        this.status = status;
    }

    public String getColor() {
        return color;
    }

    public void setColor(String color) {
        this.color = color;
    }

    public String getComment() {
        return comment;
    }

    public void setComment(String comment) {
        this.comment = comment;
    }

    @Override
    public String toString() {
        return "Note{" +
                "id=" + id +
                ", video id=" + (video != null ? video.getId() : null) +
                ", user id=" +  (author != null ? author.getId() : null) +
                ", timeStamp='" + timeStamp + '\'' +
                ", noteDuration=" + noteDuration +
                ", isPublished=" + isPublished +
                ", status=" + status +
                ", color='" + color + '\'' +
                '}';
    }
}
