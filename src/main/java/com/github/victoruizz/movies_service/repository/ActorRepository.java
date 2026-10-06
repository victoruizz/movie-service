package com.github.mortari17.movies_service.repository;

import java.util.List;

import com.github.mortari17.movies_service.model.Actor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ActorRepository extends JpaRepository<Actor, Long> {

    List<Actor> findByNationalityIgnoreCase(String nationality);
}
