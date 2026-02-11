package com.dataprocessing.studentdata.repository;

import com.dataprocessing.studentdata.model.Student;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    
    Page<Student> findByStudentId(Long studentId, Pageable pageable);
    
    Page<Student> findByClassName(String className, Pageable pageable);
    
    Page<Student> findByStudentIdAndClassName(Long studentId, String className, Pageable pageable);
}
