package com.albinos.ordering.infrastructure.persistence.disassembler;

import com.albinos.ordering.domain.model.customer.Customer;
import com.albinos.ordering.domain.model.commons.Address;
import com.albinos.ordering.domain.model.customer.BirthDate;
import com.albinos.ordering.domain.model.commons.Document;
import com.albinos.ordering.domain.model.commons.Email;
import com.albinos.ordering.domain.model.commons.FullName;
import com.albinos.ordering.domain.model.customer.LoyaltyPoints;
import com.albinos.ordering.domain.model.commons.Phone;
import com.albinos.ordering.domain.model.commons.ZipCode;
import com.albinos.ordering.domain.model.customer.CustomerId;
import com.albinos.ordering.infrastructure.persistence.embeddable.AddressEmbeddable;
import com.albinos.ordering.infrastructure.persistence.entity.CustomerPersistenceEntity;
import org.springframework.stereotype.Component;

@Component
public class CustomerPersistenceEntityDisassembler {

    public Customer toDomainEntity(CustomerPersistenceEntity persistenceEntity) {
        return Customer.existing()
                .id(new CustomerId(persistenceEntity.getId()))
                .fullName(new FullName(persistenceEntity.getFirstName(), persistenceEntity.getLastName()))
                .birthDate(persistenceEntity.getBirthDate() != null
                        ? new BirthDate(persistenceEntity.getBirthDate()) : null)
                .email(new Email(persistenceEntity.getEmail()))
                .phone(new Phone(persistenceEntity.getPhone()))
                .document(new Document(persistenceEntity.getDocument()))
                .promotionNotificationsAllowed(persistenceEntity.getPromotionNotificationsAllowed())
                .archived(persistenceEntity.getArchived())
                .registeredAt(persistenceEntity.getRegisteredAt())
                .archivedAt(persistenceEntity.getArchivedAt())
                .loyaltyPoints(new LoyaltyPoints(persistenceEntity.getLoyaltyPoints()))
                .address(toAddress(persistenceEntity.getAddress()))
                .version(persistenceEntity.getVersion())
                .build();
    }

    private Address toAddress(AddressEmbeddable addressEmbeddable) {
        if (addressEmbeddable == null) {
            return null;
        }
        return Address.builder()
                .street(addressEmbeddable.getStreet())
                .number(addressEmbeddable.getNumber())
                .complement(addressEmbeddable.getComplement())
                .neighborhood(addressEmbeddable.getNeighborhood())
                .city(addressEmbeddable.getCity())
                .state(addressEmbeddable.getState())
                .zipCode(addressEmbeddable.getZipCode() != null ? new ZipCode(addressEmbeddable.getZipCode()) : null)
                .build();
    }
}
