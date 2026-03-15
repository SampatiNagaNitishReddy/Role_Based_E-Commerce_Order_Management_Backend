package com.sampati.SpringEcom.repo;

import com.sampati.SpringEcom.model.Address;
import com.sampati.SpringEcom.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AddressRepository extends JpaRepository<Address, Long> {

    List<Address> findByUser(User user);

    // If new default is set, remove old default for that user
    Optional<Address> findByUserAndIsDefaultTrue(User user);

}
