package edu.qou.contact.manager.app.backend.contact.service.impl;

import edu.qou.contact.manager.app.backend.common.exception.ResourceNotFoundException;
import edu.qou.contact.manager.app.backend.contact.model.dto.ContactRequest;
import edu.qou.contact.manager.app.backend.contact.model.dto.ContactResponse;
import edu.qou.contact.manager.app.backend.contact.model.entity.Contact;
import edu.qou.contact.manager.app.backend.contact.model.mapper.ContactMapper;
import edu.qou.contact.manager.app.backend.contact.repository.ContactRepository;
import edu.qou.contact.manager.app.backend.contact.service.ContactService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ContactServiceImpl implements ContactService {

    private final ContactRepository contactRepository;
    private final ContactMapper contactMapper;

    @Override
    public List<ContactResponse> getAllContacts() {
        return contactRepository.findAll().stream()
                .map(contactMapper::toContactResponse)
                .toList();
    }

    @Override
    public ContactResponse getContactById(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact with id  " + id + " not found "));
        return contactMapper.toContactResponse(contact);
    }

    @Override
    @Transactional
    public ContactResponse createContact(ContactRequest request) {
        Contact contact = contactMapper.toContact(request);
        contact = contactRepository.save(contact);
        return contactMapper.toContactResponse(contact);
    }

    @Override
    @Transactional
    public ContactResponse updateContact(Long id, ContactRequest request) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact with id " + id + " not found"));
        contactMapper.updateContactFromRequest(request, contact);
        contact = contactRepository.save(contact);
        return contactMapper.toContactResponse(contact);
    }

    @Override
    @Transactional
    public void deleteContact(Long id) {
        Contact contact = contactRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contact with id " + id + " not found"));
        contactRepository.delete(contact);
    }
}
