package com.ecomiebatch.iebatch.repository;

import com.ecomiebatch.iebatch.entity.Ordine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrdineRepository  extends JpaRepository<Ordine, Integer> {
}