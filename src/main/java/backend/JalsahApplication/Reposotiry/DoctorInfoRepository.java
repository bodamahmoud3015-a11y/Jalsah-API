package backend.JalsahApplication.Reposotiry;

import backend.JalsahApplication.Entity.DoctorInfo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;



public interface DoctorInfoRepository extends JpaRepository<DoctorInfo, String> {

    Optional<DoctorInfo> findByUserId(String userId);

    List<DoctorInfo> findAllByUserIdIn(Collection<String> userIds);

    @Query("select d from DoctorInfo d where (:active = '' or d.active = :active) "
            + "and (:q = '%' or lower(d.fullName) like :q or lower(d.email) like :q)")
    Page<DoctorInfo> search(@Param("active") String active, @Param("q") String q, Pageable pageable);
}