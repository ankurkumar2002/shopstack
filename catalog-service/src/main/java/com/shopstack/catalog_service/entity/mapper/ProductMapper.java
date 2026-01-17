package com.shopstack.catalog_service.entity.mapper;

import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import com.shopstack.catalog_service.entity.Product;
import com.shopstack.catalog_service.entity.dto.ProductCreateRequest;
import com.shopstack.catalog_service.entity.dto.ProductResponse;
import com.shopstack.catalog_service.entity.dto.ProductUpdateRequest;
import com.shopstack.catalog_service.entity.enums.ProductStatus;

@Mapper(componentModel = "spring", imports = {ProductStatus.class})
public interface ProductMapper {
    ProductResponse toResponse(Product entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "status", expression = "java(ProductStatus.valueOf(req.getStatus()))")
    Product toEntity(ProductCreateRequest req);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "status", expression = "java(req.getStatus() == null ? entity.getStatus() : ProductStatus.valueOf(req.getStatus()))")
    void updateEntity(@MappingTarget Product entity, ProductUpdateRequest req);

}
