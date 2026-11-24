package com.fabiancg.backend;

import org.springframework.data.jpa.repository.JpaRepository;

public interface TicketRecordRepository extends JpaRepository<TicketRecord, Long> {}