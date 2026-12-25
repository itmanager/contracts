package com.contract.service.mapper;

import com.contract.domain.Contract;
import com.contract.domain.ContractPermission;
import com.contract.service.dto.ContractDTO;
import com.contract.service.dto.ContractPermissionDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

@Mapper(componentModel = "spring")
public interface ContractPermissionMapper extends EntityMapper<ContractPermissionDTO, ContractPermission> {


    @Mapping(target = "contract", source = "contract", qualifiedByName = "contractToIdDto")
    ContractPermissionDTO toDto(ContractPermission s);


    @Mapping(target = "contract", source = "contract", qualifiedByName = "contractDtoToIdEntity")
    ContractPermission toEntity(ContractPermissionDTO dto);


    @Named("contractToIdDto")
    default ContractDTO contractToIdDto(Contract contract) {
        if (contract == null) return null;
        ContractDTO dto = new ContractDTO();
        dto.setId(contract.getId());
        return dto;
    }

    @Named("contractDtoToIdEntity")
    default Contract contractDtoToIdEntity(ContractDTO dto) {
        if (dto == null) return null;
        Contract contract = new Contract();
        contract.setId(dto.getId());
        return contract;
    }
}