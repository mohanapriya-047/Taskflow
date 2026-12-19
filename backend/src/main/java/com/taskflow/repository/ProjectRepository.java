package com.taskflow.repository;

import com.taskflow.entity.Project;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProjectRepository extends JpaRepository<Project, Long> {

    @Query("select p from Project p join fetch p.manager join fetch p.assignedEmployee "
            + "where p.manager.id = :managerId order by p.deadline asc, p.id asc")
    List<Project> findAllForManager(@Param("managerId") Long managerId);

    @Query("select p from Project p join fetch p.manager join fetch p.assignedEmployee "
            + "where p.assignedEmployee.id = :employeeId order by p.deadline asc, p.id asc")
    List<Project> findAllForEmployee(@Param("employeeId") Long employeeId);

    Optional<Project> findByIdAndManagerId(Long id, Long managerId);

    Optional<Project> findByIdAndAssignedEmployeeId(Long id, Long assignedEmployeeId);
}
