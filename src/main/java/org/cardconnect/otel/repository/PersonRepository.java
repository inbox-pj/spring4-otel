package org.cardconnect.otel.repository;

import io.micrometer.observation.annotation.Observed;
import org.cardconnect.otel.entity.Person;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.rest.core.annotation.RepositoryRestResource;

@RepositoryRestResource(path = "person")
@Observed
public interface PersonRepository extends JpaRepository<Person, Long> {
    // Spring Data REST will expose endpoints automatically
}
