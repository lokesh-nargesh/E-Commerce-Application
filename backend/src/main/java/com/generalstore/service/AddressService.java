package com.generalstore.service;

import com.generalstore.dto.AddressDTO;
import java.util.List;

public interface AddressService {
    List<AddressDTO> getAddressesByUserId(Long userId);
    AddressDTO getAddressById(Long id);
    AddressDTO createAddress(Long userId, AddressDTO addressDTO);
    AddressDTO updateAddress(Long userId, Long addressId, AddressDTO addressDTO);
    void deleteAddress(Long userId, Long addressId);
}
