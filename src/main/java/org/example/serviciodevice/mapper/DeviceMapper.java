package org.example.serviciodevice.mapper;
import org.example.serviciodevice.dto.DeviceDTO;
import org.example.serviciodevice.model.Device;
import org.mapstruct.Mapper;
import org.example.serviciodevice.dto.DeviceDTO.CreateItem;
import org.example.serviciodevice.dto.DeviceDTO.Response;

import java.util.List;

@Mapper(componentModel = "spring")
public interface DeviceMapper {
    DeviceDTO.asignacion toAsignacion(Device entity);
    DeviceDTO.numeroSerie toNumSerie(Device entity);
    List<Response> toResponseList(List<Device> entities);
    Device toEntity(CreateItem dto);

}
