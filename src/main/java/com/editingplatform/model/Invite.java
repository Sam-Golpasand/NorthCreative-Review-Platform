package com.editingplatform.model;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name = "invite_links")
public class Invite {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "project_id", nullable = false)
    private Project project;

    @Column(name = "max_uses")
    private int maxUses;

    @Column(name = "current_uses")
    private int currentUses;



    public UUID getId() {
        return id;
    }

    public Project getProject() {
        return project;
    }

    public void setProject(Project project) {
        this.project = project;
    }

    public int getMaxUses() {
        return maxUses;
    }

    public void setMaxUses(int maxUses) {
        this.maxUses = maxUses;
    }

    public int getCurrentUses() {
        return currentUses;
    }

    public void setCurrentUses(int currentUses) {
        this.currentUses = currentUses;
    }

    @Override
    public String toString() {
        return "InviteLinks{" +
                "id=" + id +
                ", projectId=" + project +
                ", maxUses=" + maxUses +
                ", currentUses=" + currentUses +
                '}';
    }
}
