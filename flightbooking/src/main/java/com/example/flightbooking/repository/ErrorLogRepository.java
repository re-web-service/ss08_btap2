package com.example.flightbooking.repository;

import com.example.flightbooking.entity.ErrorLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

@Repository
public interface ErrorLogRepository extends JpaRepository<ErrorLog, Long> {

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    @Override
    <S extends ErrorLog> S save(S entity);
}