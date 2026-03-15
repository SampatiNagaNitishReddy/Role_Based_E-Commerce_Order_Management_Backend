package com.sampati.SpringEcom.service;

import com.sampati.SpringEcom.dto.AddressRequest;
import com.sampati.SpringEcom.model.Address;
import com.sampati.SpringEcom.model.User;
import com.sampati.SpringEcom.repo.AddressRepository;
import com.sampati.SpringEcom.repo.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final UserRepository userRepository;

    private User getLoggedInUser() {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("User not found"));
    }

    // Create Address
    @Transactional
    public Address createAddress(AddressRequest req) {

        User user = getLoggedInUser();

        List<Address> userAddresses = addressRepository.findByUser(user);

        Address address = new Address();
        address.setHouseNo(req.getHouseNo());
        address.setStreet(req.getStreet());
        address.setCity(req.getCity());
        address.setState(req.getState());
        address.setCountry(req.getCountry());
        address.setPostalCode(req.getPostalCode());
        address.setUser(user);

        // 1️⃣ FIRST address → automatically default
        if (userAddresses.isEmpty()) {
            address.setDefault(true);
            return addressRepository.save(address);
        }

        // 2️⃣ If user requests this new one as default → switch defaults
        if (req.isDefault()) {

            addressRepository.findByUserAndIsDefaultTrue(user)
                    .ifPresent(oldDefault -> {
                        oldDefault.setDefault(false);
                        addressRepository.save(oldDefault);
                    });

            address.setDefault(true);
        }
        else {
            // 3️⃣ Otherwise, keep existing default
            address.setDefault(false);
        }

        return addressRepository.save(address);
    }

    // Get my addresses
    public List<Address> getMyAddresses() {
        User user = getLoggedInUser();
        return addressRepository.findByUser(user);
    }

    // Update
    public Address updateAddress(Long id, AddressRequest req) {
        User user = getLoggedInUser();

        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot update someone else's address");
        }

        address.setHouseNo(req.getHouseNo());
        address.setStreet(req.getStreet());
        address.setCity(req.getCity());
        address.setState(req.getState());
        address.setCountry(req.getCountry());
        address.setPostalCode(req.getPostalCode());
        address.setDefault(req.isDefault());

        if (req.isDefault()) {
            setNewDefault(address, user);
        }

        return addressRepository.save(address);
    }

    // Delete
    public void deleteAddress(Long id) {
        User user = getLoggedInUser();

        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Address not found"));

        if (!address.getUser().getId().equals(user.getId())) {
            throw new RuntimeException("You cannot delete someone else's address");
        }

        addressRepository.delete(address);
    }


    // Helper — ensures ONLY ONE default address per user
    private void setNewDefault(Address newDefault, User user) {

        // find current default (if any)
        addressRepository.findByUserAndIsDefaultTrue(user)
                .ifPresent(oldDefault -> {
                    oldDefault.setDefault(false);
                    addressRepository.save(oldDefault);
                });

        // mark new one as default
        newDefault.setDefault(true);
    }

}
