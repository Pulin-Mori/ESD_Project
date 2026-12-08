package com.iiitb.academicerp.repository;

import com.iiitb.academicerp.entity.Specialisation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SpecialisationRepository extends JpaRepository<Specialisation, Long> {
    List<Specialisation> findAllByOrderByNameAsc();
}
