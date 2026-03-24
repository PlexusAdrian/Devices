package org.example.serviciodevice.service;

import jakarta.transaction.Transactional;
import org.example.serviciodevice.dto.DeviceDTO;
import org.example.serviciodevice.dto.DeviceDTO.CreateItem;
import org.example.serviciodevice.dto.DeviceDTO.CreateRequest;
import org.example.serviciodevice.mapper.DeviceMapper;
import org.example.serviciodevice.model.Device;
import org.example.serviciodevice.repository.DeviceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataAccessException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.example.serviciodevice.dto.DeviceDTO.DeleteResult;
import org.example.serviciodevice.dto.DeviceDTO.UpdateAssigned;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

@Service
public class DeviceServiceImpl implements DeviceService{

    @Autowired
    private DeviceRepository repository;
    private DeviceMapper mapper;

    public DeviceServiceImpl(DeviceRepository repository,DeviceMapper mapper){
        this.repository=repository;
        this.mapper=mapper;
    }


    @Override
    public Page<Device> getAll(Pageable pageable) {
        try{
            return repository.findAll(pageable);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error tecnico, pruebe de nuevo",e);
        }
    }

    @Override
    public Optional<Device> findByAssignedTo(Integer assigned) {
        if(assigned == null){
            throw new IllegalArgumentException("El id del empleado asignado debe ser un valor numerico");
        }
        try {
            // No encontrado → devolvemos lista vacía, que el controller convertirá en 404
            return repository.findByAssignedTo(assigned);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error técnico, pruebe de nuevo",e);
        }
    }

    @Override
    public Optional<Device> findBySerialNumber(String serialNumber) {
        if(serialNumber == null || !serialNumber.matches("^[A-Za-z0-9]{11}$")){
            throw new IllegalArgumentException("El número de serie debe ser un alfanumérico de longitud 11");
        }
        try {

            return repository.findBySerialNumber(serialNumber);
        }catch(DataAccessException e){
            throw new RuntimeException("Se ha producido un error técnico, pruebe de nuevo",e);
        }
    }

    @Override
    public DeleteResult saveDevice(CreateRequest request) {
        List<String> created = new ArrayList<>();
        List<String> failed = new ArrayList<>();
        for (CreateItem item : request.getDevices()) {
            // VALIDACIÓN SERIAL NUMBER
            if (item.getSerialNumber() == null ||
                    !item.getSerialNumber().matches("^[A-Za-z0-9]{11}$")) {
                failed.add(item.getSerialNumber());
                continue;
            }
            // VALIDACIÓN OPERATING SYSTEM
            if (item.getOperatingSystem() == null ||
                    !item.getOperatingSystem().matches("^[A-Za-z0-9]{3,50}$")) {

                failed.add(item.getSerialNumber());
                continue;
            }
            try {
                // MAPEO DTO → ENTITY
                Device device = mapper.toEntity(item);
                // INTENTAR INSERTAR
                repository.save(device);
                created.add(item.getSerialNumber());
            } catch (Exception e) {
                // Si hay error al guardar → marcar como fallido
                failed.add(item.getSerialNumber());
            }
        }
        return new DeleteResult(created, failed);
    }

    @Override
    public List<String> updateAssignedToBySerialNumber(List<UpdateAssigned> items) {
        List<String> failed = new ArrayList<>();
        for (UpdateAssigned item : items) {
            String serial = item.getSerialNumber();
            // Validación requerida por el ejercicio
            if (serial == null || !serial.matches("^[A-Za-z0-9]{11}$")) {
                if (serial != null) {
                    failed.add(serial);
                }
                continue;
            }
            try {
                int updated = repository.updateAssignedToBySerialNumber(
                        item.getAssignedTo(),
                        serial
                );
                if (updated == 0) {
                    failed.add(serial);
                }
            } catch (DataAccessException e) {
                failed.add(serial);
            }
        }
        return failed;
    }


    @Override
    public DeleteResult deleteBySerialNumbers(List<String> serialNumbers) {
        List<Device> existentes = repository.findBySerialNumberIn(serialNumbers);
        List<String> deleted = existentes.stream().map(Device::getSerialNumber).toList();

        List<String> notDeleted = serialNumbers.stream()
                .filter(sn -> !deleted.contains(sn))
                .toList();

        int deletedCount = 0;
        if (!deleted.isEmpty()) {
            deletedCount = repository.deleteBySerialNumberIn(deleted);
        }

        return new DeleteResult(deleted, notDeleted);
    }

}
