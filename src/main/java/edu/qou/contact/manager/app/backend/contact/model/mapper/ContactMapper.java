package edu.qou.contact.manager.app.backend.contact.model.mapper;

import edu.qou.contact.manager.app.backend.contact.model.dto.ContactRequest;
import edu.qou.contact.manager.app.backend.contact.model.dto.ContactResponse;
import edu.qou.contact.manager.app.backend.contact.model.entity.Contact;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface ContactMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    @Mapping(target = "phone", defaultExpression = "java(\"\")")
    Contact toContact(ContactRequest request);

    ContactResponse toContactResponse(Contact contact);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "createdBy", ignore = true)
    @Mapping(target = "updatedBy", ignore = true)
    void updateContactFromRequest(ContactRequest request, @MappingTarget Contact contact);
}
