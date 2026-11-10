package com.editingplatform.controller;

import com.editingplatform.dtos.InviteDTO;
import com.editingplatform.model.Invite;
import com.editingplatform.service.InviteService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/invite_links")
@CrossOrigin(origins = "http://localhost:5173")
public class InviteController {

    private InviteService inviteService;

    public InviteController(InviteService inviteService) {
        this.inviteService = inviteService;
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
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<String> deleteInvite(@PathVariable("id") UUID id) {
        try {
            inviteService.deleteInvite(id);
            return ResponseEntity.ok("Invite link successfully deleted");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // to update the link invite send the whole updated object with the updated uses field
    @PutMapping("/update/uses")
    public ResponseEntity<String> updateUses(@RequestBody Invite invite) {
        try {
            inviteService.updateUses(invite);
            return ResponseEntity.ok("Invite link successfully updated");
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // get information about an invite from its id.
    @GetMapping("/get/{id}")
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
    @GetMapping("/get/isVaild/{id}")
    public ResponseEntity<?> getIsValid(@PathVariable("id") UUID id) {
        try {
            Boolean isValid = inviteService.getIsInviteValid(id);
            return ResponseEntity.ok(isValid);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    // adds usage to an invite link. include deleteIfMax parameter, if it is set to true
    // the invite link will be deleted from the db if it has reached the max number of usages. if it
    // is set to false it wont delete it from the db (maybe it should always delete, discuss next scrum meeting).
    // it will return true if usages was successfully updated, otherwise it will return false
    @GetMapping("/get/updateUsage/{id}")
    public ResponseEntity<?> updateUsage(@PathVariable("id") UUID id, @RequestParam("deleteIfMax") Boolean shouldDelete) {
        try {
            Boolean completed = inviteService.updateInviteUsage(id, shouldDelete);
            return ResponseEntity.ok(completed);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}