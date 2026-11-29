package com.editingplatform.repository;

import com.editingplatform.model.Note;
import com.editingplatform.model.Project;
import com.editingplatform.model.Role;
import com.editingplatform.model.Status;
import com.editingplatform.model.User;
import com.editingplatform.model.Video;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:note_repository_test;DB_CLOSE_DELAY=-1",
        "spring.sql.init.mode=always",
        "spring.jpa.hibernate.ddl-auto=none"
})

@Transactional
class NoteRepositoryTest {

    @Autowired
    private NoteRepository noteRepository;

    @Autowired
    private EntityManager entityManager;

    private User customer;
    private User otherCustomer;
    private User editor;
    private Project project;
    private Video video;

    private User user(String email, Role role) {
        User user = new User();
        user.setEmail(email);
        user.setPassword("Password123");
        user.setRole(role);
        entityManager.persist(user);
        return user;
    }

    private Video video(Project project, int versionNo) {
        Video video = new Video();
        video.setProject(project);
        video.setVersionNo(versionNo);
        video.setUploader(editor);
        video.setFilePath("video-" + versionNo + ".mp4");
        video.setCreatedAt(LocalDateTime.now());
        entityManager.persist(video);
        return video;
    }

    private Note note(Video video, User author, String comment, long timeStamp, boolean published) {
        Note note = new Note();
        note.setVideo(video);
        note.setUser(author);
        note.setTimeStamp(timeStamp);
        note.setNoteDuration(0f);
        note.setColor("red");
        note.setComment(comment);
        note.setStatus(Status.ACTIVE);
        note.setPublished(published);
        entityManager.persist(note);
        return note;
    }

    @BeforeEach
    void setUp() {
        customer = user("customer@example.com", Role.CUSTOMER);
        otherCustomer = user("other@example.com", Role.CUSTOMER);
        editor = user("editor@example.com", Role.EDITOR);

        project = new Project();
        project.setTitle("Test project");
        project.setCreatedBy(customer);
        entityManager.persist(project);

        video = video(project, 1);
    }

    @Test
    void findDraftsReturnsOnlyCurrentUsersUnpublishedNotes() {
        note(video, customer, "my draft", 2000, false);
        note(video, customer, "my other draft", 1000, false);
        note(video, customer, "my published note", 3000, true);
        note(video, otherCustomer, "someone else's draft", 4000, false);
        note(video, editor, "editor's draft", 5000, false);
        entityManager.flush();
        entityManager.clear();

        List<Note> result = noteRepository.findDrafts(project.getId(), 1, customer.getId());

        assertEquals(2, result.size());
        // Sorted by timestamp
        assertEquals("my other draft", result.get(0).getComment());
        assertEquals("my draft", result.get(1).getComment());
    }

    @Test
    void findByVideoAndPublishedDoesNotReturnDrafts() {
        note(video, customer, "published", 1000, true);
        note(video, otherCustomer, "also published", 2000, true);
        note(video, customer, "draft", 3000, false);
        entityManager.flush();
        entityManager.clear();

        List<Note> result = noteRepository.findByVideoAndPublished(project.getId(), 1, true);

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(Note::isPublished));
        assertEquals("published", result.get(0).getComment());
        assertEquals("also published", result.get(1).getComment());
    }

    @Test
    void queriesOnlyReturnNotesFromRequestedProjectAndVersion() {
        Video otherVersion = video(project, 2);

        Project otherProject = new Project();
        otherProject.setTitle("Other project");
        otherProject.setCreatedBy(customer);
        entityManager.persist(otherProject);
        Video otherProjectVideo = video(otherProject, 1);

        note(video, customer, "right video published", 1000, true);
        note(video, customer, "right video draft", 1000, false);
        note(otherVersion, customer, "other version published", 1000, true);
        note(otherVersion, customer, "other version draft", 1000, false);
        note(otherProjectVideo, customer, "other project published", 1000, true);
        note(otherProjectVideo, customer, "other project draft", 1000, false);
        entityManager.flush();
        entityManager.clear();

        List<Note> published = noteRepository.findByVideoAndPublished(project.getId(), 1, true);
        List<Note> drafts = noteRepository.findDrafts(project.getId(), 1, customer.getId());

        assertEquals(1, published.size());
        assertEquals("right video published", published.get(0).getComment());
        assertEquals(1, drafts.size());
        assertEquals("right video draft", drafts.get(0).getComment());
    }
}
