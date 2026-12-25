package com.contract.service.mapper;

import com.contract.domain.*;
import com.contract.service.dto.*;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface ContractMetaDataMapper extends EntityMapper<ContractMetaDataDTO, ContractMetaData> {

    @Mapping(target = "contract", source = "contract", qualifiedByName = "contractId")
    @Mapping(target = "contractType", source = "contractType", qualifiedByName = "contractTypeId")
    @Mapping(target = "contractParent", source = "contractParent", qualifiedByName = "contractParentId")
    ContractMetaDataDTO toDto(ContractMetaData contractMetaData);

    @Named("contractTypeId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ContractTypeDTO toDtoContractTypeId(ContractType contractType);

    @Named("contractParentId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ContractDTO toDtoContractParentId(Contract contractParent);

    @Named("contractId")
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "id", source = "id")
    ContractDTO toDtoContractId(Contract contract);
}