package com.example.demo.mapper;

import com.example.demo.dto.GitHubRepository;
import com.example.demo.dto.RepositoryDetails;
import com.example.demo.repository.RepositoryEntity;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface RepositoryMapper {

    RepositoryDetails toDetails(GitHubRepository repository);

    RepositoryDetails toDetails(RepositoryEntity entity);

    @Mapping(target = "id", ignore = true)
    RepositoryEntity toEntity(GitHubRepository repository);

}
