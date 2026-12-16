package com.albinos.ordering.infrastructure.persistence.disassembler;

import com.albinos.ordering.domain.model.entity.Customer;
import com.albinos.ordering.domain.model.valueobject.Address;
import com.albinos.ordering.domain.model.valueobject.BirthDate;
import com.albinos.ordering.domain.model.valueobject.Document;
import com.albinos.ordering.domain.model.valueobject.Email;
import com.albinos.ordering.domain.model.valueobject.FullName;
import com.albinos.ordering.domain.model.valueobject.LoyaltyPoints;
import com.albinos.ordering.domain.model.valueobject.Phone;
import com.albinos.ordering.domain.model.valueobject.ZipCode;
import com.albinos.ordering.domain.model.valueobject.id.CustomerId;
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
