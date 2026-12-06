package com.jcover;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface SavedRunRepository extends JpaRepository<SavedRunEntity, String> {

    List<SavedRunEntity> findAllByOrderBySavedAtDesc();
}