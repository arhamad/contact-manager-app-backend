package edu.qou.contact.manager.app.backend.contact.service;

import edu.qou.contact.manager.app.backend.contact.model.dto.ContactRequest;
import edu.qou.contact.manager.app.backend.contact.model.dto.ContactResponse;

import java.util.List;

public interface ContactService {
    List<ContactResponse> getAllContacts();
    ContactResponse getContactById(Long id);
    ContactResponse createContact(ContactRequest request);
    ContactResponse updateContact(Long id, ContactRequest request);
    void deleteContact(Long id);
}
