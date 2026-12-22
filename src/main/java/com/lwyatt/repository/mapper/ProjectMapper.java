package com.lwyatt.repository.mapper;

import com.lwyatt.pojo.Project;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface ProjectMapper {
    List<Project> listAll();

    Project findById(@Param("id") Long id);

    int insert(Project project);

    int update(Project project);

    int deleteById(@Param("id") Long id);
}
