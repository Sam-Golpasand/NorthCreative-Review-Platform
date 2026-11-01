package com.editingplatform.repository;

import com.editingplatform.model.User;

import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRepository extends JpaRepository<User, UUID> {

    // that's it ... no need to write any code LOL!

}
