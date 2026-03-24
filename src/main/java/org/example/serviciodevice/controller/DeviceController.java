package org.example.serviciodevice.controller;

import org.example.serviciodevice.dto.DeviceDTO;
import org.example.serviciodevice.dto.DeviceDTO.CreateRequest;
import org.example.serviciodevice.dto.DeviceDTO.DeleteResult;
import org.example.serviciodevice.dto.DeviceDTO.UpdateAssignedToRequest;
import org.example.serviciodevice.mapper.DeviceMapper;
import org.example.serviciodevice.model.Device;
import org.example.serviciodevice.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/devices")
public class DeviceController {
    private static final String ERROR_MSG = "Parámetros mal informados. Los valores mínimos aceptados son size=1 y page=0. No introduzca nada para obtener los valores por defecto";
    private DeviceService service;
    private final DeviceMapper mapper;

    @Autowired
    public DeviceController(DeviceService service, DeviceMapper mapper) {
        this.service = service;
        this.mapper = mapper;
    }

    @GetMapping
    public ResponseEntity<?> listAll(
            @RequestParam(name = "page", required = false, defaultValue = "0") Integer page,
            @RequestParam(name = "size", required = false, defaultValue = "10") Integer size) {
        /* Validación400 page no  puede ser negativo,size debe ser almenos  1.*/
        if (page < 0 || size < 1) {
            return ResponseEntity.badRequest().body(
                    /*crea un mapa inmutable*/
                    Map.of("message", ERROR_MSG)
            );
        }
        try {
            /*representa la paginacion*/
            Pageable pageable = PageRequest.of(page, size);
            /**Llama a la clase de servicio para obtener los datos paginados*/
            Page<Device> devicePage = service.getAll(pageable);
            DeviceDTO.ListResponse response = new DeviceDTO.ListResponse();
            response.setDevices(mapper.toResponseList(devicePage.getContent()));
            response.setTotalPages(devicePage.getTotalPages());
            response.setTotalElements(devicePage.getTotalElements());
            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.status(500)
                    .body(Map.of("message", "Se ha producido un error técnico, pruebe de nuevo"));
        }
    }

    @GetMapping("/assignation/{assigned}")
    public ResponseEntity<DeviceDTO.asignacion> findByAssignedTo(@PathVariable Integer assigned){
        Optional<Device> device=service.findByAssignedTo(assigned);
        if(device.isEmpty()){
            return ResponseEntity.notFound().build();
        }
        DeviceDTO.asignacion response =mapper.toAsignacion(device.get());
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/serialNumber/{serialNumbers}")
    public ResponseEntity<?> deleteBySerialNumbers(@PathVariable String serialNumbers) {
        if (serialNumbers == null || serialNumbers.isEmpty()) {
            return ResponseEntity.badRequest().body("La lista no puede estar vacia.");
        }
        //Parseo(split por coma) se separa los parametros y se guardan en la lista normalizacion
        List<String> normalizacion = Arrays.stream(serialNumbers.split(",")).toList();
        //normalizacion
        List<String> invalidos = normalizacion.stream().filter(sn-> !sn.matches("^[A-Za-z0-9]{11}$")).toList();
        if(!invalidos.isEmpty()){
            return ResponseEntity.badRequest().body(
                    "Los números de serie deben ser alfanuméricos"
                    +" de longitud 11 y separados por comas");
        }
        DeleteResult eliminado = service.deleteBySerialNumbers(normalizacion);
        if (eliminado.getDeleted().isEmpty()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body("numero de serie no encontrado");
        }
        return ResponseEntity.ok("Deleted: "+eliminado.getDeleted()+
                                        "\nNotDeleted: "+eliminado.getNotDeleted());
    }

    @PostMapping
    public ResponseEntity<?> createDevices(@RequestBody CreateRequest request) {
        // Validar que llegue la lista
        if (request.getDevices() == null || request.getDevices().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("warning", "Debe enviar al menos un dispositivo"));
        }
        // Llamar al servicio
        DeleteResult result = service.saveDevice(request);
        // Si hay fallidos
        if (!result.getNotDeleted().isEmpty()) {
            String warning = "Not all devices where processed. Please check requested: "
                    + String.join(", ", result.getNotDeleted());
            return ResponseEntity
                    .status(206)
                    .body(Map.of("warning", warning));
        }
        // Si todos se insertaron
        return ResponseEntity.status(201).build();
    }

    @PutMapping
    public ResponseEntity<?> updateDevices(@RequestBody UpdateAssignedToRequest request) {
        if (request.getDevices() == null || request.getDevices().isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("warning", "Debe enviar al menos un dispositivo"));
        }
        List<String> failed = service.updateAssignedToBySerialNumber(request.getDevices());
        // Cuando falla alguno → 206
        if (!failed.isEmpty()) {
            String warning = "Not all devices where updated. Please check requested: "
                    + String.join(", ", failed);
            return ResponseEntity
                    .status(206)
                    .body(Map.of("warning", warning));
        }
        // Si todos se actualizan correctamente → 201
        return ResponseEntity.status(201).build();
    }
}
