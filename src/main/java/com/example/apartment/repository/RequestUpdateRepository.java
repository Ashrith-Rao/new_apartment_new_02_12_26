package com.example.apartment.repository;

import com.example.apartment.model.RequestUpdate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RequestUpdateRepository extends JpaRepository<RequestUpdate, Long> {
    List<RequestUpdate> findByRequestIdOrderByUpdatedAtAscIdAsc(Long requestId);
}
