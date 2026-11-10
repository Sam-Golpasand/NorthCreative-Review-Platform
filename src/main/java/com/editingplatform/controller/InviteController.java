package com.editingplatform.controller;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.security.CurrentUser;
import com.editingplatform.service.InviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invite_links")
@CrossOrigin(origins = "http://localhost:5173")
public class InviteController {

    private final InviteService inviteService;
    private final CurrentUser currentUser;

    public InviteController(InviteService inviteService, CurrentUser currentUser) {
        this.inviteService = inviteService;
        this.currentUser = currentUser;
    }

    //creates a new invite link. the JSON sent over should include id of associated project,
    // its max number of allowed usages, and 0 for current usages
    @PostMapping("/create")
    public ResponseEntity<String> createInvite(@RequestBody Invite invite) {
        try {
            inviteService.createInvite(invite);
            return ResponseEntity.ok("Invite link created successfully");
        }
        catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // deletes an invite by its id. so the invite link will no longer work
    @DeleteMapping("/{id}/delete")
    public ResponseEntity<String> deleteInvite(@PathVariable("id") UUID id) {
        try {
            inviteService.deleteInvite(id);
            return ResponseEntity.ok("Invite link successfully deleted");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // get information about an invite from its id.
    @GetMapping("/{id}")
    public ResponseEntity<?> getInvite(@PathVariable("id") UUID id) {
        try {
            InviteDTO inviteDto = inviteService.getInviteById(id);
            if (inviteDto == null) {
                return ResponseEntity.badRequest().body("Invite by that id does not exist");
            }
            return ResponseEntity.ok(inviteDto);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // return true if the invite link still has usages left, otherwise false. it does not update usages,
    // use
    @GetMapping("/{id}/isValid")
    public ResponseEntity<?> getIsValid(@PathVariable("id") UUID id) {
        try {
            Boolean isValid = inviteService.getIsInviteValid(id);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // adds user to project and increase invite usage.
    // Throws ResponseStatusException if user or invite doesn't exist or if max uses is reached.
    @PostMapping("/{id}/accept")
    public ResponseEntity<String> acceptInvite(@PathVariable("id") UUID id) {
        inviteService.acceptInvite(id, currentUser.id());
        return ResponseEntity.ok("Joined project");
    }
}