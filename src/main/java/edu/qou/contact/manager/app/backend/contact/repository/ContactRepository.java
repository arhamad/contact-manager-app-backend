package edu.qou.contact.manager.app.backend.contact.repository;

import edu.qou.contact.manager.app.backend.contact.model.entity.Contact;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContactRepository extends JpaRepository<Contact, Long> {
}
