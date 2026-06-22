package com.generalstore.serviceImpl;

import com.generalstore.dto.AddressDTO;
import com.generalstore.entity.Address;
import com.generalstore.entity.User;
import com.generalstore.exception.BadRequestException;
import com.generalstore.exception.ResourceNotFoundException;
import com.generalstore.repository.AddressRepository;
import com.generalstore.repository.UserRepository;
import com.generalstore.service.AddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
@Transactional
public class AddressServiceImpl implements AddressService {

    @Autowired
    private AddressRepository addressRepository;

    @Autowired
    private UserRepository userRepository;

    private AddressDTO convertToDTO(Address address) {
        AddressDTO dto = new AddressDTO();
        dto.setId(address.getId());
        dto.setHouseNumber(address.getHouseNumber());
        dto.setStreet(address.getStreet());
        dto.setLandmark(address.getLandmark());
        dto.setCity(address.getCity());
        dto.setState(address.getState());
        dto.setPincode(address.getPincode());
        dto.setIsDefault(address.getIsDefault());
        return dto;
    }

    private void handleDefaults(Long userId, Address newAddress) {
        if (Boolean.TRUE.equals(newAddress.getIsDefault())) {
            List<Address> addresses = addressRepository.findByUserId(userId);
            for (Address addr : addresses) {
                if (!addr.getId().equals(newAddress.getId())) {
                    addr.setIsDefault(false);
                    addressRepository.save(addr);
                }
            }
        }
    }

    @Override
    public List<AddressDTO> getAddressesByUserId(Long userId) {
        return addressRepository.findByUserId(userId).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public AddressDTO getAddressById(Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + id));
        return convertToDTO(address);
    }

    @Override
    public AddressDTO createAddress(Long userId, AddressDTO addressDTO) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + userId));

        Address address = new Address();
        address.setUser(user);
        address.setHouseNumber(addressDTO.getHouseNumber());
        address.setStreet(addressDTO.getStreet());
        address.setLandmark(addressDTO.getLandmark());
        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setPincode(addressDTO.getPincode());
        address.setIsDefault(addressDTO.getIsDefault());

        Address saved = addressRepository.save(address);
        handleDefaults(userId, saved);
        return convertToDTO(saved);
    }

    @Override
    public AddressDTO updateAddress(Long userId, Long addressId, AddressDTO addressDTO) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        if (!address.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorised address modification attempt.");
        }

        address.setHouseNumber(addressDTO.getHouseNumber());
        address.setStreet(addressDTO.getStreet());
        address.setLandmark(addressDTO.getLandmark());
        address.setCity(addressDTO.getCity());
        address.setState(addressDTO.getState());
        address.setPincode(addressDTO.getPincode());
        address.setIsDefault(addressDTO.getIsDefault());

        Address saved = addressRepository.save(address);
        handleDefaults(userId, saved);
        return convertToDTO(saved);
    }

    @Override
    public void deleteAddress(Long userId, Long addressId) {
        Address address = addressRepository.findById(addressId)
                .orElseThrow(() -> new ResourceNotFoundException("Address not found with id: " + addressId));

        if (!address.getUser().getId().equals(userId)) {
            throw new BadRequestException("Unauthorised address modification attempt.");
        }

        addressRepository.delete(address);
    }
}
