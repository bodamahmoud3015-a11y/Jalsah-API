package backend.JalsahApplication.Reposotiry;

import backend.JalsahApplication.Entity.Specialty;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

public interface SpecialtyRepository extends JpaRepository<Specialty, String> {

    List<Specialty> findAllByOrderByNameAsc();

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, String id);

    @Modifying
    @Query(value = "UPDATE doctor_specialties SET specialty = :newName WHERE specialty = :oldName",
            nativeQuery = true)
    int renameInDoctors(@Param("oldName") String oldName, @Param("newName") String newName);

    @Modifying
    @Query(value = "DELETE FROM doctor_specialties WHERE specialty = :name", nativeQuery = true)
    int removeFromDoctors(@Param("name") String name);

    List<Specialty> findAllByNameIn(Collection<String> names);
}