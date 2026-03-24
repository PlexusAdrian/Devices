package org.example.serviciodevice.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonPropertyOrder;
import jakarta.persistence.Column;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;
import org.example.serviciodevice.model.Device;

import java.util.List;

public class DeviceDTO {
    private DeviceDTO(){}

    @Getter
    @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class Request{
        private Integer id;
        @NotBlank(message = "El número de serie es obligatorio y debe ser un alfanumérico de 11 caracteres")
        private String serialNumber;
        private String brand;
        private String model;
        @NotBlank(message = "OperatingSystem – Obligatorio.")
        @Pattern(regexp="^[A-Za-z0-9]{3,50}$",message = "El sistema operativo es-obligatorio.Puede tener entre 3,50")
        private String operatingSystem;
        private Integer  assignedTo;
    }
    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "id",
            "serialNumber",
            "brand",
            "model",
            "operatingSystem",
            "assignedTo"
    })
    public static class Response {
        private Integer id;
        private String serialNumber;
        private String brand;
        private String model;
        private String operatingSystem;
        private Integer assignedTo;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "devices",
            "totalPages",
            "totalElements"
    })
    public static class ListResponse {
        private List<DeviceDTO.Response> devices;
        private int totalPages;
        private long totalElements;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UpdateAssigned {
        @NotBlank(message = "El número de serie es obligatorio y debe ser un alfanumérico de 11 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9]{11}$",
                message = "El número de serie debe ser un alfanumérico de 11 caracteres")
        private String serialNumber;
        private Integer assignedTo;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class UpdateAssignedToRequest {
        private List<UpdateAssigned> devices;
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class DeleteResult {
        private List<String> deleted;
        private List<String> notDeleted;

        public DeleteResult(List<String>deleted,List<String>notDeleted){
            this.deleted=deleted;
            this.notDeleted=notDeleted;
        }
    }

    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "id",
            "serialNumber",
            "brand",
            "model",
            "operatingSystem"
    })
    public static class asignacion {
        private Integer id;
        private String serialNumber;
        private String brand;
        private String model;
        private String operatingSystem;
    }
    @Getter @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    @JsonPropertyOrder({
            "id",
            "serialNumber",
            "brand",
            "model",
            "operatingSystem",
            "assignedTo"
    })
    public static class numeroSerie {
        private Integer id;
        private String serialNumber;
        private String brand;
        private String model;
        private String operatingSystem;
        private Integer assignedTo;
    }



    @Getter
    @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CreateItem {
        @NotBlank(message = "El número de serie es obligatorio y debe ser un alfanumérico de 11 caracteres")
        @Pattern(regexp = "^[A-Za-z0-9]{11}$",
                message = "El número de serie es obligatorio y debe ser un alfanumérico de 11 caracteres")
        private String serialNumber;
        private String brand;
        private String model;
        @NotBlank(message = "El sistema operativo es obligatorio. Puede tener entre 3 y 50 caracteres.")
        @Pattern(regexp="^[A-Za-z0-9]{3,50}$",
                message = "El sistema operativo es obligatorio. Puede tener entre 3 y 50 caracteres.")
        private String operatingSystem;
        private Integer assignedTo;
    }


    @Getter
    @Setter
    @JsonInclude(JsonInclude.Include.NON_NULL)
    public static class CreateRequest {
        private List<CreateItem> devices;
    }







}

