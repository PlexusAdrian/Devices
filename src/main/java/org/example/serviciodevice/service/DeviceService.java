package org.example.serviciodevice.service;

import org.example.serviciodevice.dto.DeviceDTO;
import org.example.serviciodevice.model.Device;
import org.example.serviciodevice.dto.DeviceDTO.DeleteResult;
import org.example.serviciodevice.dto.DeviceDTO.UpdateAssigned;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.example.serviciodevice.dto.DeviceDTO.CreateRequest;

import java.util.List;
import java.util.Optional;

public interface DeviceService {
    Page<Device> getAll(Pageable pageable);
    Optional<Device>findByAssignedTo(Integer assigned);
    Optional<Device> findBySerialNumber(String serialNumber);
    DeleteResult saveDevice(CreateRequest request);
    List<String> updateAssignedToBySerialNumber(List<UpdateAssigned> items);
    DeleteResult deleteBySerialNumbers(List<String> serialNumbers);
}
